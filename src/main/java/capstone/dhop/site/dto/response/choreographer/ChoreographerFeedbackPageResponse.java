package capstone.dhop.site.dto.response.choreographer;

import capstone.dhop.site.dto.response.booking.BookingFeedbackResponse;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ChoreographerFeedbackPageResponse {
    private int pageNo;
    private int pageSize;
    private int totalPage;
    private long totalElements;
    private Double avgRating;
    private List<BookingFeedbackResponse> items;
}

