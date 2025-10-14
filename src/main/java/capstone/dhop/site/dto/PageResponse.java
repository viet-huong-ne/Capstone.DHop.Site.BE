package capstone.dhop.site.dto;

import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Builder
public class PageResponse<T> {
    private int pageNo;
    private int pageSize;
    private int totalPage;
    private long totalElements;
    private T items;

    public static <T> PageResponse<List<T>> of(
            int pageNo,
            int pageSize,
            Page<T> page) {
        return PageResponse.<List<T>>builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .totalPage(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .items(page.toList())
                .build();
    }
}
