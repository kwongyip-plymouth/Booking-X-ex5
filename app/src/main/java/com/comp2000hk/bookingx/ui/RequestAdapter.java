package com.comp2000hk.bookingx.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.data.Repository;
import com.comp2000hk.bookingx.databinding.ItemRequestBinding;
import com.comp2000hk.bookingx.model.RequestKind;
import com.comp2000hk.bookingx.model.RequestStatus;
import com.comp2000hk.bookingx.model.RoomRequest;
import com.comp2000hk.bookingx.model.Space;
import com.comp2000hk.bookingx.util.Dates;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.Holder> {
    public interface Listener {
        void onApprove(RoomRequest request);

        void onReject(RoomRequest request);

        void onViewBooking(RoomRequest request);
    }

    private final Listener listener;
    private final Set<String> expanded = new HashSet<>();
    private List<RoomRequest> requests = new ArrayList<>();

    RequestAdapter(Listener listener) {
        this.listener = listener;
    }

    void submit(List<RoomRequest> requests) {
        this.requests = requests;
        notifyDataSetChanged();
    }

    Set<String> expanded() {
        return expanded;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRequestBinding binding = ItemRequestBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new Holder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        RoomRequest request = requests.get(position);
        ItemRequestBinding row = holder.binding;
        Space space = Repository.get().space(request.spaceId);
        String spaceName = space == null ? "" : space.name;
        row.numberLine.setText(row.getRoot().getContext()
                .getString(R.string.request_number, request.number));
        row.kindLine.setText(request.kind == RequestKind.CANCELLATION
                ? R.string.cancellation_request
                : R.string.booking_request);
        row.statusBadge.setText(statusLabel(request.status));
        row.whenLine.setText(row.getRoot().getContext().getString(
                R.string.request_when,
                Dates.day(request.date),
                Dates.time(request.start),
                Dates.time(request.end),
                spaceName));
        row.hostLine.setText(row.getRoot().getContext()
                .getString(R.string.request_host, request.requesterName));
        row.topicLine.setText(request.topic);
        boolean hasDescription = request.description != null && !request.description.isEmpty();
        row.descriptionLine.setVisibility(hasDescription ? View.VISIBLE : View.GONE);
        row.descriptionLine.setText(request.description);
        boolean open = expanded.contains(request.number);
        row.descriptionLine.setMaxLines(open ? Integer.MAX_VALUE : 2);
        boolean longText = hasDescription && (request.description.length() > 80
                || request.description.indexOf('\n') >= 0);
        row.moreButton.setVisibility(longText ? View.VISIBLE : View.GONE);
        row.moreButton.setText(open ? R.string.view_less : R.string.view_more);
        row.moreButton.setOnClickListener(v -> {
            if (!expanded.add(request.number)) {
                expanded.remove(request.number);
            }
            notifyItemChanged(holder.getBindingAdapterPosition());
        });
        boolean pending = request.status == RequestStatus.PENDING;
        row.decisionRow.setVisibility(pending ? View.VISIBLE : View.GONE);
        row.approveButton.setOnClickListener(v -> listener.onApprove(request));
        row.rejectButton.setOnClickListener(v -> listener.onReject(request));
        boolean canView = request.bookingId != null
                && Repository.get().booking(request.bookingId) != null;
        row.viewBookingButton.setVisibility(canView && !pending ? View.VISIBLE : View.GONE);
        row.viewBookingButton.setOnClickListener(v -> listener.onViewBooking(request));
    }

    private static int statusLabel(RequestStatus status) {
        if (status == RequestStatus.APPROVED) {
            return R.string.approved;
        }
        if (status == RequestStatus.REJECTED) {
            return R.string.rejected;
        }
        return R.string.pending;
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {
        final ItemRequestBinding binding;

        Holder(ItemRequestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
