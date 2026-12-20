package com.ayonovdenizs.sainext.utils;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.Fragment;

import java.util.Objects;

public class PermissionsUtils {
    public static final int REQUEST_CODE_STORAGE_PERMISSIONS = 322;
    public static final int REQUEST_CODE_SHIZUKU = 1337;
    public static final int REQUEST_CODE_NOTIFICATIONS = 1338;

    private static final String[] LEGACY_STORAGE_PERMISSIONS = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE};

    /**
     * @return true if SAI can access files in the shared storage directly via {@link java.io.File}
     */
    public static boolean hasStorageAccess(Context c) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R)
            return Environment.isExternalStorageManager();

        return ActivityCompat.checkSelfPermission(c, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(c, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * @return true if storage access can only be granted via the system settings screen,
     * so the caller has to wait for {@link Activity#onResume()} to continue its work
     */
    public static boolean needsSettingsForStorageAccess(Context c) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !hasStorageAccess(c);
    }

    /**
     * Checks whether storage access is granted and requests it otherwise.
     * <p>
     * On Android 11+ the request is not a regular runtime permission, the user is sent to the
     * "All files access" system screen instead, so the caller has to to re-check the permission
     * in {@link Fragment#onResume()} or {@link Activity#onResume()}.
     *
     * @return true if the access is already granted, false otherwise (the request is in progress)
     */
    public static boolean checkAndRequestStoragePermissions(Activity a) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager())
                return true;

            requestAllFilesAccess(a);
            return false;
        }

        return checkAndRequestPermissions(a, LEGACY_STORAGE_PERMISSIONS, REQUEST_CODE_STORAGE_PERMISSIONS);
    }

    /**
     * @see #checkAndRequestStoragePermissions(Activity)
     */
    public static boolean checkAndRequestStoragePermissions(Fragment f) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager())
                return true;

            requestAllFilesAccess(Objects.requireNonNull(f.getActivity()));
            return false;
        }

        return checkAndRequestPermissions(f, LEGACY_STORAGE_PERMISSIONS, REQUEST_CODE_STORAGE_PERMISSIONS);
    }

    /**
     * Opens the system screen where the user can grant MANAGE_EXTERNAL_STORAGE to SAI.
     * Does nothing on Android 10 and lower, where regular runtime permissions are used instead.
     */
    public static void requestAllFilesAccess(Activity a) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R)
            return;

        Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.fromParts("package", a.getPackageName(), null));
        try {
            a.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            // Some OEMs don't implement the per-app screen
            a.startActivity(new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
        }
    }

    public static boolean checkAndRequestShizukuPermissions(Activity a) {
        return checkAndRequestPermissions(a, new String[]{"moe.shizuku.manager.permission.API_V23"}, REQUEST_CODE_SHIZUKU);
    }

    public static boolean checkAndRequestShizukuPermissions(Fragment f) {
        return checkAndRequestPermissions(f, new String[]{"moe.shizuku.manager.permission.API_V23"}, REQUEST_CODE_SHIZUKU);
    }

    /**
     * @return true if notifications can be posted, false if the permission was requested
     */
    public static boolean checkAndRequestNotificationPermission(Activity a) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
            return NotificationManagerCompat.from(a).areNotificationsEnabled();

        if (ActivityCompat.checkSelfPermission(a, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
            return true;

        ActivityCompat.requestPermissions(a, new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_CODE_NOTIFICATIONS);
        return false;
    }

    private static boolean checkAndRequestPermissions(Activity a, String[] permissions, int requestCode) {
        if (Build.VERSION.SDK_INT < 23)
            return true;

        for (String permission : permissions) {
            if ((ActivityCompat.checkSelfPermission(a, permission)) == PackageManager.PERMISSION_DENIED) {
                a.requestPermissions(permissions, requestCode);
                return false;
            }
        }
        return true;
    }

    private static boolean checkAndRequestPermissions(Fragment f, String[] permissions, int requestCode) {
        if (Build.VERSION.SDK_INT < 23)
            return true;

        for (String permission : permissions) {
            if ((ActivityCompat.checkSelfPermission(f.requireContext(), permission)) == PackageManager.PERMISSION_DENIED) {
                f.requestPermissions(permissions, requestCode);
                return false;
            }
        }
        return true;
    }

}
