package com.ayonovdenizs.sainext.backup2;

import com.ayonovdenizs.sainext.model.common.PackageMeta;

public interface BackupApp {

    PackageMeta packageMeta();

    boolean isInstalled();

    BackupStatus backupStatus();
}
