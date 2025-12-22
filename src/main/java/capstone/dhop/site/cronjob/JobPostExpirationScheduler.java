package capstone.dhop.site.cronjob;

import static capstone.dhop.site.model.enums.NotificationEventEnum.BOOKING_CANCELLED;

import capstone.dhop.site.dto.request.notification.NotificationRequest;
import capstone.dhop.site.event.NotificationEvent;
import capstone.dhop.site.model.JobApplication;
import capstone.dhop.site.model.JobPost;
import capstone.dhop.site.model.enums.JobApplicationStatus;
import capstone.dhop.site.model.enums.JobPostStatus;
import capstone.dhop.site.model.enums.NotificationType;
import capstone.dhop.site.repository.JobPostRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Scheduled job để tự động check và đánh dấu các job post đã hết hạn,
 * đồng thời gửi thông báo cho customer và applicants.
 */
@Component
@RequiredArgsConstructor
@Slf4j(topic = "Job Post Expiration Scheduler")
public class JobPostExpirationScheduler {

    private final JobPostRepository jobPostRepository;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Chạy mỗi giờ để check các job post đã hết hạn.
     * Cron: "0 0 * * * ?" = chạy vào phút 0 của mỗi giờ.
     */
    @Scheduled(cron = "0 0 * * * ?")
    @Transactional
    public void checkAndNotifyExpiredJobPosts() {
        Instant now = Instant.now();
        log.info("Checking for expired job posts at {}", now);

        // Tìm các job post đã hết hạn nhưng chưa được đánh dấu là EXPIRED
        List<JobPost> expiredJobPosts = jobPostRepository.findByStatusAndExpiresAtBefore(JobPostStatus.OPEN, now);

        if (expiredJobPosts.isEmpty()) {
            log.info("No expired job posts found");
            return;
        }

        log.info("Found {} expired job posts to process", expiredJobPosts.size());

        for (JobPost jobPost : expiredJobPosts) {
            try {
                // Đổi status sang EXPIRED
                jobPost.setStatus(JobPostStatus.EXPIRED);
                jobPostRepository.save(jobPost);
                log.info("Marked job post {} as EXPIRED", jobPost.getId());

                // Notify customer
                String customerUUID = jobPost.getPostedBy().getUserUUID();
                NotificationRequest customerNotification = NotificationRequest.builder()
                        .title("Công việc đã hết hạn")
                        .userUUID(customerUUID)
                        .message("Công việc của bạn đã hết hạn: " + jobPost.getTitle())
                        .type(NotificationType.warning)
                        .link("/profile?tab=jobs&jobPostId=" + jobPost.getId())
                        .event(BOOKING_CANCELLED)
                        .build();
                eventPublisher.publishEvent(
                        new NotificationEvent(this, customerUUID, BOOKING_CANCELLED, customerNotification));
                log.info("Sent expiration notification to customer {} for job post {}", customerUUID, jobPost.getId());

                // Notify applicants (chỉ những người đã apply và chưa bị reject/withdraw)
                if (jobPost.getApplications() != null
                        && !jobPost.getApplications().isEmpty()) {
                    for (JobApplication app : jobPost.getApplications()) {
                        if (app.getStatus() == JobApplicationStatus.APPLIED) {
                            String providerUUID = app.getProviderUser().getUserUUID();
                            NotificationRequest providerNotification = NotificationRequest.builder()
                                    .title("Công việc đã hết hạn")
                                    .userUUID(providerUUID)
                                    .message("Công việc bạn đã ứng tuyển đã hết hạn: " + jobPost.getTitle())
                                    .type(NotificationType.warning)
                                    .link("/profile?tab=applications")
                                    .event(BOOKING_CANCELLED)
                                    .build();
                            eventPublisher.publishEvent(
                                    new NotificationEvent(this, providerUUID, BOOKING_CANCELLED, providerNotification));
                            log.info(
                                    "Sent expiration notification to provider {} for job post {}",
                                    providerUUID,
                                    jobPost.getId());
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Error processing expired job post {}: {}", jobPost.getId(), e.getMessage(), e);
                // Continue với job post tiếp theo thay vì dừng toàn bộ process
            }
        }

        log.info("Completed processing {} expired job posts", expiredJobPosts.size());
    }
}
