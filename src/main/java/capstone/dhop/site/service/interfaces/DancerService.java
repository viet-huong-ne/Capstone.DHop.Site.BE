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

    ResponseData resubmitDancerApplication();
}
