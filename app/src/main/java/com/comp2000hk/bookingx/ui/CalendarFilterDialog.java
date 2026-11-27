package com.comp2000hk.bookingx.ui;

import android.app.Activity;
import android.widget.CalendarView;
import android.widget.LinearLayout;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.util.Dates;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.time.LocalDate;

/** Framework CalendarView. Requests can also jump back to every date. */
public final class CalendarFilterDialog {
    public interface Callback {
        void onDate(LocalDate date);

        void onAllDates();
    }

    private CalendarFilterDialog() {
    }

    public static void show(Activity activity, LocalDate current, boolean allowAll, Callback callback) {
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (12 * activity.getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, 0);

        CalendarView calendar = new CalendarView(activity);
        calendar.setMinDate(Dates.noonMillis(LocalDate.of(Dates.FIRST_YEAR, 1, 1)));
        calendar.setMaxDate(Dates.noonMillis(LocalDate.of(Dates.LAST_YEAR, 12, 31)));
        LocalDate initial = current == null ? Dates.DEMO_TODAY : current;
        calendar.setDate(Dates.noonMillis(initial), false, true);
        final LocalDate[] picked = new LocalDate[]{initial};
        calendar.setOnDateChangeListener((view, year, month, dayOfMonth) ->
                picked[0] = LocalDate.of(year, month + 1, dayOfMonth));
        root.addView(calendar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.date)
                .setView(root)
                .setPositiveButton(R.string.ok, (dialog, which) -> callback.onDate(picked[0]))
                .setNegativeButton(R.string.close, null);
        if (allowAll) {
            builder.setNeutralButton(R.string.all_dates, (dialog, which) -> callback.onAllDates());
        }
        builder.show();
    }
}
