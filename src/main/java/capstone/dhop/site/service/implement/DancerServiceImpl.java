package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.dancer.*;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.dto.response.dancer.DancerCompleteWorkResponse;
import capstone.dhop.site.dto.response.dancer.DancerScheduleResponse;
import capstone.dhop.site.dto.response.dancer.DancerSetStatusBookingResponse;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.DancerService;
import capstone.dhop.site.service.interfaces.QrCodeService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Dancer Service")
@Transactional(rollbackOn = ApplicationException.class)
class DancerServiceImpl implements DancerService {
    private final DancerRepository dancerRepository;
    private final UserRepository userRepository;
    private final CrewDanceGroupRepository crewDanceGroupRepository;
    private final BookingRepository bookingRepository;
    private final StatusRepository statusRepository;
    private final StatusHelperService statusHelperService;
    private final QrCodeService qrCodeService;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void dancerUpdateProfile(UserUpdateProfile request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));
        dancer.setAbout(request.getBio());

        DancerProfile profile;
        if (dancer.getProfiles().isEmpty()) {
            profile = DancerProfile.builder().dancer(dancer).build();
            dancer.getProfiles().add(profile);
        } else {
            profile = dancer.getProfiles().iterator().next();
        }

        profile.updatePerformances(request.getPerformances());
        profile.updateAchievements(request.getAchievements());
        profile.updateExperiences(request.getExperiences());
    }

    @Override
    public void dancerUpdateInformation(DancerUpdateRequest request) {
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        User user = dancer.getUser();
        userRepository.updateBasicInfo(user.getId(), request.getName(), request.getAvatar(), request.getPhone());

        dancerRepository.updateBasicInfo(
                dancer.getId(),
                request.getDanceCrewName(),
                request.getPrice(),
                request.getTeamSize(),
                request.getBankAccount(),
                request.getYearExperience());

        dancerRepository.deleteDanceTypes(dancer.getId());
        if (!request.getDanceType().isEmpty()) {
            dancerRepository.insertDanceTypes(dancer.getId(), request.getDanceType());
        }

        dancerRepository.deleteAreas(dancer.getId());
        if (!request.getArea().isEmpty()) {
            dancerRepository.insertAreas(dancer.getId(), request.getArea());
        }

        applicationEventPublisher.publishEvent(
                new UserProfileUpdateEvent(this, user.getUserUUID(), user.getAvatar(), user.getName()));
    }

    @Override
    public DancerSetStatusBookingResponse applyBookingForDancer(DancerSetStatusBookingRequest request) {

        // 1. Kiểm tra tồn tại Booking và tải đối tượng Booking
        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // 2. Kiểm tra trạng thái hiện tại phải là PENDING
        if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
            // Ném lỗi nếu trạng thái KHÔNG phải PENDING (đã được xử lý hoặc không hợp lệ)
            throw new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND);
        }

        // 3. Lấy Dancer đang đăng nhập (người thực hiện thao tác)
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        Status activateStatus = statusHelperService.get(StatusEnum.BOOKING_ACTIVATE);

        // 5. Cập nhật và Lưu
        booking.setStatus(activateStatus); // Thiết lập đối tượng Status ACTIVATE
        booking.setDancer(dancer);
        bookingRepository.save(booking);

        // 6. Trả về Response
        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .status(activateStatus.getStatusName())
                .build();
    }

    @Override
    public DancerSetStatusBookingResponse rejectBookingForDancer(DancerSetStatusBookingRequest request) {

        // 1. Kiểm tra tồn tại Booking và tải đối tượng Booking
        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // 2. Kiểm tra trạng thái hiện tại phải là PENDING
        if (!StatusEnum.BOOKING_PENDING.getName().equals(booking.getStatus().getStatusName())) {
            // Ném lỗi nếu trạng thái KHÔNG phải PENDING (đã được xử lý hoặc không hợp lệ)
            throw new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND);
        }

        // 3. Lấy Dancer đang đăng nhập (người thực hiện thao tác)
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        Status inActivate = statusHelperService.get(StatusEnum.BOOKING_INACTIVATE);

        // 5. Cập nhật và Lưu
        booking.setStatus(inActivate);
        booking.setDancer(dancer);
        bookingRepository.save(booking);

        // 6. Trả về Response
        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .status(inActivate.getStatusName())
                .build();
    }

    @Override
    public DancerSetStatusBookingResponse startWorkForDancer(DancerSetStatusBookingRequest request) {

        Booking booking = bookingRepository
                .findById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        if (!StatusEnum.BOOKING_ACTIVATE.getName().equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND);
        }

        Status inProgress = statusHelperService.get(StatusEnum.BOOKING_IN_PROGRESS);

        // 3. Lấy Dancer đang đăng nhập (người thực hiện thao tác)
        Dancer dancer = dancerRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        booking.setStatus(inProgress);
        bookingRepository.save(booking);

        return DancerSetStatusBookingResponse.builder()
                .bookingId(booking.getId())
                .dancerId(dancer.getId())
                .status(inProgress.getStatusName())
                .build();
    }

    @Override
    public CrewDanceGroupResponse createCrewMember(CrewMemberCreateRequest request) {

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        CrewDanceGroup crewMember = CrewDanceGroup.builder()
                .dancer(dancer)
                .dancerName(request.getDancerName())
                .sex(request.isSex())
                .description(request.getDescription())
                .status(statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVE))
                .build();

        CrewDanceGroup savedCrewMember = crewDanceGroupRepository.save(crewMember);

        return CrewDanceGroupResponse.builder()
                .crewId(savedCrewMember.getId())
                .dancerName(savedCrewMember.getDancerName())
                .sex(savedCrewMember.isSex())
                .description(savedCrewMember.getDescription())
                .dancerStatus(savedCrewMember.getStatus().getStatusName())
                .dancerId(savedCrewMember.getDancer().getId())
                .build();
    }

    @Override
    public List<CrewDanceGroupResponse> getAllCrewMembers() {

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        List<CrewDanceGroup> crewMembers = dancer.getCrewDanceGroups().stream().toList();

        return crewMembers.stream()
                .map(crew -> CrewDanceGroupResponse.builder()
                        .crewId(crew.getId())
                        .dancerName(crew.getDancerName())
                        .dancerStatus(crew.getStatus().getStatusName())
                        .sex(crew.isSex())
                        .description(crew.getDescription())
                        .dancerId(crew.getDancer().getId())
                        .build())
                .toList();
    }

    @Override
    public CrewDanceGroupResponse getCrewMemberById(Long crewId) {

        CrewDanceGroup crewMember = crewDanceGroupRepository
                .findById(crewId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        if (!crewMember.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        return CrewDanceGroupResponse.builder()
                .crewId(crewMember.getId())
                .dancerName(crewMember.getDancerName())
                .dancerStatus(crewMember.getStatus().getStatusName())
                .sex(crewMember.isSex())
                .description(crewMember.getDescription())
                .dancerId(crewMember.getDancer().getId())
                .build();
    }

    @Override
    public CrewDanceGroupResponse updateCrewMember(CrewMemberUpdateRequest request) {

        CrewDanceGroup crewMember = crewDanceGroupRepository
                .findById(request.getCrewId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));
        if (!crewMember.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }
        if (request.getDancerName() != null) {
            crewMember.setDancerName(request.getDancerName());
        }
        if (request.getSex() != null) {
            crewMember.setSex(request.getSex());
        }
        if (request.getDescription() != null) {
            crewMember.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            Status status = statusRepository
                    .findByStatusName(request.getStatus())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));
            crewMember.setStatus(status);
        }
        CrewDanceGroup updatedCrewMember = crewDanceGroupRepository.save(crewMember);

        return CrewDanceGroupResponse.builder()
                .crewId(updatedCrewMember.getId())
                .dancerName(updatedCrewMember.getDancerName())
                .dancerStatus(updatedCrewMember.getStatus().getStatusName())
                .sex(updatedCrewMember.isSex())
                .description(updatedCrewMember.getDescription())
                .dancerId(updatedCrewMember.getDancer().getId())
                .build();
    }

    @Override
    public void deleteCrewMember(CrewMemberDeleteRequest request) {

        // 1. Lấy Dancer đang đăng nhập
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // 2. Kiểm tra quyền sở hữu và xóa
        for (Long crewId : request.getCrewIds()) {
            CrewDanceGroup crewMember = crewDanceGroupRepository
                    .findById(crewId)
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.CREW_MEMBER_NOT_FOUND));

            if (!crewMember.getDancer().getId().equals(dancer.getId())) {
                throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
            }

            // Kiểm tra nếu crew member đang trong booking thì không cho xóa
            if (crewMember.getBooking() != null) {
                throw new ApplicationException(ErrorConstant.CREW_MEMBER_IN_USE);
            }
        }

        // 3. Xóa
        crewDanceGroupRepository.deleteAllById(request.getCrewIds());
    }

    @Override
    public List<DancerScheduleResponse> getDancerSchedule() {
        // Lấy Dancer đang đăng nhập
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Lấy tất cả bookings của dancer này
        List<Booking> bookings = bookingRepository.findByUserId(dancer.getUser().getId()).stream()
                .filter(booking -> booking.getDancer() != null
                        && booking.getDancer().getId().equals(dancer.getId()))
                .toList();

        // Convert sang DancerScheduleResponse
        return bookings.stream()
                .map(booking -> DancerScheduleResponse.builder()
                        .bookingId(booking.getId())
                        .bookingDate(booking.getBookingDate())
                        .startTime(booking.getStartTime())
                        .endTime(booking.getEndTime())
                        .address(booking.getAddress())
                        .status(booking.getStatus().getStatusName())
                        .numberOfTeamMember(booking.getNumberOfTeamMember())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DancerCompleteWorkResponse completeWork(DancerCompleteWorkRequest request) {
        // Lấy Dancer đang đăng nhập
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // Lấy booking
        Booking booking = bookingRepository
                .findBookingById(request.getBookingId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.BOOKING_NOT_FOUND));

        // Kiểm tra booking thuộc về dancer này
        if (booking.getDancer() == null || !booking.getDancer().getId().equals(dancer.getId())) {
            throw new ApplicationException(ErrorConstant.UNAUTHORIZED);
        }

        // Kiểm tra trạng thái booking phải là IN_PROGRESS (đang làm việc)
        if (!StatusEnum.BOOKING_IN_PROGRESS.getName().equals(booking.getStatus().getStatusName())) {
            throw new ApplicationException(ErrorConstant.BOOKING_STATUS_INVALID);
        }

        // Xác thực QR code
        boolean isValidQr = qrCodeService.validateBookingQr(request.getQrCodeData(), request.getBookingId());
        if (!isValidQr) {
            throw new ApplicationException(ErrorConstant.INVALID_QR_CODE);
        }

        // Chuyển trạng thái booking thành BOOKING_WORK_DONE
        Status workDoneStatus = statusHelperService.get(StatusEnum.BOOKING_WORK_DONE);
        booking.setStatus(workDoneStatus);

        // Cập nhật trạng thái crew members về DANCE_CREW_ACTIVE (không còn làm việc)
        if (booking.getCrewDanceGroups() != null) {
            Status crewActiveStatus = statusHelperService.get(StatusEnum.DANCE_CREW_ACTIVE);
            for (CrewDanceGroup crew : booking.getCrewDanceGroups()) {
                crew.setStatus(crewActiveStatus);
            }
        }

        bookingRepository.save(booking);

        return DancerCompleteWorkResponse.builder()
                .bookingId(booking.getId())
                .status(workDoneStatus.getStatusName())
                .message("Hoàn thành công việc thành công. Đang chờ khách hàng xác nhận.")
                .build();
    }
}
