package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.booking.JobPostDetailResponse;
import capstone.dhop.site.dto.response.booking.JobPostResponse;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.JobPost;
import capstone.dhop.site.util.DateTimeUtils;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper để convert JobPost entity sang DTO response.
 */
@Component
public class JobPostMapper {

    /**
     * Convert JobPost entity sang JobPostResponse DTO.
     *
     * @param jobPost entity
     * @return JobPostResponse DTO
     */
    public static JobPostResponse toResponse(JobPost jobPost) {
        if (jobPost == null) {
            return null;
        }

        // Map Area
        AreaResponse areaResponse = null;
        if (jobPost.getArea() != null) {
            areaResponse = AreaResponse.builder()
                    .id(jobPost.getArea().getId())
                    .city(jobPost.getArea().getCity())
                    .ward(jobPost.getArea().getWard())
                    .build();
        }

        // Map posted by user
        UserResponse postedByResponse = null;
        if (jobPost.getPostedBy() != null) {
            postedByResponse = UserMapper.buildUserResponse(jobPost.getPostedBy());
        }

        // Count applications
        int applicationCount =
                jobPost.getApplications() != null ? jobPost.getApplications().size() : 0;

        // Map desired song links
        List<String> desiredSongLinks = null;
        if (jobPost.getDesiredSongLinks() != null && !jobPost.getDesiredSongLinks().isEmpty()) {
            desiredSongLinks = jobPost.getDesiredSongLinks().stream()
                    .map(link -> link.getSongLink())
                    .toList();
        }

        return JobPostResponse.builder()
                .id(jobPost.getId())
                .title(jobPost.getTitle())
                .description(jobPost.getDescription())
                .providerType(
                        jobPost.getProviderType() != null ? jobPost.getProviderType().name() : null)
                .expectedPrice(jobPost.getExpectedPrice())
                .eventDate(jobPost.getEventDate())
                .startTime(jobPost.getStartTime())
                .endTime(jobPost.getEndTime())
                .numberOfSessions(jobPost.getNumberOfSessions())
                .sessionDurationMinutes(jobPost.getSessionDurationMinutes())
                .area(areaResponse)
                .locationText(jobPost.getLocationText())
                .status(jobPost.getStatus() != null ? jobPost.getStatus().name() : null)
                .expiresAt(DateTimeUtils.format(jobPost.getExpiresAt()))
                .postedBy(postedByResponse)
                .applicationCount(applicationCount)
                // DANCER-specific fields
                .eventType(jobPost.getEventType())
                .referenceLink(jobPost.getReferenceLink())
                .danceGenre(jobPost.getDanceGenre())
                .specificSong(jobPost.getSpecificSong())
                .performanceDurationMinutes(jobPost.getPerformanceDurationMinutes())
                .bookingType(jobPost.getBookingType())
                .callTime(jobPost.getCallTime() != null ? DateTimeUtils.format(jobPost.getCallTime()) : null)
                .numberOfPeople(jobPost.getNumberOfPeople())
                .desiredSongLinks(desiredSongLinks)
                // CHOREOGRAPHER-specific fields
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                .scheduleType(jobPost.getScheduleType())
                .numberOfStudents(jobPost.getNumberOfStudents())
                .averageAge(jobPost.getAverageAge())
                .studentLevelId(jobPost.getStudentLevel() != null ? jobPost.getStudentLevel().getId() : null)
                .studentLevelName(
                        jobPost.getStudentLevel() != null ? jobPost.getStudentLevel().getName() : jobPost.getCurrentLevel())
                .currentLevel(jobPost.getCurrentLevel())
                .studentGender(jobPost.getStudentGender())
                .locationType(jobPost.getLocationType())
                // Timestamps
                .createdAt(DateTimeUtils.format(jobPost.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(jobPost.getUpdatedAt()))
                .build();
    }

    /**
     * Convert JobPost entity sang JobPostResponse DTO với thông tin canApply cho provider.
     *
     * @param jobPost entity
     * @param canApply provider có thể apply không
     * @param conflictReason lý do không thể apply (nếu có)
     * @param alreadyApplied provider đã apply chưa
     * @return JobPostResponse DTO
     */
    public static JobPostResponse toResponseWithApplyInfo(
            JobPost jobPost, boolean canApply, String conflictReason, boolean alreadyApplied) {
        JobPostResponse response = toResponse(jobPost);
        if (response != null) {
            response.setCanApply(canApply);
            response.setConflictReason(conflictReason);
            response.setAlreadyApplied(alreadyApplied);
        }
        return response;
    }

    /**
     * Convert JobPost entity sang JobPostDetailResponse DTO (bao gồm danh sách applications).
     *
     * @param jobPost entity
     * @param applicationResponses danh sách application responses
     * @return JobPostDetailResponse DTO
     */
    public static JobPostDetailResponse toDetailResponse(
            JobPost jobPost,
            List<capstone.dhop.site.dto.response.booking.JobApplicationResponse> applicationResponses) {
        if (jobPost == null) {
            return null;
        }

        // Map Area
        AreaResponse areaResponse = null;
        if (jobPost.getArea() != null) {
            areaResponse = AreaResponse.builder()
                    .id(jobPost.getArea().getId())
                    .city(jobPost.getArea().getCity())
                    .ward(jobPost.getArea().getWard())
                    .build();
        }

        // Map posted by user
        UserResponse postedByResponse = null;
        if (jobPost.getPostedBy() != null) {
            postedByResponse = UserMapper.buildUserResponse(jobPost.getPostedBy());
        }

        // Map desired song links
        List<String> desiredSongLinks = null;
        if (jobPost.getDesiredSongLinks() != null && !jobPost.getDesiredSongLinks().isEmpty()) {
            desiredSongLinks = jobPost.getDesiredSongLinks().stream()
                    .map(link -> link.getSongLink())
                    .toList();
        }

        return JobPostDetailResponse.builder()
                .id(jobPost.getId())
                .title(jobPost.getTitle())
                .description(jobPost.getDescription())
                .providerType(
                        jobPost.getProviderType() != null ? jobPost.getProviderType().name() : null)
                .expectedPrice(jobPost.getExpectedPrice())
                .eventDate(jobPost.getEventDate())
                .startTime(jobPost.getStartTime())
                .endTime(jobPost.getEndTime())
                .numberOfSessions(jobPost.getNumberOfSessions())
                .sessionDurationMinutes(jobPost.getSessionDurationMinutes())
                .area(areaResponse)
                .locationText(jobPost.getLocationText())
                .status(jobPost.getStatus() != null ? jobPost.getStatus().name() : null)
                .expiresAt(DateTimeUtils.format(jobPost.getExpiresAt()))
                .postedBy(postedByResponse)
                .applications(applicationResponses)
                .applicationCount(applicationResponses != null ? applicationResponses.size() : 0)
                // DANCER-specific fields
                .eventType(jobPost.getEventType())
                .referenceLink(jobPost.getReferenceLink())
                .danceGenre(jobPost.getDanceGenre())
                .specificSong(jobPost.getSpecificSong())
                .performanceDurationMinutes(jobPost.getPerformanceDurationMinutes())
                .bookingType(jobPost.getBookingType())
                .callTime(jobPost.getCallTime() != null ? DateTimeUtils.format(jobPost.getCallTime()) : null)
                .numberOfPeople(jobPost.getNumberOfPeople())
                .desiredSongLinks(desiredSongLinks)
                // CHOREOGRAPHER-specific fields
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                .scheduleType(jobPost.getScheduleType())
                .numberOfStudents(jobPost.getNumberOfStudents())
                .averageAge(jobPost.getAverageAge())
                .studentLevelId(jobPost.getStudentLevel() != null ? jobPost.getStudentLevel().getId() : null)
                .studentLevelName(
                        jobPost.getStudentLevel() != null ? jobPost.getStudentLevel().getName() : jobPost.getCurrentLevel())
                .currentLevel(jobPost.getCurrentLevel())
                .studentGender(jobPost.getStudentGender())
                .locationType(jobPost.getLocationType())
                // Timestamps
                .createdAt(DateTimeUtils.format(jobPost.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(jobPost.getUpdatedAt()))
                .build();
    }
}

