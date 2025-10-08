package capstone.dhop.site.dto.request;

import capstone.dhop.site.model.Booking;
import capstone.dhop.site.model.ExtraService;
import capstone.dhop.site.model.Status;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

public class BookingExtraServiceRequest {
    private Integer quantity;
    private Long extraServiceId;
}
