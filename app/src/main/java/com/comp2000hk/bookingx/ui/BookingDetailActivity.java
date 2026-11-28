package com.comp2000hk.bookingx.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.data.Repository;
import com.comp2000hk.bookingx.databinding.ContentDetailBinding;
import com.comp2000hk.bookingx.model.Booking;
import com.comp2000hk.bookingx.model.Space;
import com.comp2000hk.bookingx.util.Dates;
import com.comp2000hk.bookingx.util.IntentExtras;

import java.util.Collections;

public class BookingDetailActivity extends ChromeActivity {
    private ContentDetailBinding detail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!setUpChrome(R.string.booking_detail, true, 0)) {
            return;
        }
        detail = ContentDetailBinding.inflate(getLayoutInflater(), host.content, true);
        Intent intent = getIntent();
        boolean released = intent.getBooleanExtra(IntentExtras.RELEASED, false);
        String bookingId = intent.getStringExtra(IntentExtras.BOOKING_ID);
        if (!released && bookingId != null) {
            Booking booking = Repository.get().booking(bookingId);
            if (booking != null) {
                showLive(booking);
                return;
            }
        }
        showReleasedFromExtras(intent);
    }

    private void showLive(Booking booking) {
        Space space = Repository.get().space(booking.spaceId);
        DetailBinder.bind(
                detail,
                space == null ? "" : space.name,
                space != null && space.seminar,
                space == null ? Collections.emptyList() : space.amenities,
                Dates.day(booking.date),
                getString(R.string.time_range, Dates.time(booking.start), Dates.time(booking.end)),
                booking.hostName,
                booking.topic,
                booking.description,
                false);
        detail.cancelButton.setOnClickListener(v -> Dialogs.confirm(
                this,
                getString(R.string.cancel_booking),
                getString(R.string.cancel_booking_message),
                getString(R.string.keep_booking),
                getString(R.string.cancel_booking),
                true,
                () -> {
                    Repository.get().cancelBooking(booking.id);
                    Toast.makeText(this, R.string.booking_cancelled, Toast.LENGTH_SHORT).show();
                    showSnapshot(
                            space == null ? "" : space.name,
                            space != null && space.seminar,
                            space == null ? Collections.emptyList() : space.amenities,
                            Dates.day(booking.date),
                            getString(R.string.time_range, Dates.time(booking.start), Dates.time(booking.end)),
                            booking.hostName,
                            booking.topic,
                            booking.description);
                }));
    }

    private void showReleasedFromExtras(Intent intent) {
        String spaceId = intent.getStringExtra(IntentExtras.SPACE_ID);
        Space space = Repository.get().space(spaceId);
        String spaceName = intent.getStringExtra(IntentExtras.SPACE);
        String start = intent.getStringExtra(IntentExtras.START);
        String end = intent.getStringExtra(IntentExtras.END);
        boolean seminar = intent.getBooleanExtra(IntentExtras.SEMINAR, space != null && space.seminar);
        showSnapshot(
                spaceName == null ? "" : spaceName,
                seminar,
                space == null ? Collections.emptyList() : space.amenities,
                safe(intent.getStringExtra(IntentExtras.DATE)),
                getString(R.string.time_range, safe(start), safe(end)),
                safe(intent.getStringExtra(IntentExtras.HOST)),
                safe(intent.getStringExtra(IntentExtras.TOPIC)),
                intent.getStringExtra(IntentExtras.DESCRIPTION));
    }

    private void showSnapshot(
            String spaceName,
            boolean seminar,
            java.util.List<String> amenities,
            String dateText,
            String timeText,
            String host,
            String topic,
            String description
    ) {
        DetailBinder.bind(
                detail,
                spaceName,
                seminar,
                amenities,
                dateText,
                timeText,
                host,
                topic,
                description,
                true);
        detail.backButton.setOnClickListener(v -> finish());
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
