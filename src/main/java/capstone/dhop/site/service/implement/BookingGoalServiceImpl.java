package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.request.booking.BookingGoalRequest;
import capstone.dhop.site.dto.response.booking.BookingGoalResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.BookingGoal;
import capstone.dhop.site.model.enums.JobProviderType;
import capstone.dhop.site.repository.BookingGoalRepository;
import capstone.dhop.site.service.interfaces.BookingGoalService;
import capstone.dhop.site.util.DateTimeUtils;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation của BookingGoalService.
 * Quản lý lookup table BookingGoal (chỉ STAFF/ADMIN CRUD).
 */
@Service
@RequiredArgsConstructor
@Slf4j(topic = "Booking Goal Service")
class BookingGoalServiceImpl implements BookingGoalService {

    private final BookingGoalRepository bookingGoalRepository;

    @Override
    @Transactional(readOnly = true)
    public List<BookingGoalResponse> getActiveGoals(JobProviderType providerType) {
        List<BookingGoal> goals;
        if (providerType != null) {
            goals = bookingGoalRepository.findActiveByProviderType(providerType);
        } else {
            goals = bookingGoalRepository.findAllActive();
        }

        return goals.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingGoalResponse> getAllGoals(JobProviderType providerType) {
        List<BookingGoal> goals;
        if (providerType != null) {
            goals = bookingGoalRepository.findByProviderType(providerType);
        } else {
            goals = bookingGoalRepository.findAll();
        }

        return goals.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BookingGoalResponse getGoalById(Long id) {
        BookingGoal goal = bookingGoalRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));
        return convertToResponse(goal);
    }

    @Override
    @Transactional
    public BookingGoalResponse createGoal(BookingGoalRequest request) {
        // Validate name unique
        if (bookingGoalRepository.existsByName(request.getName())) {
            throw new ApplicationException(ErrorConstant.DANCE_TYPE_EXISTS);
        }

        // Validate provider type
        JobProviderType providerType = JobProviderType.fromCode(request.getProviderType());
        if (providerType == null) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS);
        }

        BookingGoal goal = BookingGoal.builder()
                .name(request.getName())
                .description(request.getDescription())
                .providerType(providerType)
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();

        BookingGoal saved = bookingGoalRepository.save(goal);
        log.info("Created booking goal {} by staff/admin", saved.getId());

        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public BookingGoalResponse updateGoal(Long id, BookingGoalRequest request) {
        BookingGoal goal = bookingGoalRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

        // Validate name unique (nếu thay đổi name)
        if (!goal.getName().equals(request.getName())
                && bookingGoalRepository.existsByNameExcludingId(request.getName(), id)) {
            throw new ApplicationException(ErrorConstant.DANCE_TYPE_EXISTS);
        }

        // Validate provider type
        JobProviderType providerType = JobProviderType.fromCode(request.getProviderType());
        if (providerType == null) {
            throw new ApplicationException(ErrorConstant.INVALID_STATUS);
        }

        goal.setName(request.getName());
        goal.setDescription(request.getDescription());
        goal.setProviderType(providerType);
        if (request.getIsActive() != null) {
            goal.setIsActive(request.getIsActive());
        }

        BookingGoal saved = bookingGoalRepository.save(goal);
        log.info("Updated booking goal {}", id);

        return convertToResponse(saved);
    }

    @Override
    @Transactional
    public void deleteGoal(Long id) {
        BookingGoal goal = bookingGoalRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

        // Soft delete bằng cách set isActive = false
        goal.setIsActive(false);
        bookingGoalRepository.save(goal);
        log.info("Deleted (deactivated) booking goal {}", id);
    }

    @Override
    @Transactional
    public BookingGoalResponse toggleActive(Long id) {
        BookingGoal goal = bookingGoalRepository
                .findById(id)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.EXTRA_SERVICE_NOT_FOUND));

        goal.setIsActive(!goal.getIsActive());
        BookingGoal saved = bookingGoalRepository.save(goal);
        log.info("Toggled active status for booking goal {} to {}", id, saved.getIsActive());

        return convertToResponse(saved);
    }

    private BookingGoalResponse convertToResponse(BookingGoal goal) {
        return BookingGoalResponse.builder()
                .id(goal.getId())
                .name(goal.getName())
                .description(goal.getDescription())
                .providerType(
                        goal.getProviderType() != null ? goal.getProviderType().name() : null)
                .isActive(goal.getIsActive())
                .createdAt(DateTimeUtils.format(goal.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(goal.getUpdatedAt()))
                .build();
    }
}
