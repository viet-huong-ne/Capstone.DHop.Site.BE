package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.response.crew.CrewAvailabilityResponse;
import capstone.dhop.site.dto.response.crew.CrewAvailabilityResponse.CrewMemberAvailability;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.CrewDanceGroup;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.BookingCrewAssignmentRepository;
import capstone.dhop.site.repository.CrewDanceGroupRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.CrewAvailabilityService;
import capstone.dhop.site.util.DateTimeUtils;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Crew Availability Service")
class CrewAvailabilityServiceImpl implements CrewAvailabilityService {

    private static final int MAX_ACTIVE_BOOKINGS_PER_CREW = 3;

    private final BookingCrewAssignmentRepository assignmentRepository;
    private final CrewDanceGroupRepository crewDanceGroupRepository;
    private final DancerRepository dancerRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean canAcceptNewBooking(Long crewId) {
        // ✅ Load crew để check activation status và work status
        CrewDanceGroup crew = crewDanceGroupRepository.findByCrewId(crewId).orElse(null);
        
        if (crew == null) {
            return false;
        }
        
        // ✅ Phải được kích hoạt (ACTIVATED)
        if (crew.getActivationStatus() == null
                || !StatusEnum.DANCE_CREW_ACTIVATED
                        .getName()
                        .equals(crew.getActivationStatus().getStatusName())) {
            return false;
        }
        
        // ✅ Chưa đầy tải (work status != FULL)
        if (crew.getWorkStatus() != null
                && StatusEnum.DANCE_CREW_FULL
                        .getName()
                        .equals(crew.getWorkStatus().getStatusName())) {
            return false;
        }
        
        // ✅ Check số lượng booking active
        long activeCount = assignmentRepository.countActiveBookingsForCrew(crewId);
        return activeCount < MAX_ACTIVE_BOOKINGS_PER_CREW;
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveBookings(Long crewId) {
        return assignmentRepository.countActiveBookingsForCrew(crewId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasScheduleConflict(Long crewId, Instant startTime, Instant endTime) {
        if (startTime == null || endTime == null) {
            return false;
        }
        long conflicts = assignmentRepository.countScheduleConflicts(crewId, startTime, endTime);
        return conflicts > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasScheduleConflictExcludingBooking(
            Long crewId, Instant startTime, Instant endTime, Long excludeBookingId) {
        if (startTime == null || endTime == null) {
            return false;
        }
        long conflicts =
                assignmentRepository.countScheduleConflictsExcluding(crewId, startTime, endTime, excludeBookingId);
        return conflicts > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public CrewAvailabilityResponse getCrewAvailability(Long dancerId, Instant startTime, Instant endTime) {
        // Validate input
        if (startTime == null || endTime == null) {
            throw new ApplicationException(ErrorConstant.INVALID_TIME_RANGE);
        }
        if (!startTime.isBefore(endTime)) {
            throw new ApplicationException(ErrorConstant.INVALID_TIME_RANGE);
        }

        // Lấy dancer
        Dancer dancer = dancerRepository
                .findDancerDetailById(dancerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        // ✅ Lấy tất cả crew members đã kích hoạt (ACTIVATED)
        List<CrewDanceGroup> allCrews = dancer.getCrewDanceGroups().stream()
                .filter(crew -> crew.getActivationStatus() != null
                        && StatusEnum.DANCE_CREW_ACTIVATED
                                .getName()
                                .equals(crew.getActivationStatus().getStatusName()))
                .toList();

        int totalCrews = allCrews.size();
        int availableCount = 0;
        List<CrewMemberAvailability> crewDetails = new ArrayList<>();

        for (CrewDanceGroup crew : allCrews) {
            long activeBookings = countActiveBookings(crew.getId());
            boolean hasConflict = hasScheduleConflict(crew.getId(), startTime, endTime);
            boolean canAccept = canAcceptNewBooking(crew.getId());
            boolean isAvailable = canAccept && !hasConflict;

            if (isAvailable) {
                availableCount++;
            }

            String unavailableReason = null;
            if (!isAvailable) {
                if (!canAccept) {
                    unavailableReason = "Đã đạt giới hạn 3 booking đang hoạt động";
                } else if (hasConflict) {
                    unavailableReason = "Trùng lịch với booking khác";
                }
            }

            crewDetails.add(CrewMemberAvailability.builder()
                    .crewId(crew.getId())
                    .crewName(crew.getDancerName())
                    .isAvailable(isAvailable)
                    .currentActiveBookings((int) activeBookings)
                    .hasScheduleConflict(hasConflict)
                    .unavailableReason(unavailableReason)
                    .build());
        }

        boolean canAcceptBooking = availableCount > 0;
        String message = canAcceptBooking
                ? String.format("Có %d/%d thành viên available", availableCount, totalCrews)
                : "Không có thành viên nào available. Vui lòng chọn thời gian khác hoặc nhóm nhảy khác.";

        return CrewAvailabilityResponse.builder()
                .dancerId(dancerId)
                .dancerName(dancer.getDanceCrewName())
                .totalCrewMembers(totalCrews)
                .availableCrewMembers(availableCount)
                .canAcceptBooking(canAcceptBooking)
                .message(message)
                .crewDetails(crewDetails)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CrewAvailabilityResponse getCrewAvailabilityByDate(Long dancerId, LocalDate bookingDate) {
        // Convert LocalDate sang Instant (start of day và end of day)
        Instant startOfDay = bookingDate.atStartOfDay(DateTimeUtils.VN_ZONE).toInstant();
        Instant endOfDay =
                bookingDate.plusDays(1).atStartOfDay(DateTimeUtils.VN_ZONE).toInstant();

        return getCrewAvailability(dancerId, startOfDay, endOfDay);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, Long> countActiveBookingsBatch(List<Long> crewIds) {
        if (crewIds == null || crewIds.isEmpty()) {
            return new HashMap<>();
        }

        // Gọi batch query để tránh N+1 problem
        List<Object[]> results = assignmentRepository.countActiveBookingsForCrewsBatch(crewIds);

        // Convert kết quả từ Object[] sang Map<crewId, count>
        Map<Long, Long> bookingCounts = new HashMap<>();
        for (Object[] result : results) {
            Long crewId = ((Number) result[0]).longValue();
            Long count = ((Number) result[1]).longValue();
            bookingCounts.put(crewId, count);
        }

        // Đảm bảo tất cả crewIds đều có trong map (nếu không có booking thì count = 0)
        for (Long crewId : crewIds) {
            bookingCounts.putIfAbsent(crewId, 0L);
        }

        return bookingCounts;
    }
}
