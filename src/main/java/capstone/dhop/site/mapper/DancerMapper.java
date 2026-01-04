package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.dto.response.dancer.DancerExperienceResponse;
import capstone.dhop.site.dto.response.dancer.DancerProfileResponse;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import capstone.dhop.site.model.CrewDanceGroup;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.DancerProfile;
import capstone.dhop.site.model.UserSubscription;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.util.HibernateUtils;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class DancerMapper {
    public static DancerDetailResponse buildDancerResponse(Dancer dancer) {
        // Map areas
        var areaResponses = dancer.getAreas().stream().map(AreaMapper::from).collect(Collectors.toSet());

        // Map dance types
        var danceTypeResponses =
                dancer.getDanceTypes().stream().map(DanceTypeMapper::build).collect(Collectors.toSet());

        // Map profiles (videos, images, achievements, experiences)
        List<DancerProfileResponse> profileResponses = dancer.getProfiles().stream()
                .map(DancerMapper::toProfileResponse)
                .toList();

        // Map crews (thành viên nhóm nhảy gốc của dancer)
        List<CrewDanceGroupResponse> crewResponses = dancer.getCrewDanceGroups().stream()
                .map(DancerMapper::toCrewResponse)
                .toList();

        List<ExtraServiceResponse> extraServices = dancer.getExtraServices().stream()
                .map(extra -> ExtraServiceResponse.builder()
                        .id(extra.getId())
                        .name(extra.getName())
                        .description(extra.getDescription())
                        .price(extra.getPrice())
                        .build())
                .toList();

        // Lấy danh sách subscription đang active của user (ví dụ VIP, BASE)
        List<String> activeSubscriptions = dancer.getUser() != null
                ? dancer.getUser().getUserSubscriptions().stream()
                        .filter(us -> Boolean.TRUE.equals(us.getIsActive()))
                        .filter(us -> us.getStatus() != null
                                && StatusEnum.USER_SUBSCRIPTION_ACTIVE
                                        .getName()
                                        .equals(us.getStatus().getStatusName()))
                        .map(UserSubscription::getSubscription)
                        .filter(sub -> sub != null && sub.getName() != null)
                        .map(sub -> sub.getName())
                        .toList()
                : List.of();

        return DancerDetailResponse.builder()
                .dancerId(dancer.getId())
                .uuid(dancer.getUser() != null ? dancer.getUser().getUserUUID() : null)
                .avatar(dancer.getUser() != null ? dancer.getUser().getAvatar() : null)
                .email(dancer.getUser() != null ? dancer.getUser().getEmail() : null)
                .phone(dancer.getUser() != null ? dancer.getUser().getPhone() : null)
                .about(dancer.getAbout())
                .danceGroupName(dancer.getDanceCrewName())
                .teamSize(dancer.getTeamSize())
                .bankAccount(dancer.getBankAccount())
                .businessLicense(dancer.getBusinessLicense())
                .price(dancer.getPrice())
                .yearExperience(dancer.getYearExperience())
                .area(areaResponses)
                .danceType(danceTypeResponses)
                .profiles(profileResponses)
                .extraServices(extraServices)
                .crews(crewResponses)
                .subscriptions(activeSubscriptions)
                .build();
    }

    private static DancerProfileResponse toProfileResponse(DancerProfile profile) {
        if (profile == null) {
            return null;
        }
        
        // ✅ Sử dụng HibernateUtils để xử lý lazy collections an toàn
        Set<String> videos = HibernateUtils.safeGetSet(profile.getVideos());
        Set<String> images = HibernateUtils.safeGetSet(profile.getImages());
        Set<String> achievements = HibernateUtils.safeGetSet(profile.getAchievements());
        
        List<DancerExperienceResponse> experiences = HibernateUtils.safeGetCollection(profile.getExperiences())
                .stream()
                .map(exp -> DancerExperienceResponse.builder()
                        .id(exp.getId())
                        .title(exp.getTitle())
                        .subject(exp.getSubject())
                        .years(exp.getYears())
                        .build())
                .toList();

        return DancerProfileResponse.builder()
                .profileId(profile.getId())
                .videos(videos)
                .images(images)
                .achievements(achievements)
                .experiences(experiences)
                .build();
    }

    private static CrewDanceGroupResponse toCrewResponse(CrewDanceGroup crew) {
        return CrewDanceGroupResponse.builder()
                .crewId(crew.getId())
                .dancerName(crew.getDancerName())
                .dancerStatus(crew.getStatus() != null ? crew.getStatus().getDescription() : null)
                .statusEnumName(crew.getStatus() != null ? crew.getStatus().getStatusName() : null)
                .sex(crew.isSex())
                .description(crew.getDescription())
                .dancerId(crew.getDancer() != null ? crew.getDancer().getId() : null)
                .build();
    }
}
