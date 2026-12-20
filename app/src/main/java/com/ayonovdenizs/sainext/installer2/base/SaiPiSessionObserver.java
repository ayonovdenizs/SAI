package com.ayonovdenizs.sainext.installer2.base;

import com.ayonovdenizs.sainext.installer2.base.model.SaiPiSessionState;

public interface SaiPiSessionObserver {

    void onSessionStateChanged(SaiPiSessionState state);

}
