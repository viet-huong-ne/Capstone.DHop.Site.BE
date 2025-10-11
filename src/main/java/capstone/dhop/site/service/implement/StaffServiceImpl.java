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
import capstone.dhop.site.service.interfaces.StaffService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "Staff Service")
public class StaffServiceImpl implements StaffService {

    private final DancerRepository dancerRepository;
    private final ChoreographyRepository choreographyRepository;
    private final StatusHelperService statusHelperService;

    private static final String REGEX_SORT_BY = "(\\w+?)(:)(.*)";

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<DancerResponse>> getAllPendingApprovalsDancers(int pageNo, int pageSize, String sortBy) {
        int pageIndex = Math.max(0, pageNo - 1);

        Pageable pageable = getPageable(pageSize, sortBy, pageIndex);

        Status status = statusHelperService.get(StatusEnum.DANCER_PENDING_APPROVAL);

        Page<DancerResponse> list = dancerRepository.findAllPendingApprovalDancers(status, pageable);

        return PageResponse.fromPage(pageNo, pageSize, list);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<ChoreographerResponse>> getAllPendingApprovalsChoreographers(
            int pageNo, int pageSize, String sortBy) {
        int pageIndex = Math.max(0, pageNo - 1);

        Pageable pageable = getPageable(pageSize, sortBy, pageIndex);

        Status status = statusHelperService.get(StatusEnum.CHOREOGRAPHER_PENDING_APPROVAL);

        Page<ChoreographerResponse> lists = choreographyRepository.findAllPendingChoreographer(status, pageable);

        return PageResponse.fromPage(pageNo, pageSize, lists);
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

    @NotNull
    private static Pageable getPageable(int pageSize, String sortBy, int pageIndex) {
        List<Sort.Order> orders = new ArrayList<>();

        if (StringUtils.hasLength(sortBy)) {
            Pattern pattern = Pattern.compile(REGEX_SORT_BY);

            Matcher matcher = pattern.matcher(sortBy);

            if (matcher.find()) {
                if (matcher.group(3).equalsIgnoreCase("ASC")) {
                    orders.add(new Sort.Order(Sort.Direction.ASC, matcher.group(1)));
                } else if (matcher.group(3).equalsIgnoreCase("DESC")) {
                    orders.add(new Sort.Order(Sort.Direction.DESC, matcher.group(1)));
                }
            }
        }
        return PageRequest.of(pageIndex, pageSize, Sort.by(orders));
    }
}
