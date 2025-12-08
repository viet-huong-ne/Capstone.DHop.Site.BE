package capstone.dhop.site.dto.response.booking;

import capstone.dhop.site.model.Booking;
import capstone.dhop.site.util.DateTimeUtils;
import lombok.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DancerBookingScheduleResponse {
    private Long bookingId;
    private String dancerName;
    private String address;
    private String bookingDate; // Ngày đặt đơn (thời gian tạo booking)
    private String startTime; // Thời gian bắt đầu
    private String endTime; // Thời gian kết thúc
    private String statusCode;
    private String statusName;
    private String detail;

    public static List<DancerBookingScheduleResponse> fromBookings(List<Booking> bookings) {
        // Sắp xếp bookings theo startTime trước khi convert (từ sớm nhất đến muộn nhất)
        List<Booking> sortedBookings = bookings.stream()
                .sorted(Comparator.comparing(Booking::getStartTime))
                .collect(Collectors.toList());
        
        List<DancerBookingScheduleResponse> responses = new ArrayList<>();
        for (Booking booking : sortedBookings) {
            responses.add(DancerBookingScheduleResponse.builder()
                    .bookingId(booking.getId())
                    .dancerName(booking.getDancer() != null 
                            ? booking.getDancer().getDanceCrewName() 
                            : null)
                    .address(booking.getAddress())
                    .bookingDate(DateTimeUtils.format(booking.getBookingDate()))
                    .startTime(DateTimeUtils.format(booking.getStartTime()))
                    .endTime(DateTimeUtils.format(booking.getEndTime()))
                    .statusCode(booking.getStatus() != null 
                            ? booking.getStatus().getStatusName() 
                            : null)
                    .statusName(booking.getStatus() != null 
                            ? booking.getStatus().getDescription() 
                            : null)
                    .detail(booking.getDetail())
                    .build());
        }
        return responses;
    }
}

