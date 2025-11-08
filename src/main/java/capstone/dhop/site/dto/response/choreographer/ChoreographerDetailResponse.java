package capstone.dhop.site.dto.response.choreographer;

import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.model.Choreography;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ChoreographerDetailResponse {

    private Long userId;

    private Long choreographyId;

    private String about;

    private BigDecimal price;

    private Integer yearExperience;

    private String nickname;

    private String bankAccount;

    private String businessLicense;

    private String identificationDocument;

    private Set<AreaResponse> area;

    private Set<DanceTypeResponse> danceType;

    private String avatar;

    private String name;

    private String phone;

    private String email;

    private String userUUID;

    private List<ChoreographerProfileResponse> profiles;

    public static ChoreographerDetailResponse mappingToDto(
            Choreography choreography, List<ChoreographerProfileResponse> profiles) {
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
                .danceType(choreography.getDanceTypes().stream()
                        .map(DanceTypeResponse::from)
                        .collect(Collectors.toSet()))
                .phone(choreography.getUser().getPhone())
                .email(choreography.getUser().getEmail())
                .avatar(choreography.getUser().getAvatar())
                .userUUID(choreography.getUser().getUserUUID())
                .name(choreography.getUser().getName())
                .profiles(profiles)
                .userId(choreography.getUser().getId())
                .build();
    }

    public static ChoreographerDetailResponse mappingToDto(Choreography choreography) {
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
                .danceType(choreography.getDanceTypes().stream()
                        .map(DanceTypeResponse::from)
                        .collect(Collectors.toSet()))
                .phone(choreography.getUser().getPhone())
                .email(choreography.getUser().getEmail())
                .avatar(choreography.getUser().getAvatar())
                .userUUID(choreography.getUser().getUserUUID())
                .name(choreography.getUser().getName())
                .userId(choreography.getUser().getId())
                .build();
    }
}
