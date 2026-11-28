package com.comp2000hk.bookingx.ui;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.core.view.GravityCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.slidingpanelayout.widget.SlidingPaneLayout;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.data.Repository;
import com.comp2000hk.bookingx.databinding.ContentDetailBinding;
import com.comp2000hk.bookingx.databinding.ContentOverviewBinding;
import com.comp2000hk.bookingx.model.Booking;
import com.comp2000hk.bookingx.model.Space;
import com.comp2000hk.bookingx.util.Dates;
import com.comp2000hk.bookingx.util.IntentExtras;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SpaceOverviewActivity extends ChromeActivity implements RoomSectionAdapter.Listener {
    private static final String STATE_DATE = "date";
    private static final String STATE_MEETING = "meeting";
    private static final String STATE_SEMINAR = "seminar";
    private static final String STATE_COLLAPSED = "collapsed";
    private static final String STATE_SELECTED = "selected";

    private ContentOverviewBinding content;
    private RoomSectionAdapter adapter;
    private LocalDate selectedDate = Dates.DEMO_TODAY;
    private boolean showMeeting = true;
    private boolean showSeminar = true;
    private final List<String> collapsed = new ArrayList<>();
    private String selectedBookingId;
    private String contextBookingId;

    private final OnBackPressedCallback detailBack = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
            if (host != null && host.drawer.isDrawerOpen(GravityCompat.START)) {
                host.drawer.closeDrawer(GravityCompat.START);
                return;
            }
            clearSelection();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!setUpChrome(R.string.space_overview, false, R.id.nav_overview)) {
            return;
        }
        getIntent().getStringExtra(IntentExtras.USERNAME);

        content = ContentOverviewBinding.inflate(getLayoutInflater(), host.content, true);
        if (savedInstanceState != null) {
            selectedDate = LocalDate.ofEpochDay(savedInstanceState.getLong(STATE_DATE));
            showMeeting = savedInstanceState.getBoolean(STATE_MEETING, true);
            showSeminar = savedInstanceState.getBoolean(STATE_SEMINAR, true);
            String[] folded = savedInstanceState.getStringArray(STATE_COLLAPSED);
            if (folded != null) {
                for (String id : folded) {
                    collapsed.add(id);
                }
            }
            selectedBookingId = savedInstanceState.getString(STATE_SELECTED);
        }
        adapter = new RoomSectionAdapter(this, this);
        content.list.setLayoutManager(new GridLayoutManager(this, spanCount()));
        content.list.setAdapter(adapter);
        content.dateFilter.setOnClickListener(v -> CalendarFilterDialog.show(
                this,
                selectedDate,
                false,
                new CalendarFilterDialog.Callback() {
                    @Override
                    public void onDate(LocalDate date) {
                        selectedDate = date;
                        reload();
                    }

                    @Override
                    public void onAllDates() {
                    }
                }));
        content.spaceFilter.setOnClickListener(v -> SpaceTypeDialog.show(
                this,
                showMeeting,
                showSeminar,
                (meeting, seminar) -> {
                    showMeeting = meeting;
                    showSeminar = seminar;
                    reload();
                }));
        content.slidingPane.setLockMode(SlidingPaneLayout.LOCK_MODE_LOCKED);
        detailBack.setEnabled(selectedBookingId != null);
        getOnBackPressedDispatcher().addCallback(this, detailBack);
        content.slidingPane.addOnLayoutChangeListener(
                (v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                    if (right - left != oldRight - oldLeft) {
                        v.post(this::onPaneWidthChanged);
                    }
                });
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
        outState.putLong(STATE_DATE, selectedDate.toEpochDay());
        outState.putBoolean(STATE_MEETING, showMeeting);
        outState.putBoolean(STATE_SEMINAR, showSeminar);
        outState.putStringArray(STATE_COLLAPSED, collapsed.toArray(new String[0]));
        outState.putString(STATE_SELECTED, selectedBookingId);
    }

    private void onPaneWidthChanged() {
        GridLayoutManager manager = (GridLayoutManager) content.list.getLayoutManager();
        if (manager != null && manager.getSpanCount() != spanCount()) {
            manager.setSpanCount(spanCount());
        }
        presentSelection();
    }

    private void reload() {
        content.dateHeading.setText(Dates.heading(selectedDate));
        content.dateFilter.setText(selectedDate.equals(Dates.DEMO_TODAY)
                ? getString(R.string.today)
                : Dates.day(selectedDate));
        List<RoomSectionAdapter.Section> sections = new ArrayList<>();
        for (Space space : Repository.get().spaces()) {
            if (space.seminar && !showSeminar) {
                continue;
            }
            if (!space.seminar && !showMeeting) {
                continue;
            }
            sections.add(new RoomSectionAdapter.Section(
                    space,
                    Repository.get().bookingsFor(space.id, selectedDate),
                    !collapsed.contains(space.id)));
        }
        adapter.setSelectedId(highlightId());
        adapter.submit(sections);
        content.empty.setVisibility(sections.isEmpty() ? View.VISIBLE : View.GONE);
        content.slidingPane.post(this::presentSelection);
    }

    private int spanCount() {
        Configuration configuration = getResources().getConfiguration();
        if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                || configuration.smallestScreenWidthDp >= 600) {
            return 2;
        }
        return 1;
    }

    private Booking selectedBooking() {
        if (selectedBookingId == null) {
            return null;
        }
        Booking booking = Repository.get().booking(selectedBookingId);
        if (booking == null || !booking.date.equals(selectedDate)) {
            return null;
        }
        Space space = Repository.get().space(booking.spaceId);
        if (space == null) {
            return null;
        }
        if (space.seminar && !showSeminar) {
            return null;
        }
        if (!space.seminar && !showMeeting) {
            return null;
        }
        return booking;
    }

    private String highlightId() {
        if (content.slidingPane.getWidth() == 0 || content.slidingPane.isSlideable()) {
            return null;
        }
        Booking booking = selectedBooking();
        return booking == null ? null : booking.id;
    }

    private void presentSelection() {
        if (content == null || content.slidingPane.getWidth() == 0) {
            return;
        }
        Booking booking = selectedBooking();
        if (booking == null) {
            selectedBookingId = null;
        }
        bindDetail(booking);
        if (booking != null) {
            content.slidingPane.open();
        } else {
            content.slidingPane.close();
        }
        boolean stacked = booking != null && content.slidingPane.isSlideable();
        syncChrome(booking != null, stacked);
        String highlight = booking != null && !stacked ? booking.id : null;
        if (highlight == null ? adapter.selectedId() != null : !highlight.equals(adapter.selectedId())) {
            adapter.setSelectedId(highlight);
            adapter.notifyDataSetChanged();
        }
    }

    private void syncChrome(boolean detailVisible, boolean stacked) {
        host.toolbarTitle.setText(stacked ? R.string.booking_detail : R.string.space_overview);
        content.detailHeading.setVisibility(detailVisible && !stacked ? View.VISIBLE : View.GONE);
        detailBack.setEnabled(detailVisible);
        if (detailVisible) {
            showBackNavigation(v -> clearSelection());
        } else {
            showDrawerNavigation();
        }
    }

    private void clearSelection() {
        selectedBookingId = null;
        presentSelection();
    }

    private void bindDetail(Booking booking) {
        ContentDetailBinding detail = content.detailContent;
        if (booking == null) {
            detail.getRoot().setVisibility(View.GONE);
            content.detailEmpty.setVisibility(View.VISIBLE);
            return;
        }
        content.detailEmpty.setVisibility(View.GONE);
        Space space = Repository.get().space(booking.spaceId);
        DetailBinder.bind(
                detail,
                space == null ? "" : space.name,
                space != null && space.seminar,
                space == null ? null : space.amenities,
                Dates.day(booking.date),
                getString(R.string.time_range, Dates.time(booking.start), Dates.time(booking.end)),
                booking.hostName,
                booking.topic,
                booking.description,
                false);
        detail.cancelButton.setOnClickListener(v -> {
            Booking current = Repository.get().booking(booking.id);
            if (current == null) {
                selectedBookingId = null;
                reload();
                return;
            }
            confirmCancel(current);
        });
    }

    private void confirmCancel(Booking booking) {
        Dialogs.confirm(
                this,
                getString(R.string.cancel_booking),
                getString(R.string.cancel_booking_message),
                getString(R.string.keep_booking),
                getString(R.string.cancel_booking),
                true,
                () -> {
                    Repository.get().cancelBooking(booking.id);
                    if (booking.id.equals(selectedBookingId)) {
                        selectedBookingId = null;
                    }
                    startActivity(releasedIntent(booking));
                    presentSelection();
                });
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
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        Object tag = v.getTag();
        if (!(tag instanceof String)) {
            return;
        }
        contextBookingId = (String) tag;
        getMenuInflater().inflate(R.menu.menu_booking_context, menu);
        Booking booking = Repository.get().booking(contextBookingId);
        if (booking != null) {
            menu.setHeaderTitle(booking.topic);
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        Booking booking = Repository.get().booking(contextBookingId);
        if (booking == null) {
            return super.onContextItemSelected(item);
        }
        if (item.getItemId() == R.id.menu_view_booking) {
            onView(booking);
            return true;
        }
        if (item.getItemId() == R.id.menu_cancel_booking) {
            onCancel(booking);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onToggle(String spaceId) {
        if (!collapsed.remove(spaceId)) {
            collapsed.add(spaceId);
        }
        reload();
    }

    @Override
    public void onAdd(String spaceId) {
        Space space = Repository.get().space(spaceId);
        Intent intent = new Intent(this, CreateBookingActivity.class);
        intent.putExtra(IntentExtras.SPACE_ID, spaceId);
        intent.putExtra(IntentExtras.SPACE, space == null ? "" : space.name);
        intent.putExtra(IntentExtras.DATE, selectedDate.toEpochDay());
        startActivity(intent);
    }

    @Override
    public void onView(Booking booking) {
        selectedBookingId = booking.id;
        presentSelection();
    }

    @Override
    public void onCancel(Booking booking) {
        confirmCancel(booking);
    }
}
