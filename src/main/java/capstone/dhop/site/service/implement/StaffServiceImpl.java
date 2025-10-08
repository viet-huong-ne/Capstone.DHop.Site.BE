package capstone.dhop.site.service.implement;


import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import capstone.dhop.site.model.Status;
import capstone.dhop.site.model.enums.StatusEnum;
import capstone.dhop.site.repository.AreaRepository;
import capstone.dhop.site.repository.ChoreographyRepository;
import capstone.dhop.site.repository.DanceTypeRepository;
import capstone.dhop.site.repository.DancerRepository;
import capstone.dhop.site.service.interfaces.StaffService;
import capstone.dhop.site.service.interfaces.StatusHelperService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    private final AreaRepository areaRepository;
    private final DanceTypeRepository danceTypeRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<List<DancerResponse>> getAllPendingApprovalsDancers(int pageNo, int pageSize, String sortBy) {
        int pageIndex = Math.max(0, pageNo - 1);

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

        Status status = statusHelperService.get(StatusEnum.DANCER_PENDING_APPROVAL);

        Pageable pageable = PageRequest.of(pageIndex, pageSize, Sort.by(orders));


        Page<DancerResponse> pendingApprovalDancerList = dancerRepository.findAllPendingApprovalDancers(status, pageable);

        return PageResponse.<List<DancerResponse>>builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .totalPage(pendingApprovalDancerList.getTotalPages())
                .items(pendingApprovalDancerList.toList())
                .totalElements(pendingApprovalDancerList.getTotalElements())
                .build();
    }


}
