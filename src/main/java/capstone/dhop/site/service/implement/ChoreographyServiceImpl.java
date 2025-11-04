package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.choreographer.ChoreographerDetailResponse;
import capstone.dhop.site.dto.response.training.TrainingSessionResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.TrainingSession;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.TrainingSessionRepository;
import capstone.dhop.site.service.interfaces.ChoreographyService;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Choreography Service")
class ChoreographyServiceImpl implements ChoreographyService {
    private final TrainingSessionRepository trainingSessionRepository;
    private final ChoreographyRepository choreographyRepository;

    @Override
    @Transactional
    public List<TrainingSessionResponse> getChoreographyBookingSchedule(Long id, LocalDate startTime, LocalDate endTime) {
        if (startTime.isAfter(endTime)) {
            throw new ApplicationException(ErrorConstant.START_BEFORE_END);
        }

        List<TrainingSession> choreographyBookingSchedule =
                trainingSessionRepository.getChoreographyBookingSchedule(id, startTime, endTime);

        return choreographyBookingSchedule.stream()
                .map(list -> TrainingSessionResponse.builder()
                        .id(list.getId())
                        .durationMinutes(list.getDurationMinutes())
                        .scheduledTime(list.getScheduledTime())
                        .endTime(list.getScheduledTime().plusMinutes(list.getDurationMinutes()))
                        .sessionNo(list.getSessionNo())
                        .statusName(list.getStatus().getDescription())
                        .build())
                .toList();
    }

    @Override
    public ChoreographerDetailResponse getChoreography(Long choreographerId) {
        Choreography choreography = choreographyRepository
                .findById(choreographerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));
        return ChoreographerDetailResponse.mappingToDto(choreography);
    }
}
