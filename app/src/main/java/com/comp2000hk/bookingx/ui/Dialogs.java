package com.comp2000hk.bookingx.ui;

import android.app.Activity;
import android.content.DialogInterface;

import androidx.appcompat.app.AlertDialog;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.data.Repository;
import com.comp2000hk.bookingx.model.Booking;
import com.comp2000hk.bookingx.model.Space;
import com.comp2000hk.bookingx.util.Dates;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class Dialogs {
    public interface Action {
        void run();
    }

    private Dialogs() {
    }

    public static void confirm(
            Activity activity,
            String title,
            String message,
            String negative,
            String positive,
            boolean destructive,
            Action onPositive
    ) {
        if (activity.isFinishing()) {
            return;
        }
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(negative, null)
                .setPositiveButton(positive, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        onPositive.run();
                    }
                });
        if (destructive) {
            builder.setIcon(R.drawable.ic_warning);
        }
        AlertDialog dialog = builder.create();
        if (destructive) {
            dialog.setOnShowListener(shown -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setTextColor(activity.getColor(R.color.destructive)));
        }
        dialog.show();
    }

    public static void overlap(Activity activity, Booking conflict, boolean requestStaysPending) {
        Space space = Repository.get().space(conflict.spaceId);
        String message = activity.getString(
                R.string.overlap_message,
                space == null ? "" : space.name,
                Dates.day(conflict.date),
                Dates.time(conflict.start),
                Dates.time(conflict.end),
                conflict.topic);
        if (requestStaysPending) {
            message = message + "\n\n" + activity.getString(R.string.overlap_pending);
        }
        new MaterialAlertDialogBuilder(activity)
                .setIcon(R.drawable.ic_warning)
                .setTitle(R.string.overlap_title)
                .setMessage(message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }
}
