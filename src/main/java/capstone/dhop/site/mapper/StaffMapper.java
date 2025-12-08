package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.staff.StaffDetailResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import org.springframework.stereotype.Component;

import java.util.stream.Stream;

@Component
public class StaffMapper {
    public static StaffDetailResponse from(User user) {
        return StaffDetailResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .userUUID(user.getUserUUID())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .role(Stream.of(RoleEnum.CHOREOGRAPHY, RoleEnum.DANCER, RoleEnum.ADMIN, RoleEnum.USER, RoleEnum.STAFF)
                        .filter(user::hasRole)
                        .findFirst()
                        .orElse(null))
                .statusDes(user.getStatus().getDescription())
                .build();
    }
}
