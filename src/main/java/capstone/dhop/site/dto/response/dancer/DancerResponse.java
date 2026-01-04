package capstone.dhop.site.dto.response.dancer;

import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.mapper.AreaMapper;
import capstone.dhop.site.mapper.DanceTypeMapper;
import capstone.dhop.site.mapper.DancerProfileMapper;
import capstone.dhop.site.mapper.PerformanceMapper;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.util.HibernateUtils;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DancerResponse {

    private Long userId;

    private Long id;

    private String userUUID;

    private String about;

    private String danceGroupName;

    private Integer teamSize;

    private String bankAccount;

    private String businessLicense;

    private BigDecimal price;

    private String status;

    private Integer yearExperience;

    private String avatar; // Avatar của dancer

    private Set<AreaResponse> area;

    private Set<DanceTypeResponse> danceType;

    private List<PerformanceResponse> performances;

    private List<DancerProfileResponse> profiles;

    public static DancerResponse buildDancerResponse(Dancer response) {
        return DancerResponse.builder()
                .userId(response.getUser().getId())
                .id(response.getId())
                .about(response.getAbout())
                .danceGroupName(response.getDanceCrewName())
                .teamSize(response.getTeamSize())
                .bankAccount(response.getBankAccount())
                .businessLicense(response.getBusinessLicense())
                .price(response.getPrice())
                .yearExperience(response.getYearExperience())
                .userUUID(response.getUser().getUserUUID())
                .status(response.getStatus().getStatusName())
                .avatar(response.getUser() != null ? response.getUser().getAvatar() : null)
                .area(
                        response.getAreas() != null
                                ? response.getAreas().stream()
                                        .map(AreaMapper::from)
                                        .collect(Collectors.toSet())
                                : null)
                .danceType(
                        response.getDanceTypes() != null
                                ? response.getDanceTypes().stream()
                                        .map(DanceTypeMapper::build)
                                        .collect(Collectors.toSet())
                                : null)
                .performances(
                        response.getPerformances() != null
                                ? HibernateUtils.safeGetCollection(response.getPerformances()).stream()
                                        .map(PerformanceMapper::from)
                                        .toList()
                                : null)
                .profiles(
                        response.getProfiles() != null
                                ? HibernateUtils.safeGetCollection(response.getProfiles()).stream()
                                        .map(DancerProfileMapper::build)
                                        .toList()
                                : null)
                .build();
    }

    /**
     * Build DancerResponse for list view - không load performances và profiles để tối ưu performance
     * Sử dụng method này cho các API get list để tránh load quá nhiều dữ liệu không cần thiết
     */
    public static DancerResponse buildDancerResponseForListView(Dancer response) {
        return DancerResponse.builder()
                .userId(response.getUser().getId())
                .id(response.getId())
                .about(response.getAbout())
                .danceGroupName(response.getDanceCrewName())
                .teamSize(response.getTeamSize())
                .bankAccount(response.getBankAccount())
                .businessLicense(response.getBusinessLicense())
                .price(response.getPrice())
                .yearExperience(response.getYearExperience())
                .userUUID(response.getUser().getUserUUID())
                .status(response.getStatus().getStatusName())
                .avatar(response.getUser() != null ? response.getUser().getAvatar() : null)
                .area(
                        response.getAreas() != null
                                ? response.getAreas().stream()
                                        .map(AreaMapper::from)
                                        .collect(Collectors.toSet())
                                : null)
                .danceType(
                        response.getDanceTypes() != null
                                ? response.getDanceTypes().stream()
                                        .map(DanceTypeMapper::build)
                                        .collect(Collectors.toSet())
                                : null)
                .performances(null) // Không load performances cho list view để tối ưu performance
                .profiles(null) // Không load profiles cho list view để tối ưu performance
                .build();
    }
}
