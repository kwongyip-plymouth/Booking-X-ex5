package com.comp2000hk.bookingx.model;

import java.time.LocalDate;
import java.time.LocalTime;

public final class RoomRequest {
    public final String number;
    public final int sequence;
    public final LocalDate filedOn;
    public final RequestKind kind;
    public final String spaceId;
    public final LocalDate date;
    public final LocalTime start;
    public final LocalTime end;
    public final String requesterName;
    public final String requesterEmail;
    public final String topic;
    public final String description;
    public RequestStatus status;
    public String bookingId;

    public RoomRequest(
            String number,
            int sequence,
            LocalDate filedOn,
            RequestKind kind,
            String spaceId,
            LocalDate date,
            LocalTime start,
            LocalTime end,
            String requesterName,
            String requesterEmail,
            String topic,
            String description,
            RequestStatus status,
            String bookingId
    ) {
        this.number = number;
        this.sequence = sequence;
        this.filedOn = filedOn;
        this.kind = kind;
        this.spaceId = spaceId;
        this.date = date;
        this.start = start;
        this.end = end;
        this.requesterName = requesterName;
        this.requesterEmail = requesterEmail;
        this.topic = topic;
        this.description = description == null ? "" : description;
        this.status = status;
        this.bookingId = bookingId;
    }
}
/* Requesters are employees, who cannot log in in this demo */