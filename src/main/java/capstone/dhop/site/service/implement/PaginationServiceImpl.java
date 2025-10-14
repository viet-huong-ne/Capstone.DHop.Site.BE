package capstone.dhop.site.service.implement;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.service.interfaces.PaginationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PaginationServiceImpl implements PaginationService {

    private static final String REGEX_SORT_BY = "^([a-zA-Z0-9_.]+)(,)?(ASC|DESC)?$";

    public <T> PageResponse<List<T>> getPaginatedResponse(
            int pageNo, int pageSize, String sortBy, PaginationQuery<T> query) {
        int pageIndex = Math.max(0, pageNo - 1);

        Pageable pageable = createPageable(pageSize, sortBy, pageIndex);

        Page<T> page = query.execute(pageable);

        return PageResponse.of(pageNo, pageSize, page);
    }

    private Pageable createPageable(int pageSize, String sortBy, int pageIndex) {
        List<Sort.Order> orders = new ArrayList<>();

        if (StringUtils.hasLength(sortBy)) {
            Pattern pattern = Pattern.compile(REGEX_SORT_BY);
            Matcher matcher = pattern.matcher(sortBy);

            if (matcher.find()) {
                String direction = matcher.group(3);
                if ("ASC".equalsIgnoreCase(direction)) {
                    orders.add(new Sort.Order(Sort.Direction.ASC, matcher.group(1)));
                } else if ("DESC".equalsIgnoreCase(direction)) {
                    orders.add(new Sort.Order(Sort.Direction.DESC, matcher.group(1)));
                }
            }
        }
        return PageRequest.of(pageIndex, pageSize, Sort.by(orders));
    }

    @FunctionalInterface
    public interface PaginationQuery<T> {
        Page<T> execute(Pageable pageable);
    }


}
