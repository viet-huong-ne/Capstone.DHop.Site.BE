package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.choreographer.ChoreographerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerExperienceResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerProfileResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.repository.ChoreographerProfileRepository;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.service.interfaces.AreaService;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import capstone.dhop.site.service.interfaces.DanceTypeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
                choreographerProfileRepository.findByChoreography(choreography)
                        .stream()
                        .map(p -> ChoreographerProfileResponse.builder()
                                .profileId(p.getId())
                                .experiences(p.getExperiences().stream()
                                        .map(ChoreographerExperienceResponse::from)
                                        .toList())
                                .achievements(p.getAchievements())
                                .videos(p.getVideos())
                                .images(p.getImages())
                                .build()
                        )
                        .toList();

        return ChoreographerDetailResponse.builder()
                .choreographyId(choreography.getId())
                .about(choreography.getAbout())
                .price(choreography.getPrice())
                .yearExperience(choreography.getYearExperience())
                .nickname(choreography.getNickName())
                .bankAccount(choreography.getBankAccount())
                .businessLicense(choreography.getBusinessLicense())
                .identificationDocument(choreography.getIdentificationDocument())
                .area(choreography.getAreas().stream().map(AreaResponse::from).collect(Collectors.toSet()))
                .danceType(choreography.getDanceTypes().stream().map(DanceTypeResponse::from).collect(Collectors.toSet()))
                .phone(choreography.getUser().getPhone())
                .email(choreography.getUser().getEmail())
                .avatar(choreography.getUser().getAvatar())
                .name(choreography.getUser().getName())
                .userId(choreography.getUser().getId())
                .profiles(profiles)
                .build();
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
    public void choreographerUpdateInformation(ChoreographerUpdateRequest request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        Choreography choreography = choreographyRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        User user = choreography.getUser();
        user.setAvatar(request.getAvatar());
        choreography.setNickName(request.getNickname());
        choreography.setPrice(request.getPrice());
        choreography.setYearExperience(request.getYearExperience());
        choreography.setBankAccount(request.getBankAccount());

        Set<DanceType> danceType = danceTypeService.findBatchDanceType(request.getDanceType());
        choreography.setDanceTypes(danceType);
        Set<Area> area = areaService.findBatchArea(request.getArea());
        choreography.setAreas(area);

        choreographyRepository.save(choreography);
    }
}
