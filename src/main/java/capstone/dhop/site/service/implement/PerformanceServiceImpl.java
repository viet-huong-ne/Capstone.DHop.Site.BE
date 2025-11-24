package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.performance.PerformanceRequest;
import capstone.dhop.site.dto.response.performance.PerformanceResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.mapper.CommonMapper;
import capstone.dhop.site.mapper.PerformanceMapper;
import capstone.dhop.site.model.*;
import capstone.dhop.site.model.enums.RoleEnum;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.repository.PerformanceRepository;
import capstone.dhop.site.service.interfaces.AuthService;
import capstone.dhop.site.service.interfaces.PerformanceService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j(topic = "Performance Service")
class PerformanceServiceImpl implements PerformanceService {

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
        User user = authService.getCurrentUser();
        Dancer dancer = null;
        Choreography choreography = null;
        if (user.hasRole(RoleEnum.CHOREOGRAPHY)) {
            choreography = user.getChoreography();
        } else if (user.hasRole(RoleEnum.DANCER)) {
            dancer = user.getDancer();
        }
        Status status = statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE);

        Set<String> safeImages =
                request.getImages() != null ? new HashSet<>(request.getImages()) : Collections.emptySet();
        Set<String> safeVideos =
                request.getVideos() != null ? new HashSet<>(request.getVideos()) : Collections.emptySet();

        Performance performance = Performance.builder()
                .images(safeImages)
                .videos(safeVideos)
                .description(request.getDescription())
                .dancer(dancer)
                .choreographer(choreography)
                .status(status)
                .build();

        performanceRepository.save(performance);
        return CommonMapper.successResponse("Successfully submitted performance request", null);
    }

    @Override
    public List<PerformanceResponse> getAllPerformanceOfChoreography(long choreographyId) {
        Choreography choreography = choreographyRepository
                .findByChoreographerId(choreographyId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));
        return choreography.getPerformances().stream()
                .map(PerformanceMapper::from)
                .toList();
    }

    @Override
    public ResponseData updatePerformance(long id, PerformanceRequest request) {
        Performance performance = performanceRepository
                .findByPerformanceId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PERFORMANCE_NOT_FOUND));

        performance.setDescription(request.getDescription());

        performance.getImages().clear();
        performance.getVideos().clear();

        Set<String> safeImages =
                request.getImages() != null ? new HashSet<>(request.getImages()) : Collections.emptySet();
        Set<String> safeVideos =
                request.getVideos() != null ? new HashSet<>(request.getVideos()) : Collections.emptySet();

        performance.getImages().addAll(safeImages);
        performance.getVideos().addAll(safeVideos);

        performanceRepository.save(performance);
        return CommonMapper.successResponse("Successfully updated performance", null);
    }

    @Override
    public ResponseData flagPerformance(long id) {
        Performance performance = performanceRepository
                .findByPerformanceId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PERFORMANCE_NOT_FOUND));

        performance.setStatus(statusHelperService.get(StatusEnum.PERFORMANCE_FLAGGED));
        performanceRepository.save(performance);

        return CommonMapper.successResponse("Successfully flagged performance", null);
    }

    @Override
    public ResponseData deletePerformance(long id) {
        Performance performance = performanceRepository
                .findByPerformanceId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PERFORMANCE_NOT_FOUND));

        performance.setStatus(statusHelperService.get(StatusEnum.PERFORMANCE_INACTIVE));
        performanceRepository.save(performance);

        return CommonMapper.successResponse("Successfully deleted performance", null);
    }

    @Override
    public List<PerformanceResponse> getAllPerformanceOfDancer(long dancerId) {
        Dancer dancer = dancerRepository
                .findDancerDetailById(dancerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));
        Set<Performance> performances = dancer.getPerformances();
        return performances.stream().map(PerformanceMapper::from).toList();
    }
}
