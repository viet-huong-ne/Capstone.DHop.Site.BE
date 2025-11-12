package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.dancer.DancerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.CrewDanceGroup;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.DancerProfile;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.CrewDanceGroupRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.DancerService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Dancer Service")
@Transactional(rollbackOn = ApplicationException.class)
class DancerServiceImpl implements DancerService {
    private final DancerRepository dancerRepository;
    private final UserRepository userRepository;
    private final CrewDanceGroupRepository crewDanceGroupRepository;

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
        userRepository.updateBasicInfo(user.getId(), request.getName(), request.getAvatar());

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
    }


}
