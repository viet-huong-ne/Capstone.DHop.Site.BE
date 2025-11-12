package capstone.dhop.site.dto.response.user;

import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.dto.response.role.RoleResponse;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.User;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * DTO for {@link capstone.dhop.site.model.User}
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse implements Serializable {
    private Long id;
    private String userUUID;
    private Integer age;
    private String avatar;
    private String email;
    private String name;
    private String phone;
    private boolean active;
    private List<RoleResponse> role;
    private Boolean profileEmpty;
    private BigDecimal walletBalance;
    private ChoreographerDetailResponse choreography;
    private DancerDetailResponse dancer;
    private Set<String> subscriptions;

    public static UserResponse ofUser(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .userUUID(user.getUserUUID())
                .phone(user.getPhone())
                .active(user.isActive())
                .age(user.getAge())
                .role(user.getRoles().stream()
                        .map(response ->
                                RoleResponse.builder().name(response.getName()).build())
                        .toList())
                .profileEmpty(null)
                .build();
    }

    public static UserResponse mappingUserAndDancer(User user, Dancer dancer, boolean profileEmpty) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .userUUID(user.getUserUUID())
                .phone(user.getPhone())
                .active(user.isActive())
                .age(user.getAge())
                .role(user.getRoles().stream()
                        .map(response ->
                                RoleResponse.builder().name(response.getName()).build())
                        .toList())
                .profileEmpty(profileEmpty)
                .choreography(null)
                .subscriptions(user.getCurrentUserSubscriptionsPermissions())
                .dancer(dancer != null ? DancerDetailResponse.mappingToDto(dancer) : null)
                .build();
    }

    public static UserResponse mappingUserAndDancer(User user, Dancer dancer) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .userUUID(user.getUserUUID())
                .avatar(user.getAvatar())
                .name(user.getName())
                .phone(user.getPhone())
                .active(user.isActive())
                .age(user.getAge())
                .role(user.getRoles().stream()
                        .map(response ->
                                RoleResponse.builder().name(response.getName()).build())
                        .toList())
                .profileEmpty(null)
                .choreography(null)
                .subscriptions(user.getCurrentUserSubscriptionsPermissions())
                .dancer(dancer != null ? DancerDetailResponse.mappingToDto(dancer) : null)
                .build();
    }

    public static UserResponse mappingUserAndChoreographer(User user, Choreography choreography, boolean profileEmpty) {
        return UserResponse.builder()
                .id(user.getId())
                .userUUID(user.getUserUUID())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .phone(user.getPhone())
                .active(user.isActive())
                .age(user.getAge())
                .role(user.getRoles().stream()
                        .map(response ->
                                RoleResponse.builder().name(response.getName()).build())
                        .toList())
                .profileEmpty(profileEmpty)
                .dancer(null)
                .subscriptions(user.getCurrentUserSubscriptionsPermissions())
                .choreography(choreography != null ? ChoreographerDetailResponse.mappingToDto(choreography) : null)
                .build();
    }

    public static UserResponse mappingUserAndChoreographer(User user, Choreography choreography) {
        return UserResponse.builder()
                .id(user.getId())
                .userUUID(user.getUserUUID())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .name(user.getName())
                .phone(user.getPhone())
                .active(user.isActive())
                .age(user.getAge())
                .role(user.getRoles().stream()
                        .map(response ->
                                RoleResponse.builder().name(response.getName()).build())
                        .toList())
                .profileEmpty(null)
                .subscriptions(user.getCurrentUserSubscriptionsPermissions())
                .dancer(null)
                .choreography(choreography != null ? ChoreographerDetailResponse.mappingToDto(choreography) : null)
                .build();
    }
}
