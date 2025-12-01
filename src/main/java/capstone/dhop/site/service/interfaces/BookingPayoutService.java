package capstone.dhop.site.service.interfaces;

import capstone.dhop.site.model.Booking;

public interface BookingPayoutService {

    void payDancerForBooking(Booking booking);

    void payChoreographerForBooking(Booking booking);
}


