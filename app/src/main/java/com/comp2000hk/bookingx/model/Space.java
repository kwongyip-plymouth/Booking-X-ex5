package com.comp2000hk.bookingx.model;

import java.util.Collections;
import java.util.List;

public final class Space {
    public final String id;
    public final String name;
    public final boolean seminar;
    public final int seats;
    public final List<String> amenities;

    public Space(String id, String name, boolean seminar, int seats, List<String> amenities) {
        this.id = id;
        this.name = name;
        this.seminar = seminar;
        this.seats = seats;
        this.amenities = Collections.unmodifiableList(amenities);
    }
}
