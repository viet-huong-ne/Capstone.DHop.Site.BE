package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.choreographer.EventTypeResponse;
import capstone.dhop.site.model.EventType;
import capstone.dhop.site.repository.EventTypeRepository;
import capstone.dhop.site.service.interfaces.EventTypeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Event Type Service")
class EventTypeServiceImpl implements EventTypeService {
    private final EventTypeRepository eventTypeRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EventTypeResponse> getAllEventTypes() {
        List<EventType> eventTypes = eventTypeRepository.findAllOrderByName();
        return eventTypes.stream()
                .map(this::convertToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventTypeResponse> getActiveEventTypes() {
        List<EventType> eventTypes = eventTypeRepository.findAllActive();
        return eventTypes.stream()
                .map(this::convertToResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    private EventTypeResponse convertToResponse(EventType eventType) {
        return EventTypeResponse.builder()
                .id(eventType.getId())
                .name(eventType.getName())
                .description(eventType.getDescription())
                .isActive(eventType.getIsActive())
                .build();
    }
}

