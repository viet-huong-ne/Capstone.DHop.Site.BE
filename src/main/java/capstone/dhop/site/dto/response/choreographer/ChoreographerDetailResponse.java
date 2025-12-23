package capstone.dhop.site.dto.response.choreographer;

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

    private Double averageRating;

    private List<ExtraServiceResponse> extraServices;

    private Boolean canAcceptNewBooking; // Có thể nhận booking mới không (dựa trên booking limit)

    // Danh sách tên gói subscription đang active của user (ví dụ: VIP, BASE)
    private List<String> subscriptions;
}
