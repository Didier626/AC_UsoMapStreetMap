package com.example.ac_usomapstreetmap;

import android.app.Application;
import org.osmdroid.config.Configuration;

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Configuration.getInstance().setUserAgentValue("com.example.ac_usomapstreetmap/1.0 (contacto@ejemplo.com)");
    }
}

