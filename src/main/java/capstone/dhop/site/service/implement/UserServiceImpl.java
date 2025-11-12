package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.PermissionFactory;
import capstone.dhop.site.dto.request.chat.SearchUserRequest;
import capstone.dhop.site.dto.request.user.UserFilterRequest;
import capstone.dhop.site.dto.request.user.UserUpdateRequest;
import capstone.dhop.site.dto.response.user.UserDetailResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.event.UserProfileUpdateEvent;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.ChoreographerMapper;
import capstone.dhop.site.mapper.DancerMapper;
import capstone.dhop.site.mapper.UserMapper;
import capstone.dhop.site.model.User;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Service")
class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public Page<UserDetailResponse> getAllUser() {
        List<User> users = userRepository.findAllUsers();
        return new PageImpl<>(users.stream().map(UserMapper::from).toList());
    }

    @Override
    public List<UserDetailResponse> searchUser(SearchUserRequest request) {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findUsersByName("%" + request.getKeyword() + "%").stream()
                .filter(user -> !user.getUserUUID().equals(userUUID))
                .map(UserMapper::from)
                .toList();
    }

    @Override
    public UserResponse getCurrentUserInfo() {
        String userUUID = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository
                .findUserWithAllDetails(userUUID)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        if (user.hasRole(RoleEnum.CHOREOGRAPHY)) {
            UserResponse userResponse = UserMapper.buildUserResponseWithChoreographerProfile(user, user.getChoreography() == null);
            userResponse.setChoreography(ChoreographerMapper.buildChoreographerDetailResponse(user.getChoreography()));
            return userResponse;
        } else if (user.hasRole(RoleEnum.DANCER)) {
            UserResponse userResponse = UserMapper.buildUserResponseWithDancerProfile(user, user.getDancer() == null);
            userResponse.setDancer(DancerMapper.buildDancerResponse(user.getDancer()));
            return userResponse;
        }
        return UserMapper.buildUserResponse(user);
    }

    @Override
    public Page<UserResponse> getAllChoreographerOrDancer(
            RoleEnum roleEnum, UserFilterRequest filter, Pageable pageable) {
        Page<User> userPage = userRepository.findByRoleWithRelations(roleEnum, pageable);

        List<UserResponse> responses = userPage.stream()
                .map(user -> {
                    UserResponse userResponse = UserMapper.buildUserResponse(user);
                    if (roleEnum == RoleEnum.DANCER) {
                        userResponse.setDancer(DancerMapper.buildDancerResponse(user.getDancer()));
                    } else {
                        userResponse.setChoreography(ChoreographerMapper.buildChoreographerDetailResponse(user.getChoreography()));
                    }
                    return userResponse;
                })
                .sorted((a, b) -> {
                    boolean aHasBoost = a.getSubscriptions().contains(PermissionFactory.BASE_BOOST);
                    boolean bHasBoost = b.getSubscriptions().contains(PermissionFactory.BASE_BOOST);
                    if (aHasBoost && !bHasBoost) return -1;
                    else if (!aHasBoost && bHasBoost) return 1;
                    else return 0;
                })
                .toList();

        return new PageImpl<>(responses, pageable, userPage.getTotalElements());
    }

    @Override
    public void userUpdateProfile(UserUpdateRequest request) {
        User user = userRepository
                .findByUserUUID(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
        user.update(request);
        userRepository.save(user);
        log.info("User {} updated profile successfully", user.getUserUUID());
        applicationEventPublisher.publishEvent(
                new UserProfileUpdateEvent(this, user.getUserUUID(), user.getAvatar(), user.getName()));
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
    }
}
