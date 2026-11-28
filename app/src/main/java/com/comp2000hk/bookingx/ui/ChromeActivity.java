package com.comp2000hk.bookingx.ui;

import android.content.Intent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.data.Accounts;
import com.comp2000hk.bookingx.data.Repository;
import com.comp2000hk.bookingx.data.Session;
import com.comp2000hk.bookingx.databinding.ActivityHostBinding;
import com.comp2000hk.bookingx.model.UserAccount;
import com.comp2000hk.bookingx.util.IntentExtras;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;

public abstract class ChromeActivity extends AppCompatActivity {
    protected ActivityHostBinding host;

    protected boolean setUpChrome(int titleRes, boolean showUp, int checkedMenuId) {
        UserAccount user = Session.require(this);
        if (user == null) {
            return false;
        }
        host = ActivityHostBinding.inflate(getLayoutInflater());
        setContentView(host.getRoot());
        setSupportActionBar(host.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        host.toolbarTitle.setText(titleRes);
        if (showUp) {
            showBackNavigation(v -> getOnBackPressedDispatcher().onBackPressed());
        } else {
            showDrawerNavigation();
        }

        NavigationView nav = host.nav;
        if (checkedMenuId != 0) {
            nav.setCheckedItem(checkedMenuId);
        }
        View header = nav.getHeaderView(0);
        ((TextView) header.findViewById(R.id.navName)).setText(user.displayName);
        ((TextView) header.findViewById(R.id.navRole)).setText(R.string.role_manager);
        nav.setNavigationItemSelectedListener(item -> {
            host.drawer.closeDrawer(GravityCompat.START);
            if (item.getItemId() == checkedMenuId) {
                return true;
            }
            host.drawer.postDelayed(() -> go(item.getItemId()), 180);
            return true;
        });
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (host.drawer.isDrawerOpen(GravityCompat.START)) {
                    host.drawer.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
        return true;
    }

    protected void showDrawerNavigation() {
        host.toolbar.setNavigationIcon(R.drawable.ic_menu);
        host.toolbar.setNavigationContentDescription(R.string.open_menu);
        host.toolbar.setNavigationOnClickListener(v -> host.drawer.openDrawer(GravityCompat.START));
    }

    protected void showBackNavigation(View.OnClickListener listener) {
        host.toolbar.setNavigationIcon(R.drawable.ic_arrow_back);
        host.toolbar.setNavigationContentDescription(R.string.back);
        host.toolbar.setNavigationOnClickListener(listener);
    }

    private void go(int id) {
        if (id == R.id.nav_logout) {
            Session.signOut(this);
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return;
        }
        Intent intent;
        if (id == R.id.nav_overview) {
            intent = new Intent(this, SpaceOverviewActivity.class);
        } else if (id == R.id.nav_requests) {
            intent = new Intent(this, RequestsActivity.class);
        } else if (id == R.id.nav_create) {
            intent = new Intent(this, CreateBookingActivity.class);
        } else {
            return;
        }
        intent.putExtra(IntentExtras.USERNAME, Accounts.VINCENT_EMAIL);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem item = menu.findItem(R.id.action_notifications);
        if (item != null) {
            int count = Repository.get().pendingCount();
            item.setTitle(count > 0
                    ? getString(R.string.notifications_count, count)
                    : getString(R.string.notifications));
            View action = item.getActionView();
            if (action != null) {
                TextView badge = action.findViewById(R.id.bellBadge);
                if (badge != null) {
                    if (count <= 0) {
                        badge.setVisibility(View.GONE);
                    } else {
                        badge.setVisibility(View.VISIBLE);
                        badge.setText(count > 99
                                ? getString(R.string.badge_overflow)
                                : Integer.toString(count));
                    }
                }
                action.setContentDescription(item.getTitle());
                action.setOnClickListener(v -> onOptionsItemSelected(item));
            }
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_notifications) {
            openRequests();
            return true;
        }
        if (item.getItemId() == R.id.action_about) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.about)
                    .setMessage(R.string.about_message)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        invalidateOptionsMenu();
    }

    private void openRequests() {
        if (this instanceof RequestsActivity) {
            return;
        }
        Intent intent = new Intent(this, RequestsActivity.class);
        intent.putExtra(IntentExtras.USERNAME, Accounts.VINCENT_EMAIL);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }
}
