package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.dancer.*;
import capstone.dhop.site.dto.request.user.UserUpdateProfile;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupPageResponse;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.dto.response.dancer.DancerCompleteWorkResponse;
import capstone.dhop.site.dto.response.dancer.DancerDetailResponse;
import capstone.dhop.site.dto.response.dancer.DancerFeedbackPageResponse;
import capstone.dhop.site.dto.response.dancer.DancerScheduleResponse;
import capstone.dhop.site.dto.response.dancer.DancerSetStatusBookingResponse;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface DancerService {
    void dancerUpdateProfile(UserUpdateProfile request);

    void dancerUpdateInformation(DancerUpdateRequest request);

    DancerSetStatusBookingResponse applyBookingForDancer(DancerSetStatusBookingRequest request);

    DancerSetStatusBookingResponse rejectBookingForDancer(DancerSetStatusBookingRequest request);

    DancerSetStatusBookingResponse startWorkForDancer(DancerSetStatusBookingRequest request);

    // CRUD Crew Member methods
    CrewDanceGroupResponse createCrewMember(CrewMemberCreateRequest request);

    List<CrewDanceGroupResponse> getAllCrewMembers();

    CrewDanceGroupPageResponse getAllCrewMembers(String status, Pageable pageable);

    CrewDanceGroupResponse getCrewMemberById(Long crewId);

    CrewDanceGroupResponse updateCrewMember(CrewMemberUpdateRequest request);

    void deleteCrewMember(CrewMemberDeleteRequest request);

    // Schedule and Work Completion methods
    List<DancerScheduleResponse> getDancerSchedule(
            Long dancerId, java.time.LocalDate startDate, java.time.LocalDate endDate);

    DancerCompleteWorkResponse completeWork(DancerCompleteWorkRequest request);

    // Assign members to booking
    DancerSetStatusBookingResponse assignMembersToBooking(AssignMembersRequest request);

    // Get dancer by ID
    DancerDetailResponse getDancerById(Long dancerId);

    DancerFeedbackPageResponse getDancerById(Long dancerId, Pageable pageable);

    /**
     * Đồng bộ work status của tất cả crew members dựa trên số booking active
     * - 0 booking → DANCE_CREW_AVAILABLE
     * - 1-2 booking → DANCE_CREW_BUSY
     * - >= 3 booking → DANCE_CREW_FULL
     * - DANCE_CREW_DEACTIVATED → Giữ nguyên (không tự động đổi)
     *
     * @return Số lượng crew members đã được cập nhật work status
     */
    int syncAllCrewMembersStatus();

    /**
     * Toggle activation status của crew member (ACTIVATED ↔ DEACTIVATED)
     * Khi kích hoạt, work status sẽ tự động cập nhật dựa trên số booking active
     *
     * @param crewId ID của crew member
     * @return CrewDanceGroupResponse với activation status và work status đã được cập nhật
     */
    CrewDanceGroupResponse toggleCrewActivation(Long crewId);

    ResponseData resubmitDancerApplication();
}
