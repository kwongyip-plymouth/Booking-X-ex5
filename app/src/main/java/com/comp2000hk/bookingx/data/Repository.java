package com.comp2000hk.bookingx.data;

import com.comp2000hk.bookingx.model.Booking;
import com.comp2000hk.bookingx.model.RequestKind;
import com.comp2000hk.bookingx.model.RequestStatus;
import com.comp2000hk.bookingx.model.RoomRequest;
import com.comp2000hk.bookingx.model.Space;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Process-lifetime store. There is no database and no network.
 * A new process loads the sample day again.
 */
public final class Repository {
    private static Repository instance;

    private final List<Space> spaces;
    private final List<Booking> bookings = new ArrayList<>();
    private final List<RoomRequest> requests = new ArrayList<>();
    private int nextBookingSerial = 1;

    public Repository() {
        this.spaces = DemoData.spaces();
        for (Booking booking : DemoData.bookings()) {
            addBooking(booking);
        }
        this.requests.addAll(DemoData.requests());
    }

    public static Repository get() {
        if (instance == null) {
            instance = new Repository();
        }
        return instance;
    }

    public List<Space> spaces() {
        return Collections.unmodifiableList(spaces);
    }

    public Space space(String id) {
        if (id == null) {
            return null;
        }
        for (Space space : spaces) {
            if (space.id.equals(id)) {
                return space;
            }
        }
        return null;
    }

    public Space spaceByName(String name) {
        if (name == null) {
            return null;
        }
        String trimmed = name.trim();
        for (Space space : spaces) {
            if (space.name.equals(trimmed)) {
                return space;
            }
        }
        return null;
    }

    public Booking booking(String id) {
        if (id == null) {
            return null;
        }
        for (Booking booking : bookings) {
            if (booking.id.equals(id)) {
                return booking;
            }
        }
        return null;
    }

    public List<Booking> bookingsFor(String spaceId, LocalDate date) {
        List<Booking> found = new ArrayList<>();
        for (Booking booking : bookings) {
            if (booking.spaceId.equals(spaceId) && booking.date.equals(date)) {
                found.add(booking);
            }
        }
        found.sort(Comparator.comparing(booking -> booking.start));
        return found;
    }

    public Booking findOverlap(String spaceId, LocalDate date, LocalTime start, LocalTime end) {
        for (Booking booking : bookings) {
            if (!booking.spaceId.equals(spaceId) || !booking.date.equals(date)) {
                continue;
            }
            if (start.isBefore(booking.end) && booking.start.isBefore(end)) {
                return booking;
            }
        }
        return null;
    }

    public BookingResult createBooking(BookingDraft draft) {
        Booking conflict = findOverlap(draft.spaceId, draft.date, draft.start, draft.end);
        if (conflict != null) {
            return BookingResult.conflict(conflict);
        }
        Booking created = new Booking(
                "b" + nextBookingSerial,
                draft.spaceId,
                draft.date,
                draft.start,
                draft.end,
                draft.hostName,
                draft.hostEmail,
                draft.topic,
                draft.description
        );
        addBooking(created);
        return BookingResult.created(created);
    }

    public BookingResult confirmBookingRequest(String number, BookingDraft draft) {
        RoomRequest request = findRequest(number);
        if (request == null
                || request.kind != RequestKind.BOOKING
                || request.status != RequestStatus.PENDING) {
            return BookingResult.unavailable();
        }
        BookingResult result = createBooking(draft);
        if (result.ok()) {
            request.status = RequestStatus.APPROVED;
            request.bookingId = result.created.id;
        }
        return result;
    }

    public Booking cancelBooking(String id) {
        Booking removed = null;
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).id.equals(id)) {
                removed = bookings.remove(i);
                break;
            }
        }
        if (removed == null) {
            return null;
        }
        for (RoomRequest request : requests) {
            if (request.kind == RequestKind.CANCELLATION
                    && request.status == RequestStatus.PENDING
                    && id.equals(request.bookingId)) {
                request.status = RequestStatus.APPROVED;
            }
        }
        return removed;
    }

    public boolean approveCancellation(String number) {
        RoomRequest request = findRequest(number);
        if (request == null
                || request.kind != RequestKind.CANCELLATION
                || request.status != RequestStatus.PENDING) {
            return false;
        }
        request.status = RequestStatus.APPROVED;
        if (request.bookingId != null) {
            cancelBooking(request.bookingId);
        }
        return true;
    }

    public boolean reject(String number) {
        RoomRequest request = findRequest(number);
        if (request == null || request.status != RequestStatus.PENDING) {
            return false;
        }
        request.status = RequestStatus.REJECTED;
        return true;
    }

    public RoomRequest findRequest(String number) {
        for (RoomRequest request : requests) {
            if (request.number.equals(number)) {
                return request;
            }
        }
        return null;
    }

    public List<RoomRequest> requests(RequestStatus status, LocalDate date, boolean descending) {
        List<RoomRequest> found = new ArrayList<>();
        for (RoomRequest request : requests) {
            if (request.status != status) {
                continue;
            }
            if (date != null && !date.equals(request.date)) {
                continue;
            }
            found.add(request);
        }
        found.sort((left, right) -> {
            int byDay = left.filedOn.compareTo(right.filedOn);
            if (byDay == 0) {
                byDay = Integer.compare(left.sequence, right.sequence);
            }
            return descending ? -byDay : byDay;
        });
        return found;
    }

    public int pendingCount() {
        return requests(RequestStatus.PENDING, null, false).size();
    }

    private void addBooking(Booking booking) {
        bookings.add(booking);
        if (booking.id.startsWith("b")) {
            try {
                int serial = Integer.parseInt(booking.id.substring(1));
                nextBookingSerial = Math.max(nextBookingSerial, serial + 1);
            } catch (NumberFormatException ignored) {
                nextBookingSerial++;
            }
        }
    }
}
