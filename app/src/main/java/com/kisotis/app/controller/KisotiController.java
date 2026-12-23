
package com.kisotis.app.controller;

import android.app.Activity;
import android.util.Log;

import com.kisotis.app.audio.AudioDataListener;
import com.kisotis.app.audio.AudioEngine;
import com.kisotis.app.audio.SpeechFilter;
import com.kisotis.app.permission.PermissionManager;

public class KisotiController implements AudioDataListener {

    private static final String TAG = "KisotiController";

    private final Activity activity;
    private final AudioEngine audioEngine;
    private final PermissionManager permissionManager;
    private final SpeechFilter speechFilter;

    private boolean isRunning = false;

    public KisotiController(Activity activity) {
        this.activity = activity;

        audioEngine = new AudioEngine(activity);
        permissionManager = new PermissionManager(activity);
        speechFilter = new SpeechFilter();

        audioEngine.setAudioDataListener(this);
    }

    public void start() {
        if (isRunning) return;

        isRunning = true;

        if (permissionManager.hasAudioPermission()) {
            startAudio();
        } else {
            permissionManager.requestAudioPermission();
        }
    }

    private void startAudio() {
        if (!isRunning) return;

        speechFilter.reset();

        boolean started = audioEngine.start();

        if (started) {
            Log.i(TAG, "Audio filtering started");
        } else {
            Log.e(TAG, "Audio engine could not start");
        }
    }

    public void onAudioPermissionResult(
            int requestCode,
            int[] grantResults
    ) {
        if (!isRunning) return;

        if (permissionManager.isAudioPermissionGranted(
                requestCode, grantResults)) {

            startAudio();

        } else {
            Log.e(TAG, "Microphone permission denied");
        }
    }

    @Override
    public void onAudioDataAvailable(short[] audioData) {
        if (!isRunning) return;

        if (speechFilter.mayContainSpeech(audioData)) {
            Log.d(TAG, "Possible speech detected");
        }
    }

    @Override
    public void onAudioError(String errorMessage) {
        Log.e(TAG, "Audio error: " + errorMessage);
    }

    public void stop() {
        if (!isRunning) return;

        isRunning = false;
        audioEngine.stop();
        speechFilter.reset();

        Log.i(TAG, "Kisoti system stopped");
    }

    public boolean isRunning() {
        return isRunning;
    }
}
