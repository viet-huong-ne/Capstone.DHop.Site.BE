package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.dto.PageResponse;
import capstone.dhop.site.service.implement.PaginationServiceImpl;

import java.util.List;

public interface PaginationService {
    <T> PageResponse<List<T>> getPaginatedResponse(
            int pageNo, int pageSize, String sortBy, PaginationServiceImpl.PaginationQuery<T> query);
}
