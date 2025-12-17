package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.response.choreographer.EventTypeResponse;
import java.util.List;

public interface EventTypeService {
    List<EventTypeResponse> getAllEventTypes();

    List<EventTypeResponse> getActiveEventTypes();
}

