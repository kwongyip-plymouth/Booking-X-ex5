package com.comp2000hk.bookingx.model;

import java.time.LocalDate;
import java.time.LocalTime;

public final class Booking {
    public final String id;
    public final String spaceId;
    public final LocalDate date;
    public final LocalTime start;
    public final LocalTime end;
    public final String hostName;
    public final String hostEmail;
    public final String topic;
    public final String description;

    public Booking(
            String id,
            String spaceId,
            LocalDate date,
            LocalTime start,
            LocalTime end,
            String hostName,
            String hostEmail,
            String topic,
            String description
    ) {
        this.id = id;
        this.spaceId = spaceId;
        this.date = date;
        this.start = start;
        this.end = end;
        this.hostName = hostName;
        this.hostEmail = hostEmail;
        this.topic = topic;
        this.description = description == null ? "" : description;
    }
}

