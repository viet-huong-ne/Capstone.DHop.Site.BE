package capstone.dhop.site.dto;

import capstone.dhop.site.dto.response.choreographer.ChoreographerResponse;
import capstone.dhop.site.dto.response.dancer.DancerResponse;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

@Getter
@Builder
public class PageResponse<T> {
    private int pageNo;
    private int pageSize;
    private int totalPage;
    private long totalElements;
    private T items;

    public static <T> PageResponse<List<T>> fromPage(int pageNo, int pageSize, Page<T> page) {
        return PageResponse.<List<T>>builder()
                .pageNo(pageNo)
                .pageSize(pageSize)
                .totalPage(page.getTotalPages())
                .totalElements(page.getTotalElements())
                .items(page.toList())
                .build();
    }

}
