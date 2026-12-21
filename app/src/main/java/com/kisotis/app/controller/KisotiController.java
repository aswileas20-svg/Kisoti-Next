
package com.kisotis.app.controller;

import android.app.Activity;
import android.util.Log;

public class KisotiController {

    private static final String TAG = "KisotiController";

    private final Activity activity;
    private boolean isRunning = false;

    public KisotiController(Activity activity) {
        this.activity = activity;
    }

    public void start() {

        if (isRunning) {
            return;
        }

        isRunning = true;

        Log.i(TAG, "Kisoti system started");

    }

    public void stop() {

        if (!isRunning) {
            return;
        }

        isRunning = false;

        Log.i(TAG, "Kisoti system stopped");

    }

    public boolean isRunning() {
        return isRunning;
    }

}

