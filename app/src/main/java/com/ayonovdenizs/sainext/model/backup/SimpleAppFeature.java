package com.ayonovdenizs.sainext.model.backup;

import com.ayonovdenizs.sainext.model.common.AppFeature;

public class SimpleAppFeature implements AppFeature {

    private String mText;

    public SimpleAppFeature(String text) {
        mText = text;
    }

    @Override
    public CharSequence toText() {
        return mText;
    }
}
