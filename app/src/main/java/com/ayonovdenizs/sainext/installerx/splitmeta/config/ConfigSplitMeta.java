package com.ayonovdenizs.sainext.installerx.splitmeta.config;


import androidx.annotation.Nullable;

import com.ayonovdenizs.sainext.installerx.splitmeta.SplitMeta;
import com.ayonovdenizs.sainext.utils.TextUtils;

import java.util.Map;

public abstract class ConfigSplitMeta extends SplitMeta {

    private String mModule;

    public ConfigSplitMeta(Map<String, String> manifestAttrs) {
        super(manifestAttrs);

        mModule = TextUtils.getNullIfEmpty(manifestAttrs.get("configForSplit"));
    }

    @Nullable
    public String module() {
        return mModule;
    }

    public boolean isForModule() {
        return module() != null;
    }
}
