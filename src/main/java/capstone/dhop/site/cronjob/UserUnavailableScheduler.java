package capstone.dhop.site.cronjob;

import capstone.dhop.site.model.UserUnavailablePeriod;
import capstone.dhop.site.model.UserUnavailablePeriod.UnavailableStatus;
import capstone.dhop.site.model.UserUnavailablePeriod.UnavailableType;
import capstone.dhop.site.repository.UserRepository;
import capstone.dhop.site.repository.UserUnavailablePeriodRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "User Unavailable Scheduler")
public class UserUnavailableScheduler {

    private final UserUnavailablePeriodRepository periodRepository;
    private final UserRepository userRepository;

    // Chạy mỗi ngày lúc 00:00
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void processUnavailablePeriods() {
        LocalDate today = LocalDate.now();
        log.info("⏰ Processing unavailable periods for date: {}", today);

        // ===== 1. Activate các periods bắt đầu hôm nay (LONG_TERM và SHORT_TERM) =====
        List<UserUnavailablePeriod> startingPeriods =
                periodRepository.findByStartDateAndStatus(today, UnavailableStatus.ACTIVE);

        for (UserUnavailablePeriod period : startingPeriods) {
            // ✅ FIX: Set active = false cho CẢ LONG_TERM và SHORT_TERM
            period.getUser().setActive(false);
            userRepository.save(period.getUser());
            log.info(
                    "🔒 Deactivated user {} for {} period starting today",
                    period.getUser().getId(),
                    period.getType());
        }

        // ===== 2. Complete các SHORT_TERM periods đã kết thúc (endDate là hôm qua) =====
        List<UserUnavailablePeriod> endingPeriods = periodRepository.findByEndDateAndStatusAndType(
                today.minusDays(1), UnavailableStatus.ACTIVE, UnavailableType.SHORT_TERM);

        for (UserUnavailablePeriod period : endingPeriods) {
            period.setStatus(UnavailableStatus.COMPLETED);
            periodRepository.save(period);

            // ✅ FIX: Set user.active = true nếu không còn period active nào khác
            boolean hasOtherActivePeriods =
                    periodRepository.existsByUserIdAndStatus(period.getUser().getId(), UnavailableStatus.ACTIVE);

            if (!hasOtherActivePeriods) {
                period.getUser().setActive(true);
                userRepository.save(period.getUser());
                log.info(
                        "✅ Reactivated user {} after SHORT_TERM period ended (no other active periods)",
                        period.getUser().getId());
            } else {
                log.info(
                        "⏳ User {} still has other active periods, keeping inactive",
                        period.getUser().getId());
            }

            log.info(
                    "✅ Completed SHORT_TERM period {} for user {}",
                    period.getId(),
                    period.getUser().getId());
        }

        log.info(
                "✅ Finished processing unavailable periods - {} started, {} ended",
                startingPeriods.size(),
                endingPeriods.size());
    }
}
