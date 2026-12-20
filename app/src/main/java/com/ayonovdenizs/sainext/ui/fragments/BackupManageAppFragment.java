package com.ayonovdenizs.sainext.ui.fragments;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.PopupMenu;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ayonovdenizs.sainext.R;
import com.ayonovdenizs.sainext.adapters.BackupAppDetailsAdapter;
import com.ayonovdenizs.sainext.adapters.selection.Selection;
import com.ayonovdenizs.sainext.adapters.selection.SimpleKeyStorage;
import com.ayonovdenizs.sainext.backup2.Backup;
import com.ayonovdenizs.sainext.backup2.BackupApp;
import com.ayonovdenizs.sainext.ui.dialogs.BackupDialogFragment;
import com.ayonovdenizs.sainext.ui.dialogs.DeleteBackupConfirmationDialog;
import com.ayonovdenizs.sainext.ui.dialogs.RestoreBackupDialogFragment;
import com.ayonovdenizs.sainext.utils.Utils;
import com.ayonovdenizs.sainext.view.coolbar.Coolbar;
import com.ayonovdenizs.sainext.viewmodels.BackupManageAppViewModel;
import com.ayonovdenizs.sainext.viewmodels.factory.BackupManageAppViewModelFactory;

public class BackupManageAppFragment extends SaiBaseFragment implements BackupAppDetailsAdapter.ActionDelegate {
    private static final String TAG = "BackupManageAppFragment";

    private static final String EXTRA_PKG = "pkg";

    private BackupManageAppViewModel mViewModel;

    public static BackupManageAppFragment newInstance(String pkg) {
        Bundle args = new Bundle();
        args.putString(EXTRA_PKG, pkg);

        BackupManageAppFragment fragment = new BackupManageAppFragment();
        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String pkg = requireArguments().getString(EXTRA_PKG);
        mViewModel = new ViewModelProvider(this, new BackupManageAppViewModelFactory(requireContext(), pkg)).get(BackupManageAppViewModel.class);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Coolbar coolbar = findViewById(R.id.coolbar_backup_manage_app);
        findViewById(R.id.ib_close).setOnClickListener(v -> dismiss());

        ImageButton moreOptionsButton = findViewById(R.id.ib_app_details_menu);
        moreOptionsButton.setOnClickListener(this::showMenu);

        RecyclerView recycler = findViewById(R.id.rv_backup_app_details);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));

        BackupAppDetailsAdapter detailsAdapter = new BackupAppDetailsAdapter(requireContext(), new Selection<>(new SimpleKeyStorage()), this, this);
        recycler.setAdapter(detailsAdapter);

        mViewModel.getDetails().observe(getViewLifecycleOwner(), details -> {
            switch (details.state()) {
                case LOADING:
                    coolbar.setTitle(getString(R.string.backup_app_details_loading));
                    detailsAdapter.setDetails(null);
                    moreOptionsButton.setVisibility(View.GONE);
                    break;
                case READY:
                    coolbar.setTitle(details.app().packageMeta().label);
                    detailsAdapter.setDetails(details);
                    moreOptionsButton.setVisibility(View.VISIBLE);
                    break;
                case ERROR:
                    detailsAdapter.setDetails(null);
                    moreOptionsButton.setVisibility(View.GONE);
                    Toast.makeText(requireContext(), R.string.backup_app_details_error, Toast.LENGTH_LONG).show();
                    dismiss();
                    break;
            }
        });
    }

    private void showMenu(View anchor) {
        PopupMenu popupMenu = new PopupMenu(requireContext(), anchor);
        popupMenu.getMenuInflater().inflate(R.menu.app_details, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener((menuItem) -> {
            switch (menuItem.getItemId()) {
                case R.id.menu_backup_open_app_in_system_settings:
                    openAppInSystemSettings();
                    break;
                case R.id.menu_backup_copy_package_name:
                    copyPackageName();
                    break;
                case R.id.menu_backup_uninstall_app:
                    uninstallApp();
                    break;
            }
            return true;
        });

        popupMenu.show();
    }

    private void copyPackageName() {
        ClipboardManager clipboardManager = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboardManager == null)
            return;

        String packageName = mViewModel.getPackage();
        clipboardManager.setPrimaryClip(ClipData.newPlainText(getString(R.string.backup_package_name_clip_label), packageName));
        Toast.makeText(requireContext(), R.string.backup_copied_to_clipboard, Toast.LENGTH_SHORT).show();
    }

    private void uninstallApp() {
        try {
            startActivity(new Intent(Intent.ACTION_DELETE, new Uri.Builder().scheme("package").opaquePart(mViewModel.getPackage()).build()));
        } catch (Exception e) {
            Log.w(TAG, "Unable to open the uninstall dialog", e);
            Toast.makeText(requireContext(), R.string.backup_app_details_error, Toast.LENGTH_LONG).show();
        }
    }

    private void openAppInSystemSettings() {
        try {
            Intent settingsIntent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, new Uri.Builder().scheme("package").opaquePart(mViewModel.getPackage()).build());
            startActivity(settingsIntent);
        } catch (Exception e) {
            Log.w(TAG, "Unable to open app in system settings", e);
            Toast.makeText(requireContext(), R.string.backup_open_app_in_system_settings_error, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected int layoutId() {
        return R.layout.fragment_backup_manage_app;
    }

    @Override
    public void backupApp(BackupApp backupApp) {
        BackupDialogFragment.newInstance(backupApp.packageMeta()).show(getChildFragmentManager(), null);
    }

    @Override
    public void deleteApp(BackupApp backupApp) {
        Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
        intent.setData(new Uri.Builder().scheme("package").opaquePart(backupApp.packageMeta().packageName).build());
        startActivity(intent);
    }

    @Override
    public void installApp(BackupApp backupApp) {
        Backup latestBackup = mViewModel.getLatestBackup();
        if (latestBackup == null)
            return;

        RestoreBackupDialogFragment.newInstance(latestBackup.uri(), latestBackup.creationTime()).show(getChildFragmentManager(), null);
    }

    @Override
    public void restoreBackup(Backup backup) {
        RestoreBackupDialogFragment.newInstance(backup.uri(), backup.creationTime()).show(getChildFragmentManager(), null);
    }

    @Override
    public void deleteBackup(Backup backup) {
        DeleteBackupConfirmationDialog.newInstance(backup.storageId(), backup.uri(), backup.creationTime()).show(getChildFragmentManager(), null);
    }

    private void dismiss() {
        DismissDelegate dismissDelegate = Utils.getParentAs(this, DismissDelegate.class);
        if (dismissDelegate == null)
            throw new RuntimeException("Host of BackupManageAppFragment must implement BackupManageAppFragment.DismissDelegate");

        dismissDelegate.dismiss(this);
    }

    public interface DismissDelegate {

        void dismiss(BackupManageAppFragment fragment);

    }
}
