package capstone.dhop.site.event;

import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventPublisher {

    private final ApplicationEventPublisher publisher;

    public void publishLoginEvent(UserLoginEvent event) {
        publisher.publishEvent(event);
    }
}
