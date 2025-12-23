package capstone.dhop.site.dto.response.dancer;

import capstone.dhop.site.dto.response.DanceTypeResponse;
import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.extra_service.ExtraServiceResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class DancerDetailResponse {
    private Long dancerId;

    private String uuid;

    private String avatar;

    private String email;

    private String phone;

    private String about;

    private String danceGroupName;

    private Integer teamSize;

    private String bankAccount;

    private String businessLicense;

    private BigDecimal price;

    private Integer yearExperience;

    private Set<AreaResponse> area;

    private Set<DanceTypeResponse> danceType;

    private List<DancerProfileResponse> profiles;

    private Double averageRating;

    // Danh sách crew (thành viên nhóm nhảy) thuộc dancer này
    private List<CrewDanceGroupResponse> crews;

    // Danh sách dịch vụ bổ sung mà nhóm nhảy cung cấp
    private List<ExtraServiceResponse> extraServices;

    private Boolean canAcceptNewBooking; // Có thể nhận booking mới không (dựa trên booking limit)

    // Danh sách tên gói subscription đang active của user (ví dụ: VIP, BASE)
    private List<String> subscriptions;
}
