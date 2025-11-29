package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.user.CreateStaffRequest;
import capstone.dhop.site.dto.response.admin.AdminDashBoardResponse;
import capstone.dhop.site.dto.response.admin.SettlePlatformFeesResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

import static capstone.dhop.site.model.enums.PermissionEnum.*;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Admin Service")
class AdminServiceImpl implements AdminService {
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StatusHelperService statusHelperService;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;
    private final SubscriptionService subscriptionService;
    private final RoleService roleService;
    private final DanceTypeRepository danceTypeRepository;
    private final AreaRepository areaRepository;
    private final PlatformFeeService platformFeeService;
    private final ChoreographyRepository choreographyRepository;
    private final DancerRepository dancerRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${dhop.site.application.password}")
    private String DEFAULT_PASSWORD;

    @Value("${dhop.site.application.adminEmail}")
    private String ADMIN_DEFAULT_EMAIL;

    @Value("${dhop.site.application.staffEmail}")
    private String STAFF_DEFAULT_EMAIL;

    private static final int BATCH_SIZE = 4;
    private static final int DANCER_COUNT = 5;
    private static final int CHOREOGRAPHER_COUNT = 5;

    @Override
    @Transactional(readOnly = true)
    public AdminDashBoardResponse getDashBoardMetrics() {
        long feedbackCount = bookingFeedbackRepository.count();
        long bookingCount = bookingRepository.count();
        long userCount = userRepository.count();
        BigDecimal revenue = paymentRepository.getTotalRevenue();
        long customerTotal = userRepository.countByRoles(RoleEnum.USER);
        long choreographerTotal = userRepository.countByRoles(RoleEnum.CHOREOGRAPHY);
        long dancerTotal = userRepository.countByRoles(RoleEnum.DANCER);
        return AdminDashBoardResponse.builder()
                .customerTotal(customerTotal)
                .choreographerTotal(choreographerTotal)
                .dancerTotal(dancerTotal)
                .bookingTotal(bookingCount)
                .feedBackTotal(feedbackCount)
                .usersTotal(userCount)
                .revenueTotal(revenue != null ? revenue : BigDecimal.ZERO)
                .build();
    }

    @Override
    public void defaultAdmin() {
        if (userRepository.findByEmail(ADMIN_DEFAULT_EMAIL).isEmpty()) {
            Set<Permission> permissions = Set.of(
                    Permission.builder().name(CREATE_AREA).build(),
                    Permission.builder().name(EDIT_AREA).build(),
                    Permission.builder().name(DISABLE_AREA).build(),
                    Permission.builder().name(VIEW_USER).build(),
                    Permission.builder().name(CREATE_STAFF_ACCOUNT).build(),
                    Permission.builder().name(UPDATE_USER_STATUS).build(),
                    Permission.builder().name(MANAGE_DASHBOARD).build());

            Role role = roleRepository.findByName(RoleEnum.ADMIN).orElse(null);

            if (role == null) {
                role = Role.builder()
                        .name(RoleEnum.ADMIN)
                        .permissions(permissions)
                        .build();
            } else {
                role.addPermissions(permissions);
            }

            userRepository.save(User.builder()
                    .email(ADMIN_DEFAULT_EMAIL)
                    .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                    .status(statusHelperService.get(StatusEnum.USER_ACTIVE))
                    .roles(Set.of(roleRepository.save(role)))
                    .active(true)
                    .build());
        } else {
            log.info("Admin user already exists, skipping initialization.");
        }
    }

    @Override
    public void defaultStaff() {
        if (userRepository.findByEmail(STAFF_DEFAULT_EMAIL).isEmpty()) {
            Role role = roleRepository.findByName(RoleEnum.STAFF).orElse(null);

            if (role == null) {
                role = Role.builder().name(RoleEnum.STAFF).build();
            }

            userRepository.save(User.builder()
                    .email(STAFF_DEFAULT_EMAIL)
                    .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                    .status(statusHelperService.get(StatusEnum.USER_ACTIVE))
                    .roles(Set.of(roleRepository.save(role)))
                    .active(true)
                    .build());
        } else {
            log.info("Staff user already exists, skipping initialization.");
        }
    }

    @Override
    public ResponseData createStaff(CreateStaffRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApplicationException(ErrorConstant.STAFF_ALREADY_EXIST);
        }

        Role role = roleRepository.findByName(RoleEnum.STAFF).orElse(null);

        if (role == null) {
            role = Role.builder().name(RoleEnum.STAFF).build();
        }

        userRepository.save(User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .status(statusHelperService.get(StatusEnum.USER_ACTIVE))
                .roles(Set.of(roleRepository.save(role)))
                .active(true)
                .build());

        return ResponseData.builder()
                .code(200)
                .message("Tạo tài khoản cho nhân viên thành công")
                .build();
    }

    @Override
    public void banUser(Long id) {
        User user = userRepository
                .findUserById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        user.setStatus(statusHelperService.get(StatusEnum.USER_BANNED));
        userRepository.save(user);
    }

    @Override
    public void deleteUser(Long id) {
        userRepository
                .findById(id)
                .map(user -> {
                    userRepository.delete(user);
                    return user;
                })
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
    }

    @Override
    @Transactional
    public void initData() {
        log.info("=== Starting data initialization ===");
        long startTime = System.currentTimeMillis();

        try {
            generateSampleDancers();
            generateSampleChoreographers();

            long duration = System.currentTimeMillis() - startTime;
            log.info("=== Data initialization completed successfully in {}ms ===", duration);
        } catch (Exception e) {
            log.error("Failed to initialize data", e);
            throw e;
        }
    }

    @Override
    public SettlePlatformFeesResponse settlePlatformFees(Long staffUserId) {
        BigDecimal totalSettled = platformFeeService.settlePlatformFeesToAdmin(staffUserId);

        // Count number of staff settled
        int numberOfStaffSettled = 1; // At least 1 if staffUserId provided
        if (staffUserId == null) {
            // Count all staff users
            numberOfStaffSettled = (int) userRepository.countByRoles(RoleEnum.STAFF);
        }

        return SettlePlatformFeesResponse.builder()
                .totalAmountSettled(totalSettled)
                .numberOfStaffSettled(numberOfStaffSettled)
                .message(String.format("Đã tất toán %s từ %d staff vào ví admin", totalSettled, numberOfStaffSettled))
                .build();
    }

    private void generateSampleDancers() {
        log.info("Starting dancer generation - target count: {}", DANCER_COUNT);
        long startTime = System.currentTimeMillis();

        // Load shared data once
        Role role = roleService.findRoleByName(RoleEnum.DANCER);
        Subscription baseSubscription = subscriptionService.getBaseSubscription(StatusConstant.Subscription.BASE);
        List<DanceType> types = danceTypeRepository.findAll();
        List<Area> areas = areaRepository.findAll();

        log.debug("Loaded shared data - DanceTypes: {}, Areas: {}", types.size(), areas.size());

        int created = 0;
        int skipped = 0;

        // Process in batches to reduce memory pressure
        for (int batch = 0; batch < DANCER_COUNT; batch += BATCH_SIZE) {
            int batchEnd = Math.min(batch + BATCH_SIZE, DANCER_COUNT);
            log.debug("Processing dancer batch {}-{}", batch + 1, batchEnd);

            for (int i = batch + 1; i <= batchEnd; i++) {
                String email = "dancer" + i + "@dhop.com";

                if (userRepository.existsByEmail(email)) {
                    log.debug("Skipping dancer {} - email already exists: {}", i, email);
                    skipped++;
                    continue;
                }

                try {
                    createDancer(i, role, baseSubscription, types, areas);
                    created++;

                    if (created % 5 == 0) {
                        log.info("Progress: Created {}/{} dancers", created, DANCER_COUNT);
                    }
                } catch (Exception e) {
                    log.error("Failed to create dancer {}", i, e);
                }
            }

            // Clear persistence context to free memory
            if (batch > 0 && batch % BATCH_SIZE == 0) {
                entityManager.flush();
                entityManager.clear();
                log.debug("Cleared persistence context after batch");
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("Dancer generation completed - Created: {}, Skipped: {}, Duration: {}ms",
                created, skipped, duration);
    }

    private void createDancer(int index, Role role, Subscription baseSubscription,
                              List<DanceType> types, List<Area> areas) {

        String email = "dancer" + index + "@dhop.com";

        User user = User.builder()
                .email(email)
                .name("Dancer " + index)
                .age(18 + index)
                .avatar("https://picsum.photos/200/300")
                .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                .status(statusHelperService.get(StatusEnum.USER_ACTIVE))
                .roles(Set.of(role))
                .phone("098765432" + index)
                .active(true)
                .build();

        Instant now = Instant.now();
        UserSubscription userSubscription = UserSubscription.builder()
                .subscription(baseSubscription)
                .status(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE))
                .fromDate(now)
                .toDate(now.plus(baseSubscription.getDuration(), ChronoUnit.DAYS))
                .user(user)
                .build();

        user.getUserSubscriptions().add(userSubscription);

        Dancer dancer = Dancer.builder()
                .about("Sample about dancer " + index)
                .danceCrewName("Crew " + index)
                .teamSize(3 + index % 5)
                .price(BigDecimal.valueOf(100 + index * 10L))
                .yearExperience(1 + index % 10)
                .bankAccount("123456789" + index)
                .identificationDocument("https://picsum.photos/200/300")
                .businessLicense("https://picsum.photos/200/300")
                .status(statusHelperService.get(StatusEnum.DANCER_ACTIVE))
                .danceTypes(Set.of(types.get(index % types.size())))
                .areas(Set.of(areas.get(index % areas.size())))
                .build();

        dancer.setUser(user);
        userRepository.save(user);

        DancerProfile profile = createDancerProfile(dancer, index);
        dancer.getProfiles().add(profile);

        Performance performance = createPerformance(dancer, index);
        dancer.getPerformances().add(performance);

        dancerRepository.save(dancer);

        log.debug("Successfully created dancer {} with email {}", index, email);
    }

    private DancerProfile createDancerProfile(Dancer dancer, int index) {
        DancerProfile profile = DancerProfile.builder()
                .dancer(dancer)
                .videos(Set.of(
                        "https://sample-videos.com/video123/mp4/720/_buck_bunny_720p_1mb.mp4",
                        "https://example.com/video/dancer_" + index + "_performance.mp4"
                ))
                .images(Set.of(
                        "https://picsum.photos/seed/" + index + "a/300/300",
                        "https://picsum.photos/seed/" + index + "b/300/300"
                ))
                .achievements(Set.of(
                        "Top 10 Dance Battle City " + (2020 + index % 3),
                        "Winner Street Dance Cup " + (2018 + index % 5)
                ))
                .build();

        profile.getExperiences().add(
                DancerExperiences.builder()
                        .experienceIndex(0)
                        .title("Lead Dancer")
                        .subject("Urban Dance Crew")
                        .years("2019 - Present")
                        .experiencesProfile(profile)
                        .build()
        );

        profile.getExperiences().add(
                DancerExperiences.builder()
                        .experienceIndex(1)
                        .title("Freestyle Performer")
                        .subject("Night Festival Show")
                        .years("2018")
                        .experiencesProfile(profile)
                        .build()
        );

        return profile;
    }

    private Performance createPerformance(Dancer dancer, int index) {
        return Performance.builder()
                .description("Sample performance for dancer " + index)
                .purpose("Showcase event")
                .videos(Set.of("https://example.com/performance/video_" + index + ".mp4"))
                .images(Set.of("https://picsum.photos/seed/perf" + index + "/300/200"))
                .status(statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE))
                .dancer(dancer)
                .build();
    }

    private void generateSampleChoreographers() {
        log.info("Starting choreographer generation - target count: {}", CHOREOGRAPHER_COUNT);
        long startTime = System.currentTimeMillis();

        // Load shared data once
        Role role = roleService.findRoleByName(RoleEnum.CHOREOGRAPHY);
        Subscription baseSubscription = subscriptionService.getBaseSubscription(StatusConstant.Subscription.BASE);
        List<DanceType> types = danceTypeRepository.findAll();
        List<Area> areas = areaRepository.findAll();

        log.debug("Loaded shared data - DanceTypes: {}, Areas: {}", types.size(), areas.size());

        int created = 0;
        int skipped = 0;

        // Process in batches to reduce memory pressure
        for (int batch = 0; batch < CHOREOGRAPHER_COUNT; batch += BATCH_SIZE) {
            int batchEnd = Math.min(batch + BATCH_SIZE, CHOREOGRAPHER_COUNT);
            log.debug("Processing choreographer batch {}-{}", batch + 1, batchEnd);

            for (int i = batch + 1; i <= batchEnd; i++) {
                String email = "choreographer" + i + "@dhop.com";

                if (userRepository.existsByEmail(email)) {
                    log.debug("Skipping choreographer {} - email already exists: {}", i, email);
                    skipped++;
                    continue;
                }

                try {
                    createChoreographer(i, role, baseSubscription, types, areas);
                    created++;

                    if (created % 5 == 0) {
                        log.info("Progress: Created {}/{} choreographers", created, CHOREOGRAPHER_COUNT);
                    }
                } catch (Exception e) {
                    log.error("Failed to create choreographer {}", i, e);
                }
            }

            // Clear persistence context to free memory
            if (batch > 0 && batch % BATCH_SIZE == 0) {
                entityManager.flush();
                entityManager.clear();
                log.debug("Cleared persistence context after batch");
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        log.info("Choreographer generation completed - Created: {}, Skipped: {}, Duration: {}ms",
                created, skipped, duration);
    }

    private void createChoreographer(int index, Role role, Subscription baseSubscription,
                                     List<DanceType> types, List<Area> areas) {

        String email = "choreographer" + index + "@dhop.com";

        User user = User.builder()
                .email(email)
                .name("Choreographer " + index)
                .age(18 + index)
                .avatar("https://picsum.photos/200/300")
                .password(passwordEncoder.encode(DEFAULT_PASSWORD))
                .status(statusHelperService.get(StatusEnum.USER_ACTIVE))
                .roles(Set.of(role))
                .phone("098765432" + index)
                .active(true)
                .build();

        Instant now = Instant.now();
        UserSubscription userSubscription = UserSubscription.builder()
                .subscription(baseSubscription)
                .status(statusHelperService.get(StatusEnum.USER_SUBSCRIPTION_ACTIVE))
                .fromDate(now)
                .toDate(now.plus(baseSubscription.getDuration(), ChronoUnit.DAYS))
                .user(user)
                .build();

        user.getUserSubscriptions().add(userSubscription);

        Choreography choreographer = Choreography.builder()
                .nickName("Choreographer: " + index)
                .about("Sample about choreographer: " + index)
                .price(BigDecimal.valueOf(100 + index * 10L))
                .yearExperience(1 + index % 10)
                .bankAccount("123456789" + index)
                .identificationDocument("https://picsum.photos/200/300")
                .businessLicense("https://picsum.photos/200/300")
                .status(statusHelperService.get(StatusEnum.CHOREOGRAPHER_ACTIVE))
                .danceTypes(Set.of(types.get(index % types.size())))
                .areas(Set.of(areas.get(index % areas.size())))
                .build();

        choreographer.setUser(user);
        userRepository.save(user);

        ChoreographerProfile profile = createChoreographerProfile(choreographer, index);
        choreographer.getProfiles().add(profile);

        Performance performance = createChoreographerPerformance(choreographer, index);
        choreographer.getPerformances().add(performance);

        choreographyRepository.save(choreographer);

        log.debug("Successfully created choreographer {} with email {}", index, email);
    }

    private ChoreographerProfile createChoreographerProfile(Choreography choreographer, int index) {
        ChoreographerProfile profile = ChoreographerProfile.builder()
                .choreography(choreographer)
                .videos(Set.of(
                        "https://sample-videos.com/video123/mp4/720/_buck_bunny_720p_1mb.mp4",
                        "https://example.com/video/dancer_" + index + "_performance.mp4"
                ))
                .images(Set.of(
                        "https://picsum.photos/seed/" + index + "a/300/300",
                        "https://picsum.photos/seed/" + index + "b/300/300"
                ))
                .achievements(Set.of(
                        "Top 10 Dance Battle City " + (2020 + index % 3),
                        "Winner Street Dance Cup " + (2018 + index % 5)
                ))
                .build();

        profile.getExperiences().add(
                ChoreographerExperiences.builder()
                        .experienceIndex(0)
                        .title("Lead Dancer")
                        .subject("Urban Dance Crew")
                        .years("2019 - Present")
                        .experiencesProfile(profile)
                        .build()
        );

        profile.getExperiences().add(
                ChoreographerExperiences.builder()
                        .experienceIndex(1)
                        .title("Freestyle Performer")
                        .subject("Night Festival Show")
                        .years("2018")
                        .experiencesProfile(profile)
                        .build()
        );

        return profile;
    }

    private Performance createChoreographerPerformance(Choreography choreographer, int index) {
        return Performance.builder()
                .description("Sample performance for choreographer " + index)
                .purpose("Showcase event")
                .videos(Set.of("https://example.com/performance/video_" + index + ".mp4"))
                .images(Set.of("https://picsum.photos/seed/perf" + index + "/300/200"))
                .status(statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE))
                .choreographer(choreographer)
                .build();
    }
}
