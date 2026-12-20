package com.ayonovdenizs.sainext.ui.activities;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.ayonovdenizs.sainext.BuildConfig;
import com.ayonovdenizs.sainext.R;
import com.ayonovdenizs.sainext.legal.DefaultLegalStuffProvider;
import com.ayonovdenizs.sainext.legal.LegalStuffProvider;
import com.ayonovdenizs.sainext.ui.fragments.SuperSecretPreferencesFragment;

import java.util.Locale;

public class AboutActivity extends ThemedActivity {

    private static final int FALLBACK_MIN_SDK = 21;

    private static int sLogoClicksCount;

    private LegalStuffProvider mLegalStuffProvider;
    private String mBuildInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        mLegalStuffProvider = DefaultLegalStuffProvider.getInstance(this);

        bindHeader();
        bindLinks();
        bindBuildInfo();
        bindLegalStuff();
        bindLogo();
    }

    private void bindHeader() {
        ((TextView) findViewById(R.id.tv_about_version)).setText(getString(R.string.about_version_fmt, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE));
    }

    private void bindLinks() {
        bindLink(R.id.row_about_source, getString(R.string.about_source_link));
        bindLink(R.id.row_about_issues, getString(R.string.about_link_issues));
        bindLink(R.id.row_about_upstream, getString(R.string.about_link_upstream));
        bindLink(R.id.row_about_translate, getString(R.string.about_translate_link));

        if (BuildConfig.HIDE_DONATE_BUTTON)
            findViewById(R.id.row_about_donate).setVisibility(View.GONE);
        else
            bindLink(R.id.row_about_donate, getString(R.string.about_donate_link));
    }

    private void bindBuildInfo() {
        int minSdk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N ? getApplicationInfo().minSdkVersion : FALLBACK_MIN_SDK;
        if (minSdk <= 0)
            minSdk = FALLBACK_MIN_SDK;

        setText(R.id.tv_about_info_version, getString(R.string.about_info_version_fmt, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE));
        setText(R.id.tv_about_info_package, BuildConfig.APPLICATION_ID);
        setText(R.id.tv_about_info_build, getString(R.string.about_info_build_fmt, BuildConfig.FLAVOR, BuildConfig.BUILD_TYPE));
        setText(R.id.tv_about_info_min_sdk, getString(R.string.about_info_min_sdk_fmt, minSdk));
        setText(R.id.tv_about_info_system, getString(R.string.about_info_system_fmt, Build.VERSION.RELEASE, deviceName()));

        mBuildInfo = String.format(Locale.getDefault(), "%s %s (%d)\n%s (%s/%s)\nAndroid %s, %s (API %d)",
                getString(R.string.app_name),
                BuildConfig.VERSION_NAME,
                BuildConfig.VERSION_CODE,
                BuildConfig.APPLICATION_ID,
                BuildConfig.FLAVOR,
                BuildConfig.BUILD_TYPE,
                Build.VERSION.RELEASE,
                deviceName(),
                Build.VERSION.SDK_INT);

        View.OnLongClickListener copyBuildInfo = v -> {
            copyBuildInfo();
            return true;
        };

        findViewById(R.id.card_about_header).setOnLongClickListener(copyBuildInfo);
        findViewById(R.id.card_about_info).setOnLongClickListener(copyBuildInfo);
    }

    private void copyBuildInfo() {
        ClipboardManager clipboardManager = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (clipboardManager == null)
            return;

        clipboardManager.setPrimaryClip(ClipData.newPlainText(getString(R.string.about_section_info), mBuildInfo));
        Toast.makeText(this, R.string.about_info_copied, Toast.LENGTH_SHORT).show();
    }

    private void bindLegalStuff() {
        findViewById(R.id.button_about_licenses).setOnClickListener(v -> startActivity(new Intent(this, LicensesActivity.class)));

        View privacyButton = findViewById(R.id.button_about_privacy_policy);
        if (mLegalStuffProvider.hasPrivacyPolicy()) {
            privacyButton.setVisibility(View.VISIBLE);
            privacyButton.setOnClickListener(v -> openLink(mLegalStuffProvider.getPrivacyPolicyUrl()));
        } else {
            privacyButton.setVisibility(View.GONE);
        }

        View eulaButton = findViewById(R.id.button_about_eula);
        if (mLegalStuffProvider.hasEula()) {
            eulaButton.setVisibility(View.VISIBLE);
            eulaButton.setOnClickListener(v -> openLink(mLegalStuffProvider.getEulaUrl()));
        } else {
            eulaButton.setVisibility(View.GONE);
        }
    }

    private void bindLogo() {
        View logo = findViewById(R.id.iv_about_logo);
        logo.setOnClickListener(v -> sLogoClicksCount++);
        logo.setOnLongClickListener(v -> {
            if (sLogoClicksCount >= 3)
                PreferencesActivity.open(this, SuperSecretPreferencesFragment.class, getString(R.string.sss));

            return sLogoClicksCount >= 3;
        });
    }

    private void bindLink(int rowId, String url) {
        findViewById(rowId).setOnClickListener(v -> openLink(url));
    }

    private void setText(int viewId, String text) {
        ((TextView) findViewById(viewId)).setText(text);
    }

    private String deviceName() {
        String manufacturer = Build.MANUFACTURER;
        String model = Build.MODEL == null ? "" : Build.MODEL;
        if (model.toLowerCase().startsWith(manufacturer.toLowerCase()))
            return capitalize(model);

        return capitalize(manufacturer) + " " + model;
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty())
            return "";

        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void openLink(String link) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.about_no_browser, Toast.LENGTH_SHORT).show();
        }
    }
}
