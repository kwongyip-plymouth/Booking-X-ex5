package com.comp2000hk.bookingx.data;

import com.comp2000hk.bookingx.model.Booking;
import com.comp2000hk.bookingx.model.RequestKind;
import com.comp2000hk.bookingx.model.RequestStatus;
import com.comp2000hk.bookingx.model.RoomRequest;
import com.comp2000hk.bookingx.model.Space;
import com.comp2000hk.bookingx.util.Dates;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class DemoData {
    private DemoData() {
    }

    public static List<Space> spaces() {
        List<Space> spaces = new ArrayList<>();
        spaces.add(room("mr1", "Meeting Room 1", false, 8, "Whiteboard"));
        spaces.add(room("mr2", "Meeting Room 2", false, 8, "Whiteboard"));
        spaces.add(room("mr3", "Meeting Room 3", false, 6));
        spaces.add(room("mr4", "Meeting Room 4", false, 8));
        spaces.add(room("mr5", "Meeting Room 5", false, 4));
        spaces.add(room("sra", "Seminar Room A", true, 24, "Projector"));
        spaces.add(room("srb", "Seminar Room B", true, 20, "Projector"));
        return spaces;
    }

    public static List<Booking> bookings() {
        LocalDate today = Dates.DEMO_TODAY;
        List<Booking> bookings = new ArrayList<>();
        bookings.add(booking("b1", "mr1", today, 9, 0, 10, 30,
                "Charles", "Meeting with client", "Discuss the harbour site and next steps."));
        bookings.add(booking("b2", "mr1", today, 16, 0, 17, 0,
                "Sam", "Weekly planning", "Plan the week's tasks."));
        bookings.add(booking("b3", "mr4", today, 11, 0, 12, 30,
                "Michael", "Project review", "Review the milestone with the project team."));
        bookings.add(booking("b4", "mr5", today, 10, 0, 11, 0,
                "Chris", "Weekly catch-up", "Regular one-to-one."));
        bookings.add(booking("b5", "srb", LocalDate.of(2026, 12, 2), 15, 0, 16, 0,
                "Zoe", "Guest seminar", "External speaker. Projector required."));
        return bookings;
    }

    public static List<RoomRequest> requests() {
        LocalDate today = Dates.DEMO_TODAY;
        List<RoomRequest> requests = new ArrayList<>();
        requests.add(request(
                "20261121-0001", 1, today, RequestKind.BOOKING,
                "mr2", today, 14, 0, 15, 30,
                "Chris", "Client workshop", "Need the whiteboard",
                RequestStatus.PENDING, null));
        requests.add(request(
                "20261121-0002", 2, today, RequestKind.BOOKING,
                "mr4", today, 11, 30, 13, 0,
                "A. Wong", "Sprint planning", "Need the large table for the board.",
                RequestStatus.PENDING, null));
        requests.add(request(
                "20261118-0001", 1, LocalDate.of(2026, 11, 18), RequestKind.CANCELLATION,
                "srb", LocalDate.of(2026, 12, 2), 15, 0, 16, 0,
                "Zoe", "Guest seminar", "Guest cannot travel that afternoon.",
                RequestStatus.PENDING, "b5"));
        requests.add(request(
                "20261120-0001", 1, LocalDate.of(2026, 11, 20), RequestKind.BOOKING,
                "mr5", today, 10, 0, 11, 0,
                "Chris", "Weekly catch-up", "Regular one-to-one.",
                RequestStatus.APPROVED, "b4"));
        requests.add(request(
                "20261119-0001", 1, LocalDate.of(2026, 11, 19), RequestKind.BOOKING,
                "sra", LocalDate.of(2026, 11, 25), 13, 0, 14, 30,
                "Chris", "All-hands", "Moved online.",
                RequestStatus.REJECTED, null));
        return requests;
    }

    private static Space room(String id, String name, boolean seminar, int seats, String... amenities) {
        return new Space(id, name, seminar, seats, Arrays.asList(amenities));
    }

    private static Booking booking(
            String id, String spaceId, LocalDate date,
            int startHour, int startMinute, int endHour, int endMinute,
            String hostName, String topic, String description
    ) {
        return new Booking(
                id, spaceId, date,
                LocalTime.of(startHour, startMinute),
                LocalTime.of(endHour, endMinute),
                hostName, null, topic, description);
    }

    private static RoomRequest request(
            String number, int sequence, LocalDate filedOn, RequestKind kind,
            String spaceId, LocalDate date,
            int startHour, int startMinute, int endHour, int endMinute,
            String name, String topic, String description,
            RequestStatus status, String bookingId
    ) {
        return new RoomRequest(
                number, sequence, filedOn, kind, spaceId, date,
                LocalTime.of(startHour, startMinute),
                LocalTime.of(endHour, endMinute),
                name, null, topic, description, status, bookingId);
    }
}
