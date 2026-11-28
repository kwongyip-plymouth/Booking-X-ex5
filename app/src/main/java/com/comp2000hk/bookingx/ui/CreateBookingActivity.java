package com.comp2000hk.bookingx.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.data.Accounts;
import com.comp2000hk.bookingx.data.BookingDraft;
import com.comp2000hk.bookingx.data.BookingResult;
import com.comp2000hk.bookingx.data.Repository;
import com.comp2000hk.bookingx.databinding.ContentCreateBookingBinding;
import com.comp2000hk.bookingx.model.Space;
import com.comp2000hk.bookingx.util.Dates;
import com.comp2000hk.bookingx.util.IntentExtras;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CreateBookingActivity extends ChromeActivity {
    private static final int TOPIC_LIMIT = 80;
    private static final int DESCRIPTION_LIMIT = 300;
    private static final String[] TIMES = buildTimes();

    private ContentCreateBookingBinding form;
    private String requestId;
    private LocalDate date = Dates.DEMO_TODAY;
    private LocalTime start;
    private LocalTime end;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!setUpChrome(R.string.create_booking, true, R.id.nav_create)) {
            return;
        }
        form = ContentCreateBookingBinding.inflate(getLayoutInflater(), host.content, true);
        wireSpaces();
        wireHostSuggestions();
        wirePickers();
        form.bookForGroup.setOnCheckedChangeListener((group, checkedId) ->
                showHost(checkedId == R.id.anotherRadio));
        watchCounter(form.topicInput, form.topicCount, TOPIC_LIMIT);
        watchCounter(form.descriptionInput, form.descriptionCount, DESCRIPTION_LIMIT);
        form.topicCount.setText(getString(R.string.counter, 0, TOPIC_LIMIT));
        form.descriptionCount.setText(getString(R.string.counter, 0, DESCRIPTION_LIMIT));
        form.confirmButton.setOnClickListener(v -> onConfirm());

        if (savedInstanceState == null) {
            applyIntent(getIntent());
        } else {
            requestId = savedInstanceState.getString(IntentExtras.REQUEST_ID);
            long epoch = savedInstanceState.getLong(IntentExtras.DATE, -1);
            date = epoch < 0 ? null : LocalDate.ofEpochDay(epoch);
            start = Dates.parseTime(savedInstanceState.getString(IntentExtras.START));
            end = Dates.parseTime(savedInstanceState.getString(IntentExtras.END));
            showBanner();
        }
        showHost(form.anotherRadio.isChecked());
        refreshAmenities();
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        showHost(form.anotherRadio.isChecked());
        refreshAmenities();
        form.topicCount.setText(getString(R.string.counter, text(form.topicInput).length(), TOPIC_LIMIT));
        form.descriptionCount.setText(getString(
                R.string.counter, text(form.descriptionInput).length(), DESCRIPTION_LIMIT));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(IntentExtras.REQUEST_ID, requestId);
        outState.putLong(IntentExtras.DATE, date == null ? -1 : date.toEpochDay());
        outState.putString(IntentExtras.START, start == null ? null : Dates.time(start));
        outState.putString(IntentExtras.END, end == null ? null : Dates.time(end));
    }

    private void applyIntent(Intent intent) {
        requestId = intent.getStringExtra(IntentExtras.REQUEST_ID);
        String spaceId = intent.getStringExtra(IntentExtras.SPACE_ID);
        if (spaceId != null) {
            Space space = Repository.get().space(spaceId);
            if (space != null) {
                form.spaceInput.setText(space.name, false);
            }
        }
        long epoch = intent.getLongExtra(IntentExtras.DATE, Dates.DEMO_TODAY.toEpochDay());
        date = LocalDate.ofEpochDay(epoch);
        form.dateInput.setText(Dates.day(date));
        String startText = intent.getStringExtra(IntentExtras.START);
        if (startText != null) {
            start = Dates.parseTime(startText);
            form.startInput.setText(startText);
        }
        String endText = intent.getStringExtra(IntentExtras.END);
        if (endText != null) {
            end = Dates.parseTime(endText);
            form.endInput.setText(endText);
        }
        String topic = intent.getStringExtra(IntentExtras.TOPIC);
        if (topic != null) {
            form.topicInput.setText(topic);
        }
        String description = intent.getStringExtra(IntentExtras.DESCRIPTION);
        if (description != null) {
            form.descriptionInput.setText(description);
        }
        String host = intent.getStringExtra(IntentExtras.HOST);
        if (host != null && !host.equalsIgnoreCase(Accounts.VINCENT.displayName)) {
            form.anotherRadio.setChecked(true);
            form.hostInput.setText(host);
        }
        showBanner();
        refreshAmenities();
    }

    private void showBanner() {
        if (requestId == null) {
            form.requestBanner.setVisibility(View.GONE);
            return;
        }
        form.requestBanner.setVisibility(View.VISIBLE);
        form.requestBanner.setText(getString(R.string.approving_request, requestId));
    }

    private void wireSpaces() {
        List<String> names = new ArrayList<>();
        for (Space space : Repository.get().spaces()) {
            names.add(space.name);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_list_item_1, names);
        form.spaceInput.setAdapter(adapter);
        form.spaceInput.setKeyListener(null);
        form.spaceInput.setOnClickListener(v -> form.spaceInput.showDropDown());
        form.spaceInput.setOnItemClickListener((parent, view, position, id) -> {
            form.spaceLayout.setError(null);
            refreshAmenities();
        });
    }

    private void wireHostSuggestions() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                getResources().getStringArray(R.array.host_suggestions));
        form.hostInput.setAdapter(adapter);
        form.hostInput.setThreshold(1);
    }

    private void wirePickers() {
        View.OnClickListener pickDate = v -> CalendarFilterDialog.show(
                this,
                date == null ? Dates.DEMO_TODAY : date,
                false,
                new CalendarFilterDialog.Callback() {
                    @Override
                    public void onDate(LocalDate chosen) {
                        date = chosen;
                        form.dateInput.setText(Dates.day(chosen));
                        form.dateLayout.setError(null);
                    }

                    @Override
                    public void onAllDates() {
                    }
                });
        form.dateInput.setOnClickListener(pickDate);
        form.dateLayout.setEndIconOnClickListener(pickDate);
        View.OnClickListener pickStart = v -> pickTime(true);
        View.OnClickListener pickEnd = v -> pickTime(false);
        form.startInput.setOnClickListener(pickStart);
        form.startLayout.setEndIconOnClickListener(pickStart);
        form.endInput.setOnClickListener(pickEnd);
        form.endLayout.setEndIconOnClickListener(pickEnd);
    }

    private void pickTime(boolean startField) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(startField ? R.string.start : R.string.end)
                .setItems(TIMES, (dialog, which) -> {
                    LocalTime chosen = Dates.parseTime(TIMES[which]);
                    if (startField) {
                        start = chosen;
                        form.startInput.setText(TIMES[which]);
                        form.startLayout.setError(null);
                    } else {
                        end = chosen;
                        form.endInput.setText(TIMES[which]);
                        form.endLayout.setError(null);
                    }
                })
                .setNegativeButton(R.string.close, null)
                .show();
    }

    private void showHost(boolean another) {
        form.hostLayout.setVisibility(another ? View.VISIBLE : View.GONE);
        if (!another) {
            form.hostLayout.setError(null);
        }
    }

    private void refreshAmenities() {
        form.amenities.removeAllViews();
        Space space = Repository.get().spaceByName(text(form.spaceInput));
        if (space == null) {
            return;
        }
        for (String amenity : space.amenities) {
            Chip chip = new Chip(this);
            chip.setText(amenity);
            chip.setClickable(false);
            chip.setCheckable(false);
            form.amenities.addView(chip);
        }
    }

    private void onConfirm() {
        form.spaceLayout.setError(null);
        form.dateLayout.setError(null);
        form.startLayout.setError(null);
        form.endLayout.setError(null);
        form.topicLayout.setError(null);
        form.hostLayout.setError(null);
        Space space = Repository.get().spaceByName(text(form.spaceInput));
        boolean valid = true;
        if (space == null) {
            form.spaceLayout.setError(getString(R.string.error_space));
            valid = false;
        }
        if (date == null) {
            form.dateLayout.setError(getString(R.string.error_date));
            valid = false;
        }
        if (start == null) {
            form.startLayout.setError(getString(R.string.error_start));
            valid = false;
        }
        if (end == null) {
            form.endLayout.setError(getString(R.string.error_end));
            valid = false;
        } else if (start != null && !end.isAfter(start)) {
            form.endLayout.setError(getString(R.string.error_end_after));
            valid = false;
        }
        String topic = text(form.topicInput);
        if (topic.isEmpty()) {
            form.topicLayout.setError(getString(R.string.error_topic));
            valid = false;
        }
        boolean another = form.anotherRadio.isChecked();
        String hostName = another ? text(form.hostInput) : Accounts.VINCENT.displayName;
        if (another && hostName.isEmpty()) {
            form.hostLayout.setError(getString(R.string.error_host));
            valid = false;
        }
        if (!valid || space == null || date == null || start == null || end == null) {
            return;
        }
        String summary = getString(
                R.string.confirm_summary,
                space.name,
                Dates.day(date),
                Dates.time(start),
                Dates.time(end),
                hostName,
                topic);
        String hostEmail = another ? null : Accounts.VINCENT.email;
        BookingDraft draft = new BookingDraft(
                space.id, date, start, end, hostName, hostEmail, topic, text(form.descriptionInput));
        Dialogs.confirm(
                this,
                getString(R.string.confirm_booking),
                summary,
                getString(R.string.close),
                getString(R.string.confirm_booking),
                false,
                () -> submit(draft));
    }

    private void submit(BookingDraft draft) {
        BookingResult result = requestId == null
                ? Repository.get().createBooking(draft)
                : Repository.get().confirmBookingRequest(requestId, draft);
        if (result.unavailable) {
            Toast.makeText(this, R.string.request_unavailable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (result.conflict != null) {
            Dialogs.overlap(this, result.conflict, requestId != null);
            return;
        }
        Toast.makeText(this, R.string.booking_confirmed, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void watchCounter(android.widget.TextView input, android.widget.TextView counter, int limit) {
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                counter.setText(getString(R.string.counter, s == null ? 0 : s.length(), limit));
            }
        });
    }

    private static String text(android.widget.TextView view) {
        return view.getText() == null ? "" : view.getText().toString().trim();
    }

    private static String[] buildTimes() {
        List<String> slots = new ArrayList<>();
        for (int minutes = 8 * 60; minutes <= 20 * 60; minutes += 30) {
            slots.add(String.format(Locale.UK, "%02d:%02d", minutes / 60, minutes % 60));
        }
        return slots.toArray(new String[0]);
    }
}
