package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.user.CurrentUserInfoResponse;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public static UserDetailResponse from(User user) {
        return UserDetailResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .userUUID(user.getUserUUID())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .role(Stream.of(RoleEnum.CHOREOGRAPHY, RoleEnum.DANCER, RoleEnum.ADMIN, RoleEnum.USER, RoleEnum.STAFF)
                        .filter(user::hasRole)
                        .findFirst()
                        .orElse(null))
                .status(user.getStatus().getStatusName())
                .banned(StatusEnum.USER_BANNED.getName().equals(user.getStatus().getStatusName()))
                .build();
    }

    public static UserResponse buildUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .userUUID(user.getUserUUID())
                .phone(user.getPhone())
                .active(user.isActive())
                .walletBalance(user.getWallet() != null ? user.getWallet().getBalance() : BigDecimal.ZERO)
                .role(Stream.of(RoleEnum.CHOREOGRAPHY, RoleEnum.DANCER, RoleEnum.ADMIN, RoleEnum.USER, RoleEnum.STAFF)
                        .filter(user::hasRole)
                        .findFirst()
                        .orElse(null))
                .profileEmpty(null)
                .build();
    }

    public static UserResponse buildUserResponseWithDancerProfile(User user, boolean profileEmpty) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .userUUID(user.getUserUUID())
                .phone(user.getPhone())
                .walletBalance(user.getWallet() != null ? user.getWallet().getBalance() : BigDecimal.ZERO)
                .active(user.isActive())
                .role(Stream.of(RoleEnum.CHOREOGRAPHY, RoleEnum.DANCER, RoleEnum.ADMIN, RoleEnum.USER, RoleEnum.STAFF)
                        .filter(user::hasRole)
                        .findFirst()
                        .orElse(null))
                .profileEmpty(profileEmpty)
                .choreography(null)
                .build();
    }

    public static UserResponse buildUserResponseWithChoreographerProfile(User user, boolean profileEmpty) {
        return UserResponse.builder()
                .id(user.getId())
                .userUUID(user.getUserUUID())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .phone(user.getPhone())
                .active(user.isActive())
                .walletBalance(user.getWallet() != null ? user.getWallet().getBalance() : BigDecimal.ZERO)
                .role(Stream.of(RoleEnum.CHOREOGRAPHY, RoleEnum.DANCER, RoleEnum.ADMIN, RoleEnum.USER, RoleEnum.STAFF)
                        .filter(user::hasRole)
                        .findFirst()
                        .orElse(null))
                .profileEmpty(profileEmpty)
                .dancer(null)
                .build();
    }

    public static CurrentUserInfoResponse buildCurrentUserInfoResponseWithChoreographerProfile(
            User user, boolean profileEmpty) {
        return CurrentUserInfoResponse.builder()
                .id(user.getId())
                .userUUID(user.getUserUUID())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .phone(user.getPhone())
                .active(user.isActive())
                .walletBalance(user.getWallet() != null ? user.getWallet().getBalance() : BigDecimal.ZERO)
                .role(Stream.of(RoleEnum.CHOREOGRAPHY, RoleEnum.DANCER, RoleEnum.ADMIN, RoleEnum.USER, RoleEnum.STAFF)
                        .filter(user::hasRole)
                        .findFirst()
                        .orElse(null))
                .profileEmpty(profileEmpty)
                .dancer(null)
                .age(user.getAge())
                .gender(user.getGender())
                .build();
    }

    public static CurrentUserInfoResponse buildCurrentUserInfoResponseWithDancerProfile(
            User user, boolean profileEmpty) {
        return CurrentUserInfoResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .userUUID(user.getUserUUID())
                .phone(user.getPhone())
                .walletBalance(user.getWallet() != null ? user.getWallet().getBalance() : BigDecimal.ZERO)
                .active(user.isActive())
                .role(Stream.of(RoleEnum.CHOREOGRAPHY, RoleEnum.DANCER, RoleEnum.ADMIN, RoleEnum.USER, RoleEnum.STAFF)
                        .filter(user::hasRole)
                        .findFirst()
                        .orElse(null))
                .profileEmpty(profileEmpty)
                .choreography(null)
                .gender(user.getGender())
                .age(user.getAge())
                .build();
    }

    public static CurrentUserInfoResponse buildCurrentUserInfoResponse(User user) {
        return CurrentUserInfoResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .userUUID(user.getUserUUID())
                .phone(user.getPhone())
                .active(user.isActive())
                .walletBalance(user.getWallet() != null ? user.getWallet().getBalance() : BigDecimal.ZERO)
                .role(Stream.of(RoleEnum.CHOREOGRAPHY, RoleEnum.DANCER, RoleEnum.ADMIN, RoleEnum.USER, RoleEnum.STAFF)
                        .filter(user::hasRole)
                        .findFirst()
                        .orElse(null))
                .profileEmpty(null)
                .gender(user.getGender())
                .age(user.getAge())
                .build();
    }
}
