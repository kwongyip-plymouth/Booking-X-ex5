package com.comp2000hk.bookingx.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.comp2000hk.bookingx.R;
import com.comp2000hk.bookingx.data.Accounts;
import com.comp2000hk.bookingx.data.Session;
import com.comp2000hk.bookingx.databinding.ActivityLoginBinding;
import com.comp2000hk.bookingx.model.UserAccount;
import com.comp2000hk.bookingx.util.IntentExtras;

/* This is the Main Activity */
public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UserAccount existing = Session.current(this);
        if (existing != null) {
            openOverview(existing.email);
            return;
        }
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        String remembered = Session.rememberedUsername(this);
        if (remembered != null) {
            binding.usernameInput.setText(remembered);
            binding.rememberUsername.setChecked(true);
        }
        binding.loginButton.setOnClickListener(v -> attempt());
    }

    private void attempt() {
        String username = binding.usernameInput.getText() == null
                ? ""
                : binding.usernameInput.getText().toString().trim();
        if (username.isEmpty()) {
            binding.usernameLayout.setError(getString(R.string.error_username_required));
            return;
        }
        UserAccount account = Accounts.find(username);
        if (account == null) {
            binding.usernameLayout.setError(getString(R.string.error_unknown_username));
            return;
        }
        binding.usernameLayout.setError(null);
        /* No password required in this demo. */
        Session.signIn(this, account, binding.rememberUsername.isChecked());
        openOverview(account.email);
    }

    private void openOverview(String email) {
        Intent intent = new Intent(this, SpaceOverviewActivity.class);
        intent.putExtra(IntentExtras.USERNAME, email);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
