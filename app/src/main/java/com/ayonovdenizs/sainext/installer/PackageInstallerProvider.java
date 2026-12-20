package com.ayonovdenizs.sainext.installer;

import android.content.Context;

import com.ayonovdenizs.sainext.installer.rooted.RootedSAIPackageInstaller;
import com.ayonovdenizs.sainext.installer.rootless.RootlessSAIPackageInstaller;
import com.ayonovdenizs.sainext.installer.shizuku.ShizukuSAIPackageInstaller;
import com.ayonovdenizs.sainext.utils.PreferencesHelper;
import com.ayonovdenizs.sainext.utils.PreferencesValues;

public class PackageInstallerProvider {
    public static SAIPackageInstaller getInstaller(Context c) {

        switch (PreferencesHelper.getInstance(c).getInstaller()) {
            case PreferencesValues.INSTALLER_ROOTLESS:
                return RootlessSAIPackageInstaller.getInstance(c);
            case PreferencesValues.INSTALLER_ROOTED:
                return RootedSAIPackageInstaller.getInstance(c);
            case PreferencesValues.INSTALLER_SHIZUKU:
                return ShizukuSAIPackageInstaller.getInstance(c);
        }

        return RootlessSAIPackageInstaller.getInstance(c);
    }
}
