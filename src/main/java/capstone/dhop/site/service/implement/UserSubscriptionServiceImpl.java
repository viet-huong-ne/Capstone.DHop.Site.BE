package capstone.dhop.site.service.implement;

import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.service.interfaces.UserSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "User Subscription Service")
@Transactional(rollbackFor = ApplicationException.class)
class UserSubscriptionServiceImpl implements UserSubscriptionService {

    @Override
    public Object userSubscribe(Object request) {
        return null;
    }
}
