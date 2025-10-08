package capstone.dhop.site.service.implement;

import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.service.interfaces.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Notification Service")
public class NotificationServiceImpl implements NotificationService {

    /*
    TODO: push notification for update status
    TODO: push notification for current user
    **/
    private final UserRepository userRepository;
}
