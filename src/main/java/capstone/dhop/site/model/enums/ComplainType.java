package capstone.dhop.site.model.enums;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public enum ComplainType {

    // --- NHÓM 1: CHUNG (COMMON) ---
    CANCELLATION_PERSONAL_REASON("Hủy booking vì lý do cá nhân", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),
    CANCELLATION_SYSTEM_ERROR(
            "Khiếu nại lỗi hệ thống về giao dịch/phí hủy", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),

    // --- NHÓM 2: CUSTOMER complain về nhà cung cấp ---
    CANCELLATION_SERVICE_PROVIDER("Nhà cung cấp tự ý hủy", RoleEnum.USER),
    CANCELLATION_WITHOUT_AGREEMENT("Nhà cung cấp hủy chưa thống nhất", RoleEnum.USER),

    QUALITY_NO_SHOW("Nhóm nhảy/biên đạo không xuất hiện", RoleEnum.USER),
    QUALITY_LATE_CHOREOGRAPHER("Biên đạo đến trễ", RoleEnum.USER),
    QUALITY_LATE_DANCER("Nhóm nhảy đến trễ", RoleEnum.USER),
    QUALITY_CREW_LESS("Số lượng thành viên thiếu", RoleEnum.USER),
    QUALITY_NOT_AS_DESCRIBED("Chất lượng không như mô tả", RoleEnum.USER),
    QUALITY_COSTUME_WRONG("Trang phục sai, không đúng mô tả", RoleEnum.USER),
    QUALITY_TECHNIQUE_WRONG("Kỹ thuật sai, không đúng mô tả", RoleEnum.USER),
    QUALITY_TIME_CUT_CHOREOGRAPHER("Thời lượng buổi tập bị cắt ngắn (biên đạo)", RoleEnum.USER),
    QUALITY_TIME_CUT_DANCE_GROUP("Thời lượng buổi diễn bị cắt ngắn (nhóm nhảy)", RoleEnum.USER),

    // --- NHÓM 3: Provider complain về khách ---
    QUALITY_LATE_CUSTOMER("Khách hàng đến trễ", RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),

    // --- NHÓM 4: Dùng cho cả hai ---
    QUALITY_UNPROFESSIONAL_ATTITUDE(
            "Thái độ không chuyên nghiệp", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),

    // --- NHÓM 5: SUBSCRIPTION COMPLAIN ---
    SUBSCRIPTION_NOT_ACTIVATED(
            "Gói đăng ký không được kích hoạt", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),
    SUBSCRIPTION_EXPIRED_EARLY(
            "Gói đăng ký hết hạn sớm hơn dự kiến", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),
    SUBSCRIPTION_FEATURE_NOT_WORKING(
            "Tính năng gói đăng ký không hoạt động", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),
    SUBSCRIPTION_PAYMENT_ISSUE("Vấn đề thanh toán gói đăng ký", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),
    SUBSCRIPTION_OTHER("Khiếu nại khác về gói đăng ký", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),

    // --- NHÓM 6: GENERAL SYSTEM COMPLAIN ---
    SYSTEM_ERROR("Lỗi hệ thống", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),
    SYSTEM_PAYMENT_ERROR("Lỗi thanh toán hệ thống", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),
    SYSTEM_ACCOUNT_ISSUE("Vấn đề về tài khoản", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY),
    SYSTEM_OTHER("Khiếu nại khác về hệ thống", RoleEnum.USER, RoleEnum.DANCER, RoleEnum.CHOREOGRAPHY);

    private final String description;
    private final Set<RoleEnum> supportedRoles;

    ComplainType(String description, RoleEnum... roles) {
        this.description = description;
        this.supportedRoles = roles == null || roles.length == 0
                ? Collections.emptySet()
                : Collections.unmodifiableSet(EnumSet.copyOf(Arrays.asList(roles)));
    }

    public String getDescription() {
        return description;
    }

    public Set<RoleEnum> getSupportedRoles() {
        return supportedRoles;
    }

    public boolean supports(RoleEnum role) {
        return role == null || supportedRoles.isEmpty() || supportedRoles.contains(role);
    }
}
