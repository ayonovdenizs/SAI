package com.ayonovdenizs.sainext.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import com.ayonovdenizs.sainext.R;
import com.ayonovdenizs.sainext.billing.BillingManager;
import com.ayonovdenizs.sainext.billing.DefaultBillingManager;
import com.ayonovdenizs.sainext.ui.fragments.DonateFragment;

public class DonateActivity extends ThemedActivity {

    private BillingManager mBillingManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donate);

        mBillingManager = DefaultBillingManager.getInstance(this);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragment_container_donate, new DonateFragment())
                    .commitNow();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mBillingManager.refresh();
    }

    public static void start(Context context) {
        context.startActivity(new Intent(context, DonateActivity.class));
    }
}
