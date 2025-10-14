package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.ResponseData;
import capstone.dhop.site.dto.request.staff.StaffApprovalRequest;
import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.model.Choreography;
import capstone.dhop.site.model.Dancer;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.PaginationService;
import capstone.dhop.site.service.interfaces.StaffService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Staff Service")
public class StaffServiceImpl implements StaffService {

    private final DancerRepository dancerRepository;
    private final ChoreographyRepository choreographyRepository;
    private final StatusHelperService statusHelperService;
    private final PaginationService paginationService;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<DancerResponse>> getAllPendingApprovalsDancers(int pageNo, int pageSize, String sortBy) {

        Status status = statusHelperService.get(StatusEnum.DANCER_PENDING_APPROVAL);

        return paginationService.getPaginatedResponse(
                pageNo, pageSize, sortBy, pageable -> dancerRepository.findAllPendingApprovalDancers(status, pageable));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<ChoreographerResponse>> getAllPendingApprovalsChoreographers(
            int pageNo, int pageSize, String sortBy) {

        Status status = statusHelperService.get(StatusEnum.CHOREOGRAPHER_PENDING_APPROVAL);

        return paginationService.getPaginatedResponse(
                pageNo,
                pageSize,
                sortBy,
                pageable -> choreographyRepository.findAllPendingChoreographer(status, pageable));
    }

    @Override
    @Transactional
    public ResponseData staffApproveDancer(StaffApprovalRequest request) {
        Dancer dancer = dancerRepository
                .findById(request.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        Status status = statusHelperService.get(StatusEnum.DANCER_ACTIVE);

        dancer.setStatus(status);
        dancerRepository.save(dancer);

        return ResponseData.builder()
                .code(200)
                .message("Approval dancer successfully!!")
                .build();
    }

    @Override
    public ResponseData staffDenyDancer(StaffApprovalRequest request) {
        Dancer dancer = dancerRepository
                .findById(request.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.DANCER_NOT_FOUND));

        Status status = statusHelperService.get(StatusEnum.DANCER_DENY_APPROVAL);

        dancer.setStatus(status);
        dancerRepository.save(dancer);

        return ResponseData.builder()
                .code(200)
                .message("Deny approval dancer successfully!!")
                .build();
    }

    @Override
    public ResponseData staffDenyChoreographer(StaffApprovalRequest request) {
        Choreography choreography = choreographyRepository
                .findById(request.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        Status status = statusHelperService.get(StatusEnum.CHOREOGRAPHER_DENY_APPROVAL);

        choreography.setStatus(status);
        choreographyRepository.save(choreography);

        return ResponseData.builder()
                .code(200)
                .message("Approval choreography successfully!!")
                .build();
    }

    @Override
    @Transactional
    public ResponseData staffApproveChoreographer(StaffApprovalRequest request) {
        Choreography choreography = choreographyRepository
                .findById(request.getId())
                .orElseThrow(() -> new ApplicationException(ErrorConstant.CHOREOGRAPHER_NOT_FOUND));

        Status status = statusHelperService.get(StatusEnum.CHOREOGRAPHER_ACTIVE);

        choreography.setStatus(status);
        choreographyRepository.save(choreography);

        return ResponseData.builder()
                .code(200)
                .message("Approval choreography successfully!!")
                .build();
    }
}
