package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.performance.PerformanceRequest;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.PerformanceRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.PerformanceService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Performance Service")
public class PerformanceServiceImpl implements PerformanceService {

    private final AuthService authService;
    private final PerformanceRepository performanceRepository;
    private final StatusHelperService statusHelperService;
    private final DancerRepository dancerRepository;
    private final ChoreographyRepository choreographyRepository;

    /**
     * Method for Dancer or Choreographer submit performance to Staff approve
     *
     */
    @Override
    public ResponseData submitPerformance(PerformanceRequest request) {
        User currentUser = authService.getCurrentUser();
        Status status = statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE);

        Performance performance = Performance.builder()
                .user(currentUser)
                .purpose(request.getPurpose())
                .description(request.getDescription())
                .mediaType(request.getMediaType())
                .mediaUrl(request.getMediaUrl())
                .status(status)
                .build();

        performanceRepository.save(performance);

        return ResponseData.builder()
                .code(200)
                .message("Successfully submitted performance request")
                .build();
    }

    @Override
    public List<PerformanceResponse> getAllPerformanceOfChoreography(long choreographyId) {
        Choreography choreography = choreographyRepository
                .findById(choreographyId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        List<Performance> performances = performanceRepository.findByUser(choreography.getUser());

        return performances.stream().map(PerformanceResponse::from).toList();
    }

    @Override
    public ResponseData updatePerformance(long id, PerformanceRequest request) {
        performanceRepository.findById(id).ifPresent(performance -> {
            performance.setDescription(request.getDescription());
            performance.setMediaType(request.getMediaType());
            performance.setMediaUrl(request.getMediaUrl());
            performance.setPurpose(request.getPurpose());
            performanceRepository.save(performance);
        });

        return ResponseData.builder()
                .code(200)
                .message("Successfully updated performance request")
                .build();
    }

    @Override
    public ResponseData flagPerformance(long id) {
        performanceRepository.findById(id).ifPresent(performance -> {
            performance.setStatus(statusHelperService.get(StatusEnum.PERFORMANCE_FLAGGED));
            performanceRepository.save(performance);
        });

        return ResponseData.builder()
                .code(200)
                .message("Successfully flagged performance request")
                .build();
    }

    @Override
    public ResponseData deletePerformance(long id) {
        performanceRepository.findById(id).ifPresent(performance -> {
            performance.setStatus(statusHelperService.get(StatusEnum.PERFORMANCE_INACTIVE));
            performanceRepository.save(performance);
        });

        return ResponseData.builder()
                .code(200)
                .message("Successfully deleted performance request")
                .build();
    }

    @Override
    public List<PerformanceResponse> getAllPerformanceOfDancer(long dancerId) {
        Dancer dancer = dancerRepository
                .findById(dancerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        List<Performance> performances = performanceRepository.findByUser(dancer.getUser());

        return performances.stream().map(PerformanceResponse::from).toList();
    }
}
