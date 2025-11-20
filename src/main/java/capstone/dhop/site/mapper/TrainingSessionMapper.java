package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.model.TrainingSession;
import org.springframework.stereotype.Component;

@Component
public class TrainingSessionMapper {

    public static TrainingSessionResponse buildTrainingSession(TrainingSession session) {
        return TrainingSessionResponse.builder()
                .id(session.getId())
                .durationMinutes(session.getDurationMinutes())
                .scheduledTime(session.getScheduledTime())
                .endTime(session.getScheduledTime().plusMinutes(session.getDurationMinutes()))
                .sessionNo(session.getSessionNo())
                .statusCode(session.getStatus().getStatusName())
                .statusName(session.getStatus().getDescription())
                .build();
    }
}
