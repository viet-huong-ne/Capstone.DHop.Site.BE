package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.choreographer.ChoreographerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerExperienceResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerProfileResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.ChoreographerProfile;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.ChoreographerProfileRepository;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.AreaService;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import capstone.dhop.site.service.interfaces.DanceTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j(topic = "Choreography Service")
class ChoreographyServiceImpl implements ChoreographyService {
    private final TrainingSessionRepository trainingSessionRepository;
    private final ChoreographyRepository choreographyRepository;
    private final AreaService areaService;
    private final DanceTypeService danceTypeService;
    private final ChoreographerProfileRepository choreographerProfileRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public List<TrainingSessionResponse> getChoreographyBookingSchedule(
            Long id, LocalDate startTime, LocalDate endTime) {
        if (startTime.isAfter(endTime)) {
            throw new ApplicationException(ErrorConstant.START_BEFORE_END);
        }

        List<TrainingSession> choreographyBookingSchedule =
                trainingSessionRepository.getChoreographyBookingSchedule(id, startTime, endTime);

        return choreographyBookingSchedule.stream()
                .map(list -> TrainingSessionResponse.builder()
                        .id(list.getId())
                        .durationMinutes(list.getDurationMinutes())
                        .scheduledTime(list.getScheduledTime())
                        .endTime(list.getScheduledTime().plusMinutes(list.getDurationMinutes()))
                        .sessionNo(list.getSessionNo())
                        .statusName(list.getStatus().getDescription())
                        .build())
                .toList();
    }

    @Override
    public ChoreographerDetailResponse getChoreography(Long choreographerId) {
        Choreography choreography = choreographyRepository
                .findDetailById(choreographerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        List<ChoreographerProfileResponse> profiles =
                choreographerProfileRepository.findByChoreography(choreography).stream()
                        .map(p -> ChoreographerProfileResponse.builder()
                                .profileId(p.getId())
                                .experiences(p.getExperiences().stream()
                                        .map(ChoreographerExperienceResponse::from)
                                        .toList())
                                .achievements(p.getAchievements())
                                .videos(p.getVideos())
                                .images(p.getImages())
                                .build())
                        .toList();

        return ChoreographerDetailResponse.mappingToDto(choreography, profiles);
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

        userRepository.updateBasicInfo(user.getId(), request.getName(), request.getAvatar());
        applicationEventPublisher.publishEvent(new UserProfileUpdateEvent(this, user.getUserUUID(), user.getAvatar(), user.getName()));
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
    }
}
