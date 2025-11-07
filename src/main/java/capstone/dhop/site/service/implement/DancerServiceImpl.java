package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.dancer.DancerUpdateRequest;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Area;
import capstone.dhop.site.model.DanceType;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.DancerProfile;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.AreaService;
import capstone.dhop.site.service.interfaces.DanceTypeService;
import capstone.dhop.site.service.interfaces.DancerService;
import jakarta.transaction.Transactional;
import java.util.Set;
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
    private final AreaService areaService;
    private final DanceTypeService danceTypeService;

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
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        Dancer dancer = dancerRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        dancer.setDanceCrewName(request.getDanceCrewName());
        dancer.setTeamSize(request.getTeamSize());
        dancer.setPrice(request.getPrice());
        dancer.setYearExperience(request.getYearExperience());
        dancer.setBankAccount(request.getBankAccount());

        Set<Area> area = areaService.findBatchArea(request.getArea());
        dancer.setAreas(area);

        Set<DanceType> danceType = danceTypeService.findBatchDanceType(request.getDanceType());
        dancer.setDanceTypes(danceType);

        dancerRepository.save(dancer);
    }
}
