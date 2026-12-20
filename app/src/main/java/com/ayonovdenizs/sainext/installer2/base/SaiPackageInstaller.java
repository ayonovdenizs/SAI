package com.ayonovdenizs.sainext.installer2.base;

import com.ayonovdenizs.sainext.installer2.base.model.SaiPiSessionParams;
import com.ayonovdenizs.sainext.installer2.base.model.SaiPiSessionState;

import java.util.List;

public interface SaiPackageInstaller {

    String createSession(SaiPiSessionParams params);

    void enqueueSession(String sessionId);

    void registerSessionObserver(SaiPiSessionObserver observer);

    void unregisterSessionObserver(SaiPiSessionObserver observer);

    List<SaiPiSessionState> getSessions();

}
