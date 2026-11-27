package com.comp2000hk.bookingx.data;

import com.comp2000hk.bookingx.model.Booking;

public final class BookingResult {
    public final Booking created;
    public final Booking conflict;
    public final boolean unavailable;

    private BookingResult(Booking created, Booking conflict, boolean unavailable) {
        this.created = created;
        this.conflict = conflict;
        this.unavailable = unavailable;
    }

    public static BookingResult created(Booking created) {
        return new BookingResult(created, null, false);
    }

    public static BookingResult conflict(Booking conflict) {
        return new BookingResult(null, conflict, false);
    }

    public static BookingResult unavailable() {
        return new BookingResult(null, null, true);
    }

    public boolean ok() {
        return created != null;
    }
}
