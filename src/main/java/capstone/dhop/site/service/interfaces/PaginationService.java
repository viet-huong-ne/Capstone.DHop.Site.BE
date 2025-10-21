package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PaginationService {

    @FunctionalInterface
    interface PaginationQuery<T> {
        Page<T> execute(Pageable pageable);
    }

    <T> PageResponse<List<T>> getPaginatedResponse(
            int pageNo, int pageSize, String sortBy, PaginationQuery<T> query);
}
