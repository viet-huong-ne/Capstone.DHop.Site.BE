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

    private static final String PERFORMANCE_ACTIVE = "PERFORMANCE_ACTIVE";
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
        Status status = statusHelperService.get(StatusEnum.PERFORMANCE_PENDING);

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
        return CommonMapper.successResponse("Thành công", null);
    }

    @Override
    public List<PerformanceResponse> getAllPerformanceOfChoreography(long choreographyId) {
        List<Performance> performances =
                performanceRepository.findByChoreographerId(choreographyId, PERFORMANCE_ACTIVE);
        return performances.stream().map(PerformanceMapper::from).toList();
    }

    @Override
    @Transactional
    public ResponseData updatePerformance(long id, PerformanceRequest request) {
        User user = authService.getCurrentUser();

        if (!userOwnsPerformance(user, id)) {
            throw new ApplicationException(ErrorConstant.PERFORMANCE_UNAUTHORIZED);
        }

        Performance performance = performanceRepository
                .findByPerformanceId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PERFORMANCE_NOT_FOUND));

        performance.setDescription(request.getDescription());

        performance.getImages().clear();
        performance.getVideos().clear();

        performance.getImages().addAll(request.getImages() != null ? new HashSet<>(request.getImages()) : Set.of());
        performance.getVideos().addAll(request.getVideos() != null ? new HashSet<>(request.getVideos()) : Set.of());

        // Set status to PENDING for staff review after update
        Status pendingStatus = statusHelperService.get(StatusEnum.PERFORMANCE_PENDING);
        performance.setStatus(pendingStatus);

        performanceRepository.save(performance);

        return CommonMapper.successResponse("Cập nhật thành công, performance đang chờ staff duyệt lại", null);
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
    @Transactional
    public ResponseData deletePerformance(long id) {
        User user = authService.getCurrentUser();

        if (!userOwnsPerformance(user, id)) {
            throw new ApplicationException(ErrorConstant.PERFORMANCE_UNAUTHORIZED);
        }

        Performance performance = performanceRepository
                .findByPerformanceId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PERFORMANCE_NOT_FOUND));

        // performance.setStatus(statusHelperService.get(StatusEnum.PERFORMANCE_INACTIVE));
        performanceRepository.delete(performance);

        return CommonMapper.successResponse("Xóa thành công", null);
    }

    @Override
    public List<PerformanceResponse> getAllPerformanceOfDancer(long dancerId) {
        List<Performance> performances = performanceRepository.findByDancerId(dancerId, PERFORMANCE_ACTIVE);
        return performances.stream().map(PerformanceMapper::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerformanceResponse> getMyPerformances() {
        User user = authService.getCurrentUser();
        List<Performance> performances = List.of();

        if (user.hasRole(RoleEnum.DANCER)) {
            Dancer dancer = dancerRepository
                    .findByUserId(user.getId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));
            if (dancer != null && dancer.getPerformances() != null) {
                performances = dancer.getPerformances().stream().toList();
            }
        } else if (user.hasRole(RoleEnum.CHOREOGRAPHY)) {
            Choreography choreography = choreographyRepository
                    .findByUserId(user.getId())
                    .orElseThrow(() -> new ApplicationException(ErrorConstant.USER_NOT_FOUND));
            if (choreography != null && choreography.getPerformances() != null) {
                performances = choreography.getPerformances().stream().toList();
            }
        }

        return performances.stream().map(PerformanceMapper::from).toList();
    }

    @Override
    @Transactional
    public ResponseData resubmitPerformance(long id) {
        User user = authService.getCurrentUser();

        if (!userOwnsPerformance(user, id)) {
            throw new ApplicationException(ErrorConstant.PERFORMANCE_UNAUTHORIZED);
        }

        Performance performance = performanceRepository
                .findByPerformanceId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PERFORMANCE_NOT_FOUND));

        // Check if performance is flagged
        Status currentStatus = performance.getStatus();
        if (currentStatus == null || !currentStatus.getStatusName().equals("PERFORMANCE_FLAGGED")) {
            throw new ApplicationException(ErrorConstant.PERFORMANCE_NOT_FLAGGED);
        }

        // Set performance back to PENDING status for staff review
        Status pendingStatus = statusHelperService.get(StatusEnum.PERFORMANCE_PENDING);
        performance.setStatus(pendingStatus);
        performanceRepository.save(performance);

        return CommonMapper.successResponse("Performance đã được gửi lại để xét duyệt", null);
    }

    @Override
    @Transactional
    public ResponseData reviewPerformance(long id, String action) {
        Performance performance = performanceRepository
                .findByPerformanceId(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.PERFORMANCE_NOT_FOUND));

        Status newStatus;
        String message;
        if (performance.getStatus().getStatusName().equals(StatusEnum.PERFORMANCE_PENDING.getName())) {
            if ("approve".equalsIgnoreCase(action)) {
                newStatus = statusHelperService.get(StatusEnum.PERFORMANCE_ACTIVE);
                message = "Performance đã được phê duyệt";
            } else if ("deny".equalsIgnoreCase(action)) {
                newStatus = statusHelperService.get(StatusEnum.PERFORMANCE_FLAGGED);
                message = "Performance đã bị từ chối";
            } else {
                throw new ApplicationException(ErrorConstant.INVALID_ACTION);
            }
            performance.setStatus(newStatus);
            performanceRepository.save(performance);
        } else {
            throw new ApplicationException(ErrorConstant.PERFORMANCE_NOT_FLAGGED);
        }
        return CommonMapper.successResponse(message, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerformanceResponse> getAllPendingPerformances() {
        List<Performance> performances =
                performanceRepository.findAllByStatusName(StatusEnum.PERFORMANCE_PENDING.getName());
        return performances.stream().map(PerformanceMapper::from).toList();
    }

    private boolean userOwnsPerformance(User user, long performanceId) {
        if (user.hasRole(RoleEnum.DANCER)) {
            long dancerId = user.getDancer().getId();
            return performanceRepository.belongsToDancer(performanceId, dancerId);
        }

        if (user.hasRole(RoleEnum.CHOREOGRAPHY)) {
            long choreographerId = user.getChoreography().getId();
            return performanceRepository.belongsToChoreographer(performanceId, choreographerId);
        }

        return false;
    }
}
