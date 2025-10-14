package capstone.dhop.site.service.implement;

import capstone.dhop.site.constant.StatusConstant;
import capstone.dhop.site.dto.request.dancer.CrewDanceGroupRequest;
import capstone.dhop.site.dto.response.dancer.CrewDanceGroupResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.CrewDanceGroup;
import capstone.dhop.site.repository.CrewDanceGroupRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.CrewDanceGroupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Crew Dance Group Service")
public class CrewDanceGroupServiceImpl implements CrewDanceGroupService {

    private final DancerRepository dancerRepository;
    private final CrewDanceGroupRepository crewDanceGroupRepository;

    @Override
    public List<CrewDanceGroupResponse> createDancerMembers(CrewDanceGroupRequest crewDanceGroupRequest) {
        var dancer = dancerRepository.findByUserId(crewDanceGroupRequest.getDancerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));
        List<String> names = new ArrayList<>();
        if(crewDanceGroupRequest.getDancerNames() != null && !crewDanceGroupRequest.getDancerNames().isEmpty()) {
            names.addAll(crewDanceGroupRequest.getDancerNames());
        } else if(crewDanceGroupRequest.getDancerName() != null && !crewDanceGroupRequest.getDancerName().isBlank()) {
            names.add(crewDanceGroupRequest.getDancerName());
        } else {
            throw new ApplicationException(ErrorConstant.DANCER_MEMBER_NAME_NOT_EMPTY);
        }
        String defaultStatus = crewDanceGroupRequest.getDefaultStatus();
        if(crewDanceGroupRequest.getDefaultStatus() == null || crewDanceGroupRequest.getDefaultStatus().isBlank()){
            defaultStatus = StatusConstant.DancerGroup.DANCER_MEMBER_ACTIVE;
        }

        var existingNames = dancer.getCrewDanceGroups().stream()
                .map(CrewDanceGroup::getDancerName)
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(java.util.stream.Collectors.toSet());

        for (String rawName : names) {
            String name = rawName == null ? "" : rawName.trim();
            if (name.isEmpty()) continue;

            String key = name.toLowerCase();
            if (existingNames.contains(key)) {
                // already exists for this dancer, skip
                continue;
            }

            CrewDanceGroup member = CrewDanceGroup.builder()
                    .dancerName(name)
                    .dancerStatus(defaultStatus)
                    .build();

            dancer.addCrewMember(member);
            existingNames.add(key);
        }

        dancerRepository.save(dancer);
        return dancer.getCrewDanceGroups().stream()
                .map(m -> CrewDanceGroupResponse.builder()
                        .dancerName(m.getDancerName())
                        .dancerStatus(m.getDancerStatus())
                        .build())
                .toList();
    }

    @Override
    public List<CrewDanceGroupResponse> getCrewMembers(Long dancerId) {
        var dancer = dancerRepository.findByUserId(dancerId)
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        return dancer.getCrewDanceGroups().stream()
                .map(m -> CrewDanceGroupResponse.builder()
                        .dancerName(m.getDancerName())
                        .dancerStatus(m.getDancerStatus())
                        .build())
                .toList();
    }

    @Override
    public CrewDanceGroupResponse assignDancerMembersTasks(CrewDanceGroupRequest crewDanceGroupRequest, int bookingId) {
        return null;
    }

    @Override
    public CrewDanceGroupResponse updateDancerMembers(CrewDanceGroupRequest crewDanceGroupRequest) {
        var dancer = dancerRepository.findByUserId(crewDanceGroupRequest.getDancerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        var name = crewDanceGroupRequest.getDancerName();
        if (name == null || name.isBlank()) {
            throw new ApplicationException(ErrorConstant.DANCER_MEMBER_NAME_NOT_EMPTY);
        }

        var memberOpt = crewDanceGroupRepository.findByDancer_IdAndDancerNameIgnoreCase(dancer.getId(), name);
        var member = memberOpt.orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));

        String newStatus = crewDanceGroupRequest.getDefaultStatus();
        if (newStatus != null && !newStatus.isBlank()) {
            member.setDancerStatus(newStatus);
        }

        var saved = crewDanceGroupRepository.save(member);

        return CrewDanceGroupResponse.builder()
                .dancerName(saved.getDancerName())
                .dancerStatus(saved.getDancerStatus())
                .build();
    }

    @Override
    public Void disableDancerMembers(CrewDanceGroupRequest crewDanceGroupRequest) {
        var dancer = dancerRepository.findByUserId(crewDanceGroupRequest.getDancerId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        var name = crewDanceGroupRequest.getDancerName();
        if (name == null || name.isBlank()) {
            throw new ApplicationException(ErrorConstant.DANCER_MEMBER_NAME_NOT_EMPTY);
        }

        var memberOpt = crewDanceGroupRepository.findByDancer_IdAndDancerNameIgnoreCase(dancer.getId(), name);
        var member = memberOpt.orElseThrow(() -> new ApplicationException(ErrorConstant.STATUS_NOT_FOUND));

        member.setDancerStatus(StatusConstant.GeneralStatus.INACTIVE);
        crewDanceGroupRepository.save(member);
        return null;
    }
}
