package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.UserSubscription;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.util.HibernateUtils;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ChoreographerMapper {

    public static ChoreographerDetailResponse buildChoreographerDetailResponse(Choreography choreography) {
        var user = choreography.getUser();

        // Nếu vì lý do nào đó choreography chưa gắn user, trả về rỗng để tránh NPE
        if (user == null) {
            return ChoreographerDetailResponse.builder()
                    .choreographyId(choreography.getId())
                    .about(choreography.getAbout())
                    .price(choreography.getPrice())
                    .yearExperience(choreography.getYearExperience())
                    .nickname(choreography.getNickName())
                    .bankAccount(choreography.getBankAccount())
                    .businessLicense(choreography.getBusinessLicense())
                    .identificationDocument(choreography.getIdentificationDocument())
                    .area(choreography.getAreas().stream().map(AreaMapper::from).collect(Collectors.toSet()))
                    .danceType(choreography.getDanceTypes().stream()
                            .map(DanceTypeMapper::build)
                            .collect(Collectors.toSet()))
                    .profiles(null)
                    .extraServices(choreography.getExtraServices().stream()
                            .map(es -> es == null
                                    ? null
                                    : capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse.builder()
                                            .id(es.getId())
                                            .name(es.getName())
                                            .description(es.getDescription())
                                            .price(es.getPrice())
                                            .build())
                            .filter(java.util.Objects::nonNull)
                            .toList())
                    .subscriptions(java.util.List.of())
                    .build();
        }

        // Lấy danh sách subscription đang active của user (ví dụ VIP, BASE)
        var activeSubscriptions = user != null
                ? user.getUserSubscriptions().stream()
                        .filter(us -> Boolean.TRUE.equals(us.getIsActive()))
                        .filter(us -> us.getStatus() != null
                                && StatusEnum.USER_SUBSCRIPTION_ACTIVE
                                        .getName()
                                        .equals(us.getStatus().getStatusName()))
                        .map(UserSubscription::getSubscription)
                        .filter(sub -> sub != null && sub.getName() != null)
                        .map(sub -> sub.getName())
                        .toList()
                : java.util.List.<String>of();

        return ChoreographerDetailResponse.builder()
                .choreographyId(choreography.getId())
                .about(choreography.getAbout())
                .price(choreography.getPrice())
                .yearExperience(choreography.getYearExperience())
                .nickname(choreography.getNickName())
                .bankAccount(choreography.getBankAccount())
                .businessLicense(choreography.getBusinessLicense())
                .identificationDocument(choreography.getIdentificationDocument())
                .area(choreography.getAreas().stream().map(AreaMapper::from).collect(Collectors.toSet()))
                .danceType(choreography.getDanceTypes().stream()
                        .map(DanceTypeMapper::build)
                        .collect(Collectors.toSet()))
                .phone(user.getPhone())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .userUUID(user.getUserUUID())
                .name(user.getName())
                .userId(user.getId())
                .subscriptions(activeSubscriptions)
                .profiles(null)
                .build();
    }

    public static ChoreographerResponse toResponse(Choreography c) {
        if (c == null) return null;

        var u = c.getUser();

        return ChoreographerResponse.builder()
                .choreographyId(c.getId())
                .about(c.getAbout())
                .price(c.getPrice())
                .yearExperience(c.getYearExperience())
                .nickname(c.getNickName())
                .bankAccount(c.getBankAccount())
                .businessLicense(c.getBusinessLicense())
                .identificationDocument(c.getIdentificationDocument())
                .area(c.getAreas().stream().map(AreaMapper::from).collect(Collectors.toSet()))
                .danceType(
                        c.getDanceTypes().stream().map(DanceTypeMapper::build).collect(Collectors.toSet()))
                .avatar(u != null ? u.getAvatar() : null)
                .name(u != null ? u.getName() : null)
                .phone(u != null ? u.getPhone() : null)
                .email(u != null ? u.getEmail() : null)
                .userUUID(u != null ? u.getUserUUID() : null)
                .performances(HibernateUtils.safeGetCollection(c.getPerformances()).stream()
                        .map(PerformanceMapper::from)
                        .collect(Collectors.toList()))
                .profiles(HibernateUtils.safeGetCollection(c.getProfiles()).stream()
                        .map(ChoreographerProfileMapper::build)
                        .collect(Collectors.toList()))
                .build();
    }
}
