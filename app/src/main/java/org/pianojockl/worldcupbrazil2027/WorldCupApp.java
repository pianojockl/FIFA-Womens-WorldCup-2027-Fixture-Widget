package org.pianojockl.worldcupbrazil2027;

import android.app.Application;

public final class WorldCupApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppPreferences.applyAll(this);
    }
}
