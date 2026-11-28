package com.comp2000hk.bookingx.ui;

import android.view.View;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.databinding.ContentDetailBinding;
import com.google.android.material.chip.Chip;

import java.util.List;

public final class DetailBinder {
    private DetailBinder() {
    }

    public static void bind(
            ContentDetailBinding detail,
            String spaceName,
            boolean seminar,
            List<String> amenities,
            String dateText,
            String timeText,
            String host,
            String topic,
            String description,
            boolean released
    ) {
        detail.getRoot().setVisibility(View.VISIBLE);
        detail.statusBadge.setText(released ? R.string.released : R.string.booked);
        detail.statusBadge.setBackgroundResource(
                released ? R.drawable.bg_badge_vacant : R.drawable.bg_badge_booked);
        detail.typeBadge.setText(seminar ? R.string.seminar : R.string.meeting);
        detail.spaceLine.setText(detail.spaceLine.getContext().getString(R.string.field_space, spaceName));
        detail.dateLine.setText(detail.dateLine.getContext().getString(R.string.field_date, dateText));
        detail.timeLine.setText(detail.timeLine.getContext().getString(R.string.field_time, timeText));
        detail.hostLine.setText(detail.hostLine.getContext().getString(R.string.field_host, host));
        detail.topicLine.setText(detail.topicLine.getContext().getString(R.string.field_topic, topic));
        if (description == null || description.isEmpty()) {
            detail.descriptionLine.setVisibility(View.GONE);
        } else {
            detail.descriptionLine.setVisibility(View.VISIBLE);
            detail.descriptionLine.setText(detail.descriptionLine.getContext()
                    .getString(R.string.field_description, description));
        }
        detail.amenities.removeAllViews();
        if (amenities != null) {
            for (String amenity : amenities) {
                Chip chip = new Chip(detail.amenities.getContext());
                chip.setText(amenity);
                chip.setClickable(false);
                chip.setCheckable(false);
                detail.amenities.addView(chip);
            }
        }
        detail.releasedGroup.setVisibility(released ? View.VISIBLE : View.GONE);
        detail.cancelButton.setVisibility(released ? View.GONE : View.VISIBLE);
        detail.backButton.setVisibility(released ? View.VISIBLE : View.GONE);
    }
}
