package capstone.dhop.site.configuration.application;

import capstone.dhop.site.model.DanceType;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.service.interfaces.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * This class is responsible for initializing application data at startup.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j(topic = "Application Data Initializer")
class ApplicationDataInitializer implements CommandLineRunner {

    private final AdminService adminService;
    private final AreaService areaService;
    private final DanceTypeService danceTypeService;
    private final StatusService statusService;
    private final SubscriptionService subscriptionService;

    @Override
    public void run(String... args) {
        String cityName = "Hồ Chí Minh";
        areaService.importAreas(cityName, WARDS);
        danceTypeService.importDanceType(danceTypes);

        log.info("Loading status cache from database...");

        for (StatusEnum status : StatusEnum.values()) {
            createStatus(status);
        }

        log.info("Loading status cache from database successful.");
        subscriptionService.defaultSubscriptionPack();
        adminService.defaultStaff();
        String defaultAdmin = adminService.defaultAdmin();
        if (defaultAdmin != null) {
            adminService.initData("db/data/dancer.sql");
            adminService.initData("db/data/choreographer.sql");
            adminService.initData("db/data/users.sql");
            adminService.initData("db/data/booking_goal.sql");
            adminService.initData("db/data/student_level.sql");
        }
    }

    private void createStatus(StatusEnum statusEnum) {
        try {
            statusService.findStatusOrCreate(statusEnum.getType(), statusEnum.getName(), statusEnum.getDescription());
            log.debug("✓ [{}] {}", statusEnum.getType(), statusEnum.getName());
        } catch (Exception e) {
            log.error(
                    "✗ Failed to create status [{}] {}: {}",
                    statusEnum.getType(),
                    statusEnum.getName(),
                    e.getMessage());
        }
    }

    private static final List<DanceType> danceTypes = List.of(
            DanceType.builder()
                    .type("Hip Hop")
                    .description("Phong cách nhảy đường phố mạnh mẽ, giàu năng lượng và tự do sáng tạo.")
                    .build(),
            DanceType.builder()
                    .type("Ballet")
                    .description("Nhảy cổ điển với kỹ thuật cao, mang tính nghệ thuật và biểu cảm.")
                    .build(),
            DanceType.builder()
                    .type("Contemporary")
                    .description("Kết hợp ballet và hiện đại, thể hiện cảm xúc qua chuyển động mượt mà.")
                    .build(),
            DanceType.builder()
                    .type("Jazz")
                    .description("Nhịp điệu nhanh, động tác dứt khoát, thường thấy trong nhạc kịch.")
                    .build(),
            DanceType.builder()
                    .type("Breakdance")
                    .description("Một nhánh của hip hop, nổi bật với các động tác xoay, lộn, và kỹ năng thể lực.")
                    .build(),
            DanceType.builder()
                    .type("Popping")
                    .description("Kỹ thuật giật cơ và kiểm soát cơ thể theo nhịp nhạc điện tử hoặc funk.")
                    .build(),
            DanceType.builder()
                    .type("Locking")
                    .description("Phong cách sôi động với các động tác khóa tay và pose nhanh.")
                    .build(),
            DanceType.builder()
                    .type("K-Pop")
                    .description("Phong cách nhảy đồng bộ, hiện đại, thường theo các bài hit Hàn Quốc.")
                    .build(),
            DanceType.builder()
                    .type("Salsa")
                    .description("Nhảy đôi Latin sôi động, có tiết tấu nhanh và động tác xoay uyển chuyển.")
                    .build(),
            DanceType.builder()
                    .type("Dancehall")
                    .description("Phong cách Jamaica, pha trộn giữa hip hop và reggae với nhịp điệu mạnh mẽ.")
                    .build());

    private static final List<String> WARDS = List.of(
            "Phường Thủ Dầu Một",
            "Phường Phú Lợi",
            "Phường Bình Dương",
            "Phường Phú An",
            "Phường Chánh Hiệp",
            "Phường Bến Cát",
            "Phường Chánh Phú Hòa",
            "Phường Long Nguyên",
            "Phường Tây Nam",
            "Phường Thới Hòa",
            "Phường Hòa Lợi",
            "Phường Tân Uyên",
            "Phường Tân Khánh",
            "Phường Vĩnh Tân",
            "Phường Bình Cơ",
            "Phường Tân Hiệp",
            "Phường Dĩ An",
            "Phường Tân Đông Hiệp",
            "Phường Đông Hòa",
            "Phường Lái Thiêu",
            "Phường Thuận Giao",
            "Phường An Phú",
            "Phường Thuận An",
            "Phường Bình Hòa",
            "Phường Vũng Tàu",
            "Phường Tam Thắng",
            "Phường Rạch Dừa",
            "Phường Phước Thắng",
            "Phường Bà Rịa",
            "Phường Long Hương",
            "Phường Tam Long",
            "Phường Phú Mỹ",
            "Phường Tân Hải",
            "Phường Tân Phước",
            "Phường Tân Thành",
            "Phường Tân Định",
            "Phường Sài Gòn",
            "Phường Bến Thành",
            "Phường Cầu Ông Lãnh",
            "Phường An Phú Đông",
            "Phường Thới An",
            "Phường Tân Thới Hiệp",
            "Phường Trung Mỹ Tây",
            "Phường Đông Hưng Thuận",
            "Phường Linh Xuân",
            "Phường Tam Bình",
            "Phường Hiệp Bình",
            "Phường Thủ Đức",
            "Phường Long Bình",
            "Phường Tăng Nhơn Phú",
            "Phường Phước Long",
            "Phường Long Phước",
            "Phường Long Trường",
            "Phường An Nhơn",
            "Phường An Hội Đông",
            "Phường An Hội Tây",
            "Phường Gò Vấp",
            "Phường Hạnh Thông",
            "Phường Thông Tây Hội",
            "Phường Bình Lợi Trung",
            "Phường Bình Quới",
            "Phường Bình Thạnh",
            "Phường Gia Định",
            "Phường Thạnh Mỹ Tây",
            "Phường Tân Sơn Nhất",
            "Phường Tân Sơn Hòa",
            "Phường Bảy Hiền",
            "Phường Tân Hòa",
            "Phường Tân Bình",
            "Phường Tân Sơn",
            "Phường Tây Thạnh",
            "Phường Tân Sơn Nhì",
            "Phường Phú Thọ Hòa",
            "Phường Phú Thạnh",
            "Phường Tân Phú",
            "Phường Đức Nhuận",
            "Phường Cầu Kiệu",
            "Phường Phú Nhuận",
            "Phường An Khánh",
            "Phường Bình Trưng",
            "Phường Cát Lái",
            "Phường Xuân Hòa",
            "Phường Nhiêu Lộc",
            "Phường Bàn Cờ",
            "Phường Hòa Hưng",
            "Phường Diên Hồng",
            "Phường Vườn Lài",
            "Phường Hòa Bình",
            "Phường Phú Thọ",
            "Phường Bình Thới",
            "Phường Minh Phụng",
            "Phường Xóm Chiếu",
            "Phường Khánh Hội",
            "Phường Vĩnh Hội",
            "Phường Chợ Quán",
            "Phường An Đông",
            "Phường Chợ Lớn",
            "Phường Phú Lâm",
            "Phường Bình Phú",
            "Phường Bình Tây",
            "Phường Bình Tiên",
            "Phường Chánh Hưng",
            "Phường Bình Đông",
            "Phường Phú Định",
            "Phường Bình Hưng Hòa",
            "Phường Bình Tân",
            "Phường Bình Trị Đông",
            "Phường Tân Tạo",
            "Phường An Lạc",
            "Phường Tân Thuận",
            "Phường Phú Thuận",
            "Phường Tân Mỹ");
}
