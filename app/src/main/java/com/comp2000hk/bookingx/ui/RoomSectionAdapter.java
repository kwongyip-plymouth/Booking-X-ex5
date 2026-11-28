package com.comp2000hk.bookingx.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.databinding.ItemBookingCardBinding;
import com.comp2000hk.bookingx.databinding.ItemRoomSectionBinding;
import com.comp2000hk.bookingx.model.Booking;
import com.comp2000hk.bookingx.model.Space;
import com.comp2000hk.bookingx.util.Dates;

import java.util.ArrayList;
import java.util.List;

public class RoomSectionAdapter extends RecyclerView.Adapter<RoomSectionAdapter.Holder> {
    public interface Listener {
        void onToggle(String spaceId);

        void onAdd(String spaceId);

        void onView(Booking booking);

        void onCancel(Booking booking);
    }

    public static final class Section {
        public final Space space;
        public final List<Booking> bookings;
        public final boolean expanded;

        public Section(Space space, List<Booking> bookings, boolean expanded) {
            this.space = space;
            this.bookings = bookings;
            this.expanded = expanded;
        }
    }

    private final SpaceOverviewActivity activity;
    private final Listener listener;
    private List<Section> sections = new ArrayList<>();
    private String selectedId;

    RoomSectionAdapter(SpaceOverviewActivity activity, Listener listener) {
        this.activity = activity;
        this.listener = listener;
    }

    void setSelectedId(String selectedId) {
        this.selectedId = selectedId;
    }

    String selectedId() {
        return selectedId;
    }

    void submit(List<Section> sections) {
        this.sections = sections;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRoomSectionBinding binding = ItemRoomSectionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new Holder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Section section = sections.get(position);
        Space space = section.space;
        ItemRoomSectionBinding row = holder.binding;
        row.roomName.setText(space.name);
        String kind = space.seminar
                ? row.getRoot().getContext().getString(R.string.seminar)
                : row.getRoot().getContext().getString(R.string.meeting);
        row.roomMeta.setText(kind + " · " + row.getRoot().getContext()
                .getString(R.string.seats_count, space.seats));
        boolean vacant = section.bookings.isEmpty();
        row.statusBadge.setText(vacant ? R.string.vacant : R.string.booked);
        row.statusBadge.setBackgroundResource(
                vacant ? R.drawable.bg_badge_vacant : R.drawable.bg_badge_booked);
        row.expandButton.setRotation(section.expanded ? 0f : -90f);
        row.expandButton.setContentDescription(row.getRoot().getContext().getString(
                section.expanded ? R.string.collapse_room : R.string.expand_room, space.name));
        row.expandButton.setOnClickListener(v -> listener.onToggle(space.id));
        row.addButton.setContentDescription(row.getRoot().getContext()
                .getString(R.string.add_booking_for, space.name));
        row.addButton.setOnClickListener(v -> listener.onAdd(space.id));

        row.bookingList.removeAllViews();
        if (!section.expanded) {
            row.vacantLabel.setVisibility(View.GONE);
            row.bookingList.setVisibility(View.GONE);
            return;
        }
        row.bookingList.setVisibility(View.VISIBLE);
        if (vacant) {
            row.vacantLabel.setVisibility(View.VISIBLE);
            return;
        }
        row.vacantLabel.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(row.getRoot().getContext());
        for (Booking booking : section.bookings) {
            row.bookingList.addView(bookingCard(inflater, row.bookingList, booking));
        }
    }

    private View bookingCard(LayoutInflater inflater, ViewGroup parent, Booking booking) {
        ItemBookingCardBinding card = ItemBookingCardBinding.inflate(inflater, parent, false);
        card.slotLine.setText(card.getRoot().getContext().getString(
                R.string.slot_line,
                Dates.time(booking.start),
                Dates.time(booking.end),
                booking.hostName));
        card.topicLine.setText(booking.topic);
        card.overflowButton.setContentDescription(card.getRoot().getContext()
                .getString(R.string.booking_actions, booking.topic));
        tagForContextMenu(card.getRoot(), booking.id);
        tagForContextMenu(card.slotLine, booking.id);
        tagForContextMenu(card.topicLine, booking.id);
        card.getRoot().setOnClickListener(v -> listener.onView(booking));
        card.viewButton.setOnClickListener(v -> listener.onView(booking));
        card.cancelButton.setOnClickListener(v -> listener.onCancel(booking));
        card.overflowButton.setOnClickListener(v -> showPopup(v, booking));
        boolean selected = booking.id.equals(selectedId);
        card.getRoot().setStrokeColor(card.getRoot().getContext().getColor(
                selected ? R.color.primary : R.color.hairline));
        card.getRoot().setStrokeWidth(card.getRoot().getResources().getDimensionPixelSize(
                selected ? R.dimen.selected_stroke : R.dimen.card_stroke));
        card.getRoot().setCardBackgroundColor(card.getRoot().getContext().getColor(
                selected ? R.color.primary_light : R.color.page_background));
        return card.getRoot();
    }

    private void tagForContextMenu(View view, String bookingId) {
        view.setTag(bookingId);
        activity.registerForContextMenu(view);
    }

    private void showPopup(View anchor, Booking booking) {
        PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_booking_popup, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_view_booking) {
                listener.onView(booking);
                return true;
            }
            if (item.getItemId() == R.id.menu_cancel_booking) {
                listener.onCancel(booking);
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    public int getItemCount() {
        return sections.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemRoomSectionBinding binding;

        Holder(ItemRoomSectionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
