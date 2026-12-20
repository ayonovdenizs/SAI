package com.ayonovdenizs.sainext.ui.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.preference.PreferenceManager;

import com.ayonovdenizs.sainext.R;
import com.ayonovdenizs.sainext.ui.fragments.miui.MiEntryFragment;
import com.ayonovdenizs.sainext.utils.PreferencesKeys;

public class MiActivity extends ThemedActivity implements MiEntryFragment.OnContinueListener {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mi);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.mi_fragment_container, new MiEntryFragment())
                    .commitNow();
        }
    }

    @Override
    public void onContinue() {
        PreferenceManager.getDefaultSharedPreferences(this).edit().putBoolean(PreferencesKeys.MIUI_WARNING_SHOWN, true).apply();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
