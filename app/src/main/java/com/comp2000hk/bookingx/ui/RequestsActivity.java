package com.comp2000hk.bookingx.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.data.Repository;
import com.comp2000hk.bookingx.databinding.ContentRequestsBinding;
import com.comp2000hk.bookingx.model.Booking;
import com.comp2000hk.bookingx.model.RequestKind;
import com.comp2000hk.bookingx.model.RequestStatus;
import com.comp2000hk.bookingx.model.RoomRequest;
import com.comp2000hk.bookingx.model.Space;
import com.comp2000hk.bookingx.util.Dates;
import com.comp2000hk.bookingx.util.IntentExtras;

import java.time.LocalDate;
import java.util.List;

public class RequestsActivity extends ChromeActivity implements RequestAdapter.Listener {
    private static final String STATE_STATUS = "status";
    private static final String STATE_DESCENDING = "descending";
    private static final String STATE_DATE = "filterDate";

    private ContentRequestsBinding content;
    private RequestAdapter adapter;
    private RequestStatus status = RequestStatus.PENDING;
    private boolean descending = true;
    private LocalDate filterDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!setUpChrome(R.string.requests, false, R.id.nav_requests)) {
            return;
        }
        getIntent().getStringExtra(IntentExtras.USERNAME);
        content = ContentRequestsBinding.inflate(getLayoutInflater(), host.content, true);
        if (savedInstanceState != null) {
            status = RequestStatus.valueOf(savedInstanceState.getString(STATE_STATUS, RequestStatus.PENDING.name()));
            descending = savedInstanceState.getBoolean(STATE_DESCENDING, true);
            long epoch = savedInstanceState.getLong(STATE_DATE, -1);
            filterDate = epoch < 0 ? null : LocalDate.ofEpochDay(epoch);
            checkStatusChip();
        }
        adapter = new RequestAdapter(this);
        content.list.setLayoutManager(new LinearLayoutManager(this));
        content.list.setAdapter(adapter);
        content.statusChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int id = content.statusChips.getCheckedChipId();
            if (id == R.id.chipApproved) {
                status = RequestStatus.APPROVED;
            } else if (id == R.id.chipRejected) {
                status = RequestStatus.REJECTED;
            } else {
                status = RequestStatus.PENDING;
            }
            reload();
        });
        content.sortButton.setOnClickListener(v -> {
            descending = !descending;
            reload();
        });
        content.dateFilter.setOnClickListener(v -> CalendarFilterDialog.show(
                this,
                filterDate == null ? Dates.DEMO_TODAY : filterDate,
                true,
                new CalendarFilterDialog.Callback() {
                    @Override
                    public void onDate(LocalDate date) {
                        filterDate = date;
                        reload();
                    }

                    @Override
                    public void onAllDates() {
                        filterDate = null;
                        reload();
                    }
                }));
        reload();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (content != null) {
            reload();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_STATUS, status.name());
        outState.putBoolean(STATE_DESCENDING, descending);
        outState.putLong(STATE_DATE, filterDate == null ? -1 : filterDate.toEpochDay());
    }

    private void checkStatusChip() {
        int id = R.id.chipPending;
        if (status == RequestStatus.APPROVED) {
            id = R.id.chipApproved;
        } else if (status == RequestStatus.REJECTED) {
            id = R.id.chipRejected;
        }
        content.statusChips.check(id);
    }

    private void reload() {
        content.sortButton.setText(descending ? R.string.sort_desc : R.string.sort_asc);
        content.dateFilter.setText(filterDate == null
                ? getString(R.string.all_dates)
                : Dates.day(filterDate));
        List<RoomRequest> rows = Repository.get().requests(status, filterDate, descending);
        adapter.submit(rows);
        content.empty.setVisibility(rows.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
        if (status == RequestStatus.APPROVED) {
            content.empty.setText(R.string.no_approved);
        } else if (status == RequestStatus.REJECTED) {
            content.empty.setText(R.string.no_rejected);
        } else {
            content.empty.setText(R.string.no_pending);
        }
    }

    @Override
    public void onApprove(RoomRequest request) {
        RoomRequest current = Repository.get().findRequest(request.number);
        if (current == null || current.status != RequestStatus.PENDING) {
            Toast.makeText(this, R.string.request_unavailable, Toast.LENGTH_SHORT).show();
            reload();
            return;
        }
        if (current.kind == RequestKind.CANCELLATION) {
            approveCancellation(current);
            return;
        }
        Space space = Repository.get().space(current.spaceId);
        String spaceName = space == null ? "" : space.name;
        String message = getString(R.string.approval_for, current.requesterName)
                + "\n" + spaceName
                + "\n" + Dates.day(current.date)
                + "  " + Dates.time(current.start) + "–" + Dates.time(current.end)
                + "\n" + current.topic;
        Dialogs.confirm(
                this,
                getString(R.string.approval_title),
                message,
                getString(R.string.keep_pending),
                getString(R.string.create_booking),
                false,
                () -> openCreate(current, spaceName));
    }

    private void approveCancellation(RoomRequest request) {
        Dialogs.confirm(
                this,
                getString(R.string.approve_cancellation),
                getString(R.string.approve_cancel_message),
                getString(R.string.keep_pending),
                getString(R.string.approve_cancellation),
                true,
                () -> {
                    Booking booking = Repository.get().booking(request.bookingId);
                    if (!Repository.get().approveCancellation(request.number)) {
                        Toast.makeText(this, R.string.request_unavailable, Toast.LENGTH_SHORT).show();
                        reload();
                        return;
                    }
                    Toast.makeText(this, R.string.cancellation_approved, Toast.LENGTH_SHORT).show();
                    if (booking != null) {
                        startActivity(releasedIntent(booking));
                    }
                    reload();
                });
    }

    private void openCreate(RoomRequest request, String spaceName) {
        Intent intent = new Intent(this, CreateBookingActivity.class);
        intent.putExtra(IntentExtras.REQUEST_ID, request.number);
        intent.putExtra(IntentExtras.SPACE_ID, request.spaceId);
        intent.putExtra(IntentExtras.SPACE, spaceName);
        intent.putExtra(IntentExtras.DATE, request.date.toEpochDay());
        intent.putExtra(IntentExtras.START, Dates.time(request.start));
        intent.putExtra(IntentExtras.END, Dates.time(request.end));
        intent.putExtra(IntentExtras.TOPIC, request.topic);
        intent.putExtra(IntentExtras.HOST, request.requesterName);
        String description = "#" + request.number;
        if (request.description != null && !request.description.isEmpty()) {
            description = description + "\n" + request.description;
        }
        intent.putExtra(IntentExtras.DESCRIPTION, description);
        startActivity(intent);
    }

    private Intent releasedIntent(Booking booking) {
        Space space = Repository.get().space(booking.spaceId);
        Intent intent = new Intent(this, BookingDetailActivity.class);
        intent.putExtra(IntentExtras.RELEASED, true);
        intent.putExtra(IntentExtras.BOOKING_ID, booking.id);
        intent.putExtra(IntentExtras.SPACE_ID, booking.spaceId);
        intent.putExtra(IntentExtras.SPACE, space == null ? "" : space.name);
        intent.putExtra(IntentExtras.DATE, Dates.day(booking.date));
        intent.putExtra(IntentExtras.START, Dates.time(booking.start));
        intent.putExtra(IntentExtras.END, Dates.time(booking.end));
        intent.putExtra(IntentExtras.HOST, booking.hostName);
        intent.putExtra(IntentExtras.TOPIC, booking.topic);
        intent.putExtra(IntentExtras.DESCRIPTION, booking.description);
        intent.putExtra(IntentExtras.SEMINAR, space != null && space.seminar);
        return intent;
    }

    @Override
    public void onReject(RoomRequest request) {
        Dialogs.confirm(
                this,
                getString(R.string.reject),
                getString(R.string.reject_message),
                getString(R.string.keep_pending),
                getString(R.string.reject),
                false,
                () -> Dialogs.confirm(
                        this,
                        getString(R.string.reject),
                        getString(R.string.confirm_reject_message),
                        getString(R.string.keep_pending),
                        getString(R.string.reject),
                        true,
                        () -> {
                            if (Repository.get().reject(request.number)) {
                                Toast.makeText(this, R.string.request_rejected, Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(this, R.string.request_unavailable, Toast.LENGTH_SHORT).show();
                            }
                            reload();
                        }));
    }

    @Override
    public void onViewBooking(RoomRequest request) {
        Booking booking = Repository.get().booking(request.bookingId);
        if (booking == null) {
            reload();
            return;
        }
        Space space = Repository.get().space(booking.spaceId);
        Intent intent = new Intent(this, BookingDetailActivity.class);
        intent.putExtra(IntentExtras.BOOKING_ID, booking.id);
        intent.putExtra(IntentExtras.SPACE_ID, booking.spaceId);
        intent.putExtra(IntentExtras.SPACE, space == null ? "" : space.name);
        intent.putExtra(IntentExtras.DATE, Dates.day(booking.date));
        intent.putExtra(IntentExtras.START, Dates.time(booking.start));
        intent.putExtra(IntentExtras.END, Dates.time(booking.end));
        intent.putExtra(IntentExtras.HOST, booking.hostName);
        intent.putExtra(IntentExtras.TOPIC, booking.topic);
        intent.putExtra(IntentExtras.DESCRIPTION, booking.description);
        intent.putExtra(IntentExtras.SEMINAR, space != null && space.seminar);
        startActivity(intent);
    }
}
