package com.comp2000hk.bookingx.ui;

import android.app.Activity;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;

import com.comp2000hk.bookingx.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class SpaceTypeDialog {
    public interface Callback {
        void onApply(boolean meeting, boolean seminar);
    }

    private SpaceTypeDialog() {
    }

    public static void show(Activity activity, boolean meeting, boolean seminar, Callback callback) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * activity.getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad / 2, pad, 0);

        CheckBox all = new CheckBox(activity);
        all.setText(R.string.select_all);
        CheckBox meetings = new CheckBox(activity);
        meetings.setText(R.string.meeting_rooms);
        CheckBox seminars = new CheckBox(activity);
        seminars.setText(R.string.seminar_rooms);
        meetings.setChecked(meeting);
        seminars.setChecked(seminar);
        all.setChecked(meeting && seminar);

        final boolean[] guard = new boolean[]{false};
        all.setOnCheckedChangeListener((button, checked) -> {
            if (guard[0]) {
                return;
            }
            guard[0] = true;
            meetings.setChecked(checked);
            seminars.setChecked(checked);
            guard[0] = false;
        });
        CompoundButton.OnCheckedChangeListener child = (button, checked) -> {
            if (guard[0]) {
                return;
            }
            guard[0] = true;
            all.setChecked(meetings.isChecked() && seminars.isChecked());
            guard[0] = false;
        };
        meetings.setOnCheckedChangeListener(child);
        seminars.setOnCheckedChangeListener(child);
        root.addView(all);
        root.addView(meetings);
        root.addView(seminars);

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.space_types)
                .setView(root)
                .setNegativeButton(R.string.close, null)
                .setPositiveButton(R.string.apply, (dialog, which) ->
                        callback.onApply(meetings.isChecked(), seminars.isChecked()))
                .show();
    }
}
