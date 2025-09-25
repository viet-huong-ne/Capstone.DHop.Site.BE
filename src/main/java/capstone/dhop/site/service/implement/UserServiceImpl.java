package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.SearchUserRequest;
import capstone.dhop.site.dto.response.UserResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.User;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.UserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Service")
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public List<UserResponse> getAllUser() {
        return userRepository.findAll().stream()
                .map(user -> UserResponse.builder()
                        .userUUID(user.getUserUUID())
                        .id(user.getId())
                        .email(user.getEmail())
                        .avatar(user.getAvatar())
                        .age(user.getAge())
                        .active(user.isActive())
                        .build())
                .toList();
    }

    @Override
    public List<UserResponse> searchUser(SearchUserRequest request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findAllByNameLike(request.getKeyword()).stream()
                .filter(user -> !user.getUserUUID().equals(userUUID))
                .map(user -> UserResponse.builder()
                        .userUUID(user.getUserUUID())
                        .id(user.getId())
                        .email(user.getEmail())
                        .avatar(user.getAvatar())
                        .age(user.getAge())
                        .active(user.isActive())
                        .build())
                .toList();
    }

    @Override
    @Cacheable(value = "users", key = "#userUUID")
    public User getCurrentUser(String userUUID) {
        return userRepository
                .findByUserUUID(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
    }
}
