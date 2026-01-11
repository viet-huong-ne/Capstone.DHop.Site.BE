package capstone.dhop.site.mapper;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.dto.response.booking.*;
import capstone.dhop.site.dto.response.user.UserResponse;
import capstone.dhop.site.model.DanceType;
import capstone.dhop.site.model.JobPost;
import capstone.dhop.site.model.JobPostDesiredSongLink;
import capstone.dhop.site.model.enums.JobProviderType;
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
        if (jobPost.getDesiredSongLinks() != null
                && !jobPost.getDesiredSongLinks().isEmpty()) {
            desiredSongLinks = jobPost.getDesiredSongLinks().stream()
                    .map(link -> link.getSongLink())
                    .toList();
        }

        return JobPostResponse.builder()
                .id(jobPost.getId())
                .title(jobPost.getTitle())
                .description(jobPost.getDescription())
                .providerType(
                        jobPost.getProviderType() != null
                                ? jobPost.getProviderType().name()
                                : null)
                .expectedPrice(jobPost.getExpectedPrice())
                .eventDate(jobPost.getEventDate())
                .startTime(jobPost.getStartTime())
                .endTime(jobPost.getEndTime())
                .numberOfSessions(jobPost.getNumberOfSessions())
                .area(areaResponse)
                .locationText(jobPost.getLocationText())
                .status(jobPost.getStatus() != null ? jobPost.getStatus().name() : null)
                .expiresAt(DateTimeUtils.format(jobPost.getExpiresAt()))
                .postedBy(postedByResponse)
                .applicationCount(applicationCount)
                // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                // DANCER-specific fields
                .referenceLink(jobPost.getReferenceLink())
                .specificSong(jobPost.getSpecificSong())
                .performanceDurationMinutes(jobPost.getPerformanceDurationMinutes())
                .bookingType(jobPost.getBookingType())
                // callTime đã bị bỏ khỏi job post
                .numberOfPeople(jobPost.getNumberOfPeople())
                .desiredSongLinks(desiredSongLinks)
                // Dance Types (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .danceTypeIds(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getId)
                                        .toList()
                                : null)
                .danceTypeNames(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getType)
                                        .toList()
                                : null)
                // CHOREOGRAPHER-specific fields
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                // scheduleType đã bị deprecated và không còn được sử dụng
                .numberOfStudents(jobPost.getNumberOfStudents())
                .numberOfMaleStudents(jobPost.getNumberOfMaleStudents()) // ✅ ADDED
                .numberOfFemaleStudents(jobPost.getNumberOfFemaleStudents()) // ✅ ADDED
                .averageAge(jobPost.getAverageAge())
                .studentLevelId(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getId()
                                : null)
                .studentLevelName(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getName()
                                : jobPost.getCurrentLevel())
                .currentLevel(jobPost.getCurrentLevel())
                .studentGender(jobPost.getStudentGender())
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
            JobPost jobPost, Boolean canApply, String conflictReason, boolean alreadyApplied) {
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
        if (jobPost.getDesiredSongLinks() != null
                && !jobPost.getDesiredSongLinks().isEmpty()) {
            desiredSongLinks = jobPost.getDesiredSongLinks().stream()
                    .map(link -> link.getSongLink())
                    .toList();
        }

        return JobPostDetailResponse.builder()
                .id(jobPost.getId())
                .title(jobPost.getTitle())
                .description(jobPost.getDescription())
                .providerType(
                        jobPost.getProviderType() != null
                                ? jobPost.getProviderType().name()
                                : null)
                .expectedPrice(jobPost.getExpectedPrice())
                .eventDate(jobPost.getEventDate())
                .startTime(jobPost.getStartTime())
                .endTime(jobPost.getEndTime())
                .numberOfSessions(jobPost.getNumberOfSessions())
                .area(areaResponse)
                .locationText(jobPost.getLocationText())
                .status(jobPost.getStatus() != null ? jobPost.getStatus().name() : null)
                .expiresAt(DateTimeUtils.format(jobPost.getExpiresAt()))
                .postedBy(postedByResponse)
                .applications(applicationResponses)
                .applicationCount(applicationResponses != null ? applicationResponses.size() : 0)
                // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                // DANCER-specific fields
                .referenceLink(jobPost.getReferenceLink())
                .specificSong(jobPost.getSpecificSong())
                .performanceDurationMinutes(jobPost.getPerformanceDurationMinutes())
                .bookingType(jobPost.getBookingType())
                // callTime đã bị bỏ khỏi job post
                .numberOfPeople(jobPost.getNumberOfPeople())
                .desiredSongLinks(desiredSongLinks)
                // Dance Types (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .danceTypeIds(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getId)
                                        .toList()
                                : null)
                .danceTypeNames(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getType)
                                        .toList()
                                : null)
                // CHOREOGRAPHER-specific fields
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                // scheduleType đã bị deprecated và không còn được sử dụng
                .numberOfStudents(jobPost.getNumberOfStudents())
                .numberOfMaleStudents(jobPost.getNumberOfMaleStudents()) // ✅ ADDED
                .numberOfFemaleStudents(jobPost.getNumberOfFemaleStudents()) // ✅ ADDED
                .averageAge(jobPost.getAverageAge())
                .studentLevelId(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getId()
                                : null)
                .studentLevelName(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getName()
                                : jobPost.getCurrentLevel())
                .currentLevel(jobPost.getCurrentLevel())
                .studentGender(jobPost.getStudentGender())
                // Timestamps
                .createdAt(DateTimeUtils.format(jobPost.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(jobPost.getUpdatedAt()))
                .build();
    }

    // ==================== NEW METHODS FOR SEPARATED RESPONSES ====================

    /**
     * Convert JobPost entity sang DancerJobPostResponse DTO.
     *
     * @param jobPost entity
     * @return DancerJobPostResponse DTO
     */
    public static DancerJobPostResponse toDancerResponse(JobPost jobPost) {
        if (jobPost == null || jobPost.getProviderType() != JobProviderType.DANCER) {
            return null;
        }

        AreaResponse areaResponse = null;
        if (jobPost.getArea() != null) {
            areaResponse = AreaResponse.builder()
                    .id(jobPost.getArea().getId())
                    .city(jobPost.getArea().getCity())
                    .ward(jobPost.getArea().getWard())
                    .build();
        }

        UserResponse postedByResponse = null;
        if (jobPost.getPostedBy() != null) {
            postedByResponse = UserMapper.buildUserResponse(jobPost.getPostedBy());
        }

        int applicationCount =
                jobPost.getApplications() != null ? jobPost.getApplications().size() : 0;

        List<String> desiredSongLinks = null;
        if (jobPost.getDesiredSongLinks() != null
                && !jobPost.getDesiredSongLinks().isEmpty()) {
            desiredSongLinks = jobPost.getDesiredSongLinks().stream()
                    .map(link -> link.getSongLink())
                    .toList();
        }

        // Map act items
        List<ActItemResponse> actItemResponses = null;
        Integer totalActDurationMinutes = null;
        if (jobPost.getActItems() != null && !jobPost.getActItems().isEmpty()) {
            actItemResponses = jobPost.getActItems().stream()
                    .sorted(java.util.Comparator.comparingInt(capstone.dhop.site.model.JobPostActItem::getOrderIndex))
                    .map(act -> ActItemResponse.builder()
                            .id(act.getId())
                            .songName(act.getSongName())
                            .danceTypeId(
                                    act.getDanceType() != null
                                            ? act.getDanceType().getId()
                                            : null)
                            .danceTypeName(
                                    act.getDanceType() != null
                                            ? act.getDanceType().getType()
                                            : null)
                            .durationMinutes(act.getDurationMinutes())
                            .description(act.getDescription())
                            .referenceLink(act.getReferenceLink())
                            .orderIndex(act.getOrderIndex())
                            .build())
                    .toList();

            totalActDurationMinutes = jobPost.getActItems().stream()
                    .filter(a -> a.getDurationMinutes() != null)
                    .mapToInt(capstone.dhop.site.model.JobPostActItem::getDurationMinutes)
                    .sum();
        } else {
            actItemResponses = new java.util.ArrayList<>();
            totalActDurationMinutes = 0;
        }

        return DancerJobPostResponse.builder()
                .id(jobPost.getId())
                .title(jobPost.getTitle())
                .description(jobPost.getDescription())
                .providerType("DANCER")
                .expectedPrice(jobPost.getExpectedPrice())
                .eventDate(jobPost.getEventDate())
                .startTime(jobPost.getStartTime())
                .endTime(jobPost.getEndTime())
                .area(areaResponse)
                .locationText(jobPost.getLocationText())
                .status(jobPost.getStatus() != null ? jobPost.getStatus().name() : null)
                .expiresAt(DateTimeUtils.format(jobPost.getExpiresAt()))
                .postedBy(postedByResponse)
                .applicationCount(applicationCount)
                // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                // DANCER-specific fields
                .referenceLink(jobPost.getReferenceLink())
                .danceTypeIds(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getId)
                                        .toList()
                                : null)
                .danceTypeNames(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getType)
                                        .toList()
                                : null)
                .specificSong(jobPost.getSpecificSong())
                .performanceDurationMinutes(jobPost.getPerformanceDurationMinutes())
                .bookingType(jobPost.getBookingType() != null ? jobPost.getBookingType() : "STANDARD_BOOKING")
                // callTime đã bị bỏ khỏi Dancer job post
                .numberOfPeople(jobPost.getNumberOfPeople())
                .desiredSongLinks(desiredSongLinks)
                .actItems(actItemResponses)
                .totalActDurationMinutes(totalActDurationMinutes)
                .createdAt(DateTimeUtils.format(jobPost.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(jobPost.getUpdatedAt()))
                .build();
    }

    /**
     * Convert JobPost entity sang DancerJobPostResponse DTO với thông tin canApply cho provider.
     *
     * @param jobPost entity
     * @param canApply provider có thể apply không
     * @param conflictReason lý do không thể apply (nếu có)
     * @param alreadyApplied provider đã apply chưa
     * @return DancerJobPostResponse DTO
     */
    public static DancerJobPostResponse toDancerResponseWithApplyInfo(
            JobPost jobPost, Boolean canApply, String conflictReason, boolean alreadyApplied) {
        DancerJobPostResponse response = toDancerResponse(jobPost);
        if (response != null) {
            response.setCanApply(canApply);
            response.setConflictReason(conflictReason);
            response.setAlreadyApplied(alreadyApplied);
        }
        return response;
    }

    /**
     * Convert JobPost entity sang ChoreographerJobPostResponse DTO.
     *
     * @param jobPost entity
     * @return ChoreographerJobPostResponse DTO
     */
    public static ChoreographerJobPostResponse toChoreographerResponse(JobPost jobPost) {
        if (jobPost == null || jobPost.getProviderType() != JobProviderType.CHOREOGRAPHER) {
            return null;
        }

        AreaResponse areaResponse = null;
        if (jobPost.getArea() != null) {
            areaResponse = AreaResponse.builder()
                    .id(jobPost.getArea().getId())
                    .city(jobPost.getArea().getCity())
                    .ward(jobPost.getArea().getWard())
                    .build();
        }

        UserResponse postedByResponse = null;
        if (jobPost.getPostedBy() != null) {
            postedByResponse = UserMapper.buildUserResponse(jobPost.getPostedBy());
        }

        int applicationCount =
                jobPost.getApplications() != null ? jobPost.getApplications().size() : 0;

        List<String> desiredSongLinks = null;
        if (jobPost.getDesiredSongLinks() != null
                && !jobPost.getDesiredSongLinks().isEmpty()) {
            desiredSongLinks = jobPost.getDesiredSongLinks().stream()
                    .map(JobPostDesiredSongLink::getSongLink)
                    .toList();
        }

        return ChoreographerJobPostResponse.builder()
                .id(jobPost.getId())
                .title(jobPost.getTitle())
                .description(jobPost.getDescription())
                .providerType("CHOREOGRAPHER")
                .expectedPrice(jobPost.getExpectedPrice())
                .numberOfSessions(jobPost.getNumberOfSessions())
                .area(areaResponse)
                .locationText(jobPost.getLocationText())
                .status(jobPost.getStatus() != null ? jobPost.getStatus().name() : null)
                .expiresAt(DateTimeUtils.format(jobPost.getExpiresAt()))
                .postedBy(postedByResponse)
                .applicationCount(applicationCount)
                .danceTypeIds(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getId)
                                        .toList()
                                : null)
                .danceTypeNames(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getType)
                                        .toList()
                                : null)
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                .numberOfStudents(jobPost.getNumberOfStudents())
                .averageAge(jobPost.getAverageAge())
                .studentLevelId(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getId()
                                : null)
                .studentLevelName(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getName()
                                : jobPost.getCurrentLevel())
                .studentLevelDescription(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getDescription()
                                : null)
                .studentGender(jobPost.getStudentGender())
                .referenceLink(jobPost.getReferenceLink())
                .desiredSongLinks(desiredSongLinks)
                .trainingSessions(
                        jobPost.getTrainingSessions() != null
                                        && !jobPost.getTrainingSessions().isEmpty()
                                ? jobPost.getTrainingSessions().stream()
                                        .sorted((a, b) -> {
                                            if (a.getSessionOrder() != null && b.getSessionOrder() != null) {
                                                return a.getSessionOrder().compareTo(b.getSessionOrder());
                                            }
                                            if (a.getScheduledTime() != null && b.getScheduledTime() != null) {
                                                return a.getScheduledTime().compareTo(b.getScheduledTime());
                                            }
                                            return 0;
                                        })
                                        .map(session ->
                                                capstone.dhop.site.dto.response.training.TrainingSessionResponse
                                                        .builder()
                                                        .scheduledTime(DateTimeUtils.format(session.getScheduledTime()))
                                                        .durationMinutes(session.getDurationMinutes())
                                                        .endTime(DateTimeUtils.format(session.getScheduledTime()
                                                                .plusMinutes(session.getDurationMinutes())))
                                                        .sessionNo(session.getSessionOrder())
                                                        .build())
                                        .toList()
                                : null)
                .createdAt(DateTimeUtils.format(jobPost.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(jobPost.getUpdatedAt()))
                .build();
    }

    /**
     * Convert JobPost entity sang ChoreographerJobPostResponse DTO với thông tin canApply cho provider.
     *
     * @param jobPost entity
     * @param canApply provider có thể apply không
     * @param conflictReason lý do không thể apply (nếu có)
     * @param alreadyApplied provider đã apply chưa
     * @return ChoreographerJobPostResponse DTO
     */
    public static ChoreographerJobPostResponse toChoreographerResponseWithApplyInfo(
            JobPost jobPost, Boolean canApply, String conflictReason, boolean alreadyApplied) {
        ChoreographerJobPostResponse response = toChoreographerResponse(jobPost);
        if (response != null) {
            response.setCanApply(canApply);
            response.setConflictReason(conflictReason);
            response.setAlreadyApplied(alreadyApplied);
        }
        return response;
    }

    /**
     * Convert JobPost entity sang DancerJobPostDetailResponse DTO (bao gồm danh sách applications).
     *
     * @param jobPost entity
     * @param applicationResponses danh sách application responses
     * @return DancerJobPostDetailResponse DTO
     */
    public static DancerJobPostDetailResponse toDancerDetailResponse(
            JobPost jobPost, List<JobApplicationResponse> applicationResponses) {
        if (jobPost == null || jobPost.getProviderType() != JobProviderType.DANCER) {
            return null;
        }

        AreaResponse areaResponse = null;
        if (jobPost.getArea() != null) {
            areaResponse = AreaResponse.builder()
                    .id(jobPost.getArea().getId())
                    .city(jobPost.getArea().getCity())
                    .ward(jobPost.getArea().getWard())
                    .build();
        }

        UserResponse postedByResponse = null;
        if (jobPost.getPostedBy() != null) {
            postedByResponse = UserMapper.buildUserResponse(jobPost.getPostedBy());
        }

        List<String> desiredSongLinks = null;
        if (jobPost.getDesiredSongLinks() != null
                && !jobPost.getDesiredSongLinks().isEmpty()) {
            desiredSongLinks = jobPost.getDesiredSongLinks().stream()
                    .map(link -> link.getSongLink())
                    .toList();
        }

        // Map act items
        List<ActItemResponse> actItemResponses = null;
        Integer totalActDurationMinutes = null;
        if (jobPost.getActItems() != null && !jobPost.getActItems().isEmpty()) {
            actItemResponses = jobPost.getActItems().stream()
                    .sorted(java.util.Comparator.comparingInt(capstone.dhop.site.model.JobPostActItem::getOrderIndex))
                    .map(act -> ActItemResponse.builder()
                            .id(act.getId())
                            .songName(act.getSongName())
                            .danceTypeId(
                                    act.getDanceType() != null
                                            ? act.getDanceType().getId()
                                            : null)
                            .danceTypeName(
                                    act.getDanceType() != null
                                            ? act.getDanceType().getType()
                                            : null)
                            .durationMinutes(act.getDurationMinutes())
                            .description(act.getDescription())
                            .referenceLink(act.getReferenceLink())
                            .orderIndex(act.getOrderIndex())
                            .build())
                    .toList();

            totalActDurationMinutes = jobPost.getActItems().stream()
                    .filter(a -> a.getDurationMinutes() != null)
                    .mapToInt(capstone.dhop.site.model.JobPostActItem::getDurationMinutes)
                    .sum();
        } else {
            actItemResponses = new java.util.ArrayList<>();
            totalActDurationMinutes = 0;
        }

        return DancerJobPostDetailResponse.builder()
                .id(jobPost.getId())
                .title(jobPost.getTitle())
                .description(jobPost.getDescription())
                .providerType("DANCER")
                .expectedPrice(jobPost.getExpectedPrice())
                .eventDate(jobPost.getEventDate())
                .startTime(jobPost.getStartTime())
                .endTime(jobPost.getEndTime())
                .area(areaResponse)
                .locationText(jobPost.getLocationText())
                .status(jobPost.getStatus() != null ? jobPost.getStatus().name() : null)
                .expiresAt(DateTimeUtils.format(jobPost.getExpiresAt()))
                .postedBy(postedByResponse)
                .applications(applicationResponses)
                .applicationCount(applicationResponses != null ? applicationResponses.size() : 0)
                // Goal (dùng chung cho cả DANCER và CHOREOGRAPHER)
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                // DANCER-specific fields
                .referenceLink(jobPost.getReferenceLink())
                .danceTypeIds(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getId)
                                        .toList()
                                : null)
                .danceTypeNames(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getType)
                                        .toList()
                                : null)
                .specificSong(jobPost.getSpecificSong())
                .performanceDurationMinutes(jobPost.getPerformanceDurationMinutes())
                .bookingType(jobPost.getBookingType() != null ? jobPost.getBookingType() : "STANDARD_BOOKING")
                // callTime đã bị bỏ khỏi Dancer job post
                .numberOfPeople(jobPost.getNumberOfPeople())
                .desiredSongLinks(desiredSongLinks)
                .actItems(actItemResponses)
                .totalActDurationMinutes(totalActDurationMinutes)
                .createdAt(DateTimeUtils.format(jobPost.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(jobPost.getUpdatedAt()))
                .build();
    }

    /**
     * Convert JobPost entity sang ChoreographerJobPostDetailResponse DTO (bao gồm danh sách applications).
     *
     * @param jobPost entity
     * @param applicationResponses danh sách application responses
     * @return ChoreographerJobPostDetailResponse DTO
     */
    public static ChoreographerJobPostDetailResponse toChoreographerDetailResponse(
            JobPost jobPost, List<JobApplicationResponse> applicationResponses) {
        if (jobPost == null || jobPost.getProviderType() != JobProviderType.CHOREOGRAPHER) {
            return null;
        }

        AreaResponse areaResponse = null;
        if (jobPost.getArea() != null) {
            areaResponse = AreaResponse.builder()
                    .id(jobPost.getArea().getId())
                    .city(jobPost.getArea().getCity())
                    .ward(jobPost.getArea().getWard())
                    .build();
        }

        UserResponse postedByResponse = null;
        if (jobPost.getPostedBy() != null) {
            postedByResponse = UserMapper.buildUserResponse(jobPost.getPostedBy());
        }

        List<String> desiredSongLinks = null;
        if (jobPost.getDesiredSongLinks() != null
                && !jobPost.getDesiredSongLinks().isEmpty()) {
            desiredSongLinks = jobPost.getDesiredSongLinks().stream()
                    .map(JobPostDesiredSongLink::getSongLink)
                    .toList();
        }

        return ChoreographerJobPostDetailResponse.builder()
                .id(jobPost.getId())
                .title(jobPost.getTitle())
                .description(jobPost.getDescription())
                .providerType("CHOREOGRAPHER")
                .expectedPrice(jobPost.getExpectedPrice())
                .numberOfSessions(jobPost.getNumberOfSessions())
                .area(areaResponse)
                .locationText(jobPost.getLocationText())
                .status(jobPost.getStatus() != null ? jobPost.getStatus().name() : null)
                .expiresAt(DateTimeUtils.format(jobPost.getExpiresAt()))
                .postedBy(postedByResponse)
                .applications(applicationResponses)
                .applicationCount(applicationResponses != null ? applicationResponses.size() : 0)
                .danceTypeIds(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getId)
                                        .toList()
                                : null)
                .danceTypeNames(
                        jobPost.getDanceTypes() != null
                                        && !jobPost.getDanceTypes().isEmpty()
                                ? jobPost.getDanceTypes().stream()
                                        .map(DanceType::getType)
                                        .toList()
                                : null)
                .goalId(jobPost.getGoal() != null ? jobPost.getGoal().getId() : null)
                .goalName(jobPost.getGoal() != null ? jobPost.getGoal().getName() : null)
                .goalDescription(jobPost.getGoal() != null ? jobPost.getGoal().getDescription() : null)
                .numberOfStudents(jobPost.getNumberOfStudents())
                .averageAge(jobPost.getAverageAge())
                .studentLevelId(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getId()
                                : null)
                .studentLevelName(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getName()
                                : jobPost.getCurrentLevel())
                .studentLevelDescription(
                        jobPost.getStudentLevel() != null
                                ? jobPost.getStudentLevel().getDescription()
                                : null)
                .studentGender(jobPost.getStudentGender())
                .referenceLink(jobPost.getReferenceLink())
                .desiredSongLinks(desiredSongLinks)
                .trainingSessions(
                        jobPost.getTrainingSessions() != null
                                        && !jobPost.getTrainingSessions().isEmpty()
                                ? jobPost.getTrainingSessions().stream()
                                        .sorted((a, b) -> {
                                            if (a.getSessionOrder() != null && b.getSessionOrder() != null) {
                                                return a.getSessionOrder().compareTo(b.getSessionOrder());
                                            }
                                            if (a.getScheduledTime() != null && b.getScheduledTime() != null) {
                                                return a.getScheduledTime().compareTo(b.getScheduledTime());
                                            }
                                            return 0;
                                        })
                                        .map(session ->
                                                capstone.dhop.site.dto.response.training.TrainingSessionResponse
                                                        .builder()
                                                        .scheduledTime(DateTimeUtils.format(session.getScheduledTime()))
                                                        .durationMinutes(session.getDurationMinutes())
                                                        .endTime(DateTimeUtils.format(session.getScheduledTime()
                                                                .plusMinutes(session.getDurationMinutes())))
                                                        .sessionNo(session.getSessionOrder())
                                                        .build())
                                        .toList()
                                : null)
                .createdAt(DateTimeUtils.format(jobPost.getCreatedAt()))
                .updatedAt(DateTimeUtils.format(jobPost.getUpdatedAt()))
                .build();
    }
}
