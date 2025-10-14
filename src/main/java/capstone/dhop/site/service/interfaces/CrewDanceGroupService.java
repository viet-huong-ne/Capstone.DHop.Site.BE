package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.request.dancer.CrewDanceGroupRequest;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import java.util.List;

public interface CrewDanceGroupService {
    List<CrewDanceGroupResponse> createDancerMembers(CrewDanceGroupRequest crewDanceGroupRequest);

    CrewDanceGroupResponse assignDancerMembersTasks(CrewDanceGroupRequest crewDanceGroupRequest, int bookingId);

    CrewDanceGroupResponse updateDancerMembers(CrewDanceGroupRequest crewDanceGroupRequest);

    Void disableDancerMembers(CrewDanceGroupRequest crewDanceGroupRequest);

    List<CrewDanceGroupResponse> getCrewMembers(Long dancerId);
}
