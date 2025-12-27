package capstone.dhop.site.service.implement;

import static capstone.dhop.site.model.enums.StatusEnum.CHOREOGRAPHER_PENDING_APPROVAL;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.choreographer.ChoreographerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerFeedbackPageResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerProfileResponse;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.BookingFeedBackMapper;
import capstone.dhop.site.mapper.ChoreographerMapper;
import capstone.dhop.site.mapper.ChoreographerProfileMapper;
import capstone.dhop.site.mapper.TrainingSessionMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.repository.*;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.BookingLimitService;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.modelmapper.ModelMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j(topic = "Choreography Service")
class ChoreographyServiceImpl implements ChoreographyService {
    private final TrainingSessionRepository trainingSessionRepository;
    private final ChoreographyRepository choreographyRepository;
    private final ChoreographerProfileRepository choreographerProfileRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;
    private final BookingFeedbackRepository bookingFeedbackRepository;
    private final ModelMapper modelMapper;
    private final BookingLimitService bookingLimitService;
    private final AuthService authService;
    private final StatusHelperService statusHelperService;

    @Override
    public List<TrainingSessionResponse> getChoreographyBookingSchedule(
            Long id, LocalDate startTime, LocalDate endTime) {
        if (startTime.isAfter(endTime)) {
            throw new ApplicationException(ErrorConstant.START_BEFORE_END);
        }

        List<TrainingSession> choreographyBookingSchedule =
                trainingSessionRepository.getChoreographyBookingSchedule(id, startTime, endTime);

        // Initialize lazy collections for booking.dancer to avoid LazyInitializationException
        for (TrainingSession session : choreographyBookingSchedule) {
            if (session.getBooking() != null && session.getBooking().getDancer() != null) {
                Hibernate.initialize(session.getBooking().getDancer().getProfiles());
                Hibernate.initialize(session.getBooking().getDancer().getPerformances());
                if (session.getBooking().getDancer().getProfiles() != null) {
                    session.getBooking().getDancer().getProfiles().forEach(profile -> {
                        profile.getVideos().size(); // Force load videos collection
                        profile.getImages().size(); // Force load images collection
                        profile.getAchievements().size(); // Force load achievements collection
                        profile.getExperiences().size(); // Force load experiences collection
                    });
                }
                if (session.getBooking().getDancer().getPerformances() != null) {
                    session.getBooking().getDancer().getPerformances().forEach(performance -> {
                        performance.getVideos().size(); // Force load videos collection
                        performance.getImages().size(); // Force load images collection
                    });
                }
            }
        }

        return choreographyBookingSchedule.stream()
                .map(TrainingSessionMapper::buildTrainingSession)
                .toList();
    }

    @Override
    public ChoreographerDetailResponse getChoreography(Long choreographerId) {
        Choreography choreography = choreographyRepository
                .findDetailById(choreographerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        // Initialize ElementCollections for profiles to avoid lazy initialization exception
        initializeChoreographyProfileElementCollections(choreography);

        List<ChoreographerProfileResponse> profiles =
                choreographerProfileRepository.findByChoreography(choreography).stream()
                        .map(ChoreographerProfileMapper::build)
                        .toList();

        ChoreographerDetailResponse choreographerDetailResponse =
                ChoreographerMapper.buildChoreographerDetailResponse(choreography);
        choreographerDetailResponse.setProfiles(profiles);

        // Calculate average rating
        Double averageRating = bookingFeedbackRepository.calculateAverageRatingByUserId(
                choreography.getUser().getId());
        choreographerDetailResponse.setAverageRating(
                averageRating != null ? Math.round(averageRating * 10.0) / 10.0 : 0.0);
        List<ExtraServiceResponse> extraServices = choreography.getExtraServices().stream()
                .map(es -> modelMapper.map(es, ExtraServiceResponse.class))
                .collect(Collectors.toList());
        choreographerDetailResponse.setExtraServices(extraServices);

        // Check booking limit
        boolean canAccept = bookingLimitService.canAcceptNewBooking(choreography.getUser());
        choreographerDetailResponse.setCanAcceptNewBooking(canAccept);

        return choreographerDetailResponse;
    }

    @Override
    public void choreographerUpdateProfile(UserUpdateProfile request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        Choreography choreography = choreographyRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        choreography.setAbout(request.getBio());

        ChoreographerProfile profile;
        if (choreography.getProfiles().isEmpty()) {
            profile = ChoreographerProfile.builder().choreography(choreography).build();
            choreography.getProfiles().add(profile);
        } else {
            profile = choreography.getProfiles().iterator().next();
        }

        profile.updatePerformances(request.getPerformances());

        profile.updateAchievements(request.getAchievements());

        profile.updateExperiences(request.getExperiences());
    }

    @Override
    @Transactional
    public void choreographerUpdateInformation(ChoreographerUpdateRequest request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        Choreography choreography = choreographyRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        User user = choreography.getUser();

        userRepository.updateBasicInfo(user.getId(), request.getName(), request.getAvatar(), request.getPhone());

        choreographyRepository.updateBasicInfo(
                choreography.getId(),
                request.getNickname(),
                request.getPrice(),
                request.getYearExperience(),
                request.getBankAccount());

        choreographyRepository.deleteDanceTypes(choreography.getId());
        if (!request.getDanceType().isEmpty()) {
            choreographyRepository.insertDanceTypes(choreography.getId(), request.getDanceType());
        }

        choreographyRepository.deleteAreas(choreography.getId());
        if (!request.getArea().isEmpty()) {
            choreographyRepository.insertAreas(choreography.getId(), request.getArea());
        }

        applicationEventPublisher.publishEvent(
                new UserProfileUpdateEvent(this, user.getUserUUID(), user.getAvatar(), user.getName()));
    }

    @Override
    public ChoreographerFeedbackPageResponse getChoreographerById(Long choreographerId, Pageable pageable) {
        Choreography choreography = choreographyRepository
                .findDetailById(choreographerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        Long userId = choreography.getUser().getId();

        // Calculate average rating
        Double averageRating = bookingFeedbackRepository.calculateAverageRatingByUserId(userId);
        Double roundedRating = averageRating != null ? Math.round(averageRating * 10.0) / 10.0 : 0.0;

        // Get paginated feedbacks
        org.springframework.data.domain.Page<BookingFeedback> feedbacks =
                bookingFeedbackRepository.findByToUserIdOrderByCreatedAtDesc(userId, pageable);

        // Map to response
        List<BookingFeedbackResponse> feedbackResponses =
                feedbacks.map(BookingFeedBackMapper::build).toList();

        return ChoreographerFeedbackPageResponse.builder()
                .pageNo(pageable.getPageNumber() + 1)
                .pageSize(pageable.getPageSize())
                .totalPage(feedbacks.getTotalPages())
                .totalElements(feedbacks.getTotalElements())
                .avgRating(roundedRating)
                .items(feedbackResponses)
                .build();
    }

    @Override
    @Transactional
    public ResponseData resubmitChoreographerApplication() {
        User user = authService.getCurrentUser();
        Choreography choreography = user.getChoreography();
        choreography.setStatus(statusHelperService.get(CHOREOGRAPHER_PENDING_APPROVAL));
        choreographyRepository.save(choreography);
        return ResponseData.builder()
                .code(null)
                .message("Nộp lại đơn thành công")
                .result(null)
                .build();
    }

    /**
     * Initialize ElementCollections for Choreography profiles to avoid lazy initialization exception
     */
    private void initializeChoreographyProfileElementCollections(Choreography choreography) {
        if (choreography == null) {
            return;
        }
        Hibernate.initialize(choreography.getProfiles());
        if (choreography.getProfiles() != null && !choreography.getProfiles().isEmpty()) {
            for (ChoreographerProfile profile : choreography.getProfiles()) {
                // Force initialize ElementCollections
                Hibernate.initialize(profile.getVideos());
                Hibernate.initialize(profile.getImages());
                Hibernate.initialize(profile.getAchievements());
                Hibernate.initialize(profile.getExperiences());
            }
        }
    }
}
