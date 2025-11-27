package capstone.dhop.site.model.enums;

public enum ComplainType {
    // Hủy booking
    CANCELLATION_PERSONAL_REASON("Hủy booking vì lý do cá nhân"),
    CANCELLATION_SERVICE_PROVIDER("Nhà cung cấp tự ý hủy"),
    CANCELLATION_WITHOUT_AGREEMENT("Nhà cung cấp hủy chưa thống nhất"),
    CANCELLATION_SYSTEM_ERROR("Khiếu nại lỗi hệ thống về giao dịch/phí hủy"),
    
    // Chất lượng hiệu suất
    QUALITY_NO_SHOW("Nhóm nhảy/biên đạo không xuất hiện"),
    QUALITY_LATE_CHOREOGRAPHER("Biên đạo đến trễ"),
    QUALITY_LATE_DANCER("Nhóm nhảy đến trễ"),
    QUALITY_LATE_CUSTOMER("Khách hàng đến trễ"),
    QUALITY_CREW_LESS("Số lượng thành viên thiếu"),
    QUALITY_NOT_AS_DESCRIBED("Chất lượng không như mô tả"),
    QUALITY_COSTUME_WRONG("Trang phục sai, không đúng mô tả"),
    QUALITY_TECHNIQUE_WRONG("Kỹ thuật sai, không đúng mô tả"),
    QUALITY_TIME_CUT_CHOREOGRAPHER("Thời lượng buổi tập bị cắt ngắn (biên đạo)"),
    QUALITY_TIME_CUT_DANCE_GROUP("Thời lượng buổi diễn bị cắt ngắn (nhóm nhảy)"),
    QUALITY_UNPROFESSIONAL_ATTITUDE("Thái độ không chuyên nghiệp");
    
    private final String description;
    
    ComplainType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}

