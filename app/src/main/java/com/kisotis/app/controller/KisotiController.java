
package com.kisotis.app.controller;

import android.app.Activity;
import android.util.Log;

import com.kisotis.app.audio.AudioDataListener;
import com.kisotis.app.audio.AudioEngine;
import com.kisotis.app.audio.SpeechFilter;
import com.kisotis.app.permission.PermissionManager;
import com.kisotis.app.display.DisplayManager;

public class KisotiController implements AudioDataListener {

    private static final String TAG = "KisotiController";

    private final Activity activity;
    private final AudioEngine audioEngine;
    private final PermissionManager permissionManager;
    private final SpeechFilter speechFilter;
    private final DisplayManager displayManager;

    private boolean isRunning = false;
    private boolean speechDetected = false;

    public KisotiController(Activity activity) {
        this.activity = activity;

        audioEngine = new AudioEngine(activity);
        permissionManager = new PermissionManager(activity);
        speechFilter = new SpeechFilter();
        displayManager = new DisplayManager(activity);

        audioEngine.setAudioDataListener(this);
    }

    public void start() {
        if (isRunning) return;

        isRunning = true;

        displayManager.show();
        displayManager.updateStatus("Initializing microphone...");

        if (permissionManager.hasAudioPermission()) {
            startAudio();
        } else {
            displayManager.updateStatus("Please allow microphone access");
            permissionManager.requestAudioPermission();
        }
    }

    private void startAudio() {
        if (!isRunning) return;

        speechFilter.reset();
        speechDetected = false;

        displayManager.updateStatus("Starting microphone...");

        boolean started = audioEngine.start();

        if (started) {
            displayManager.updateStatus("Listening...");
            Log.i(TAG, "Audio filtering started");
        } else {
            displayManager.updateStatus("Microphone could not start");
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
            displayManager.updateStatus("Microphone permission denied");
            Log.e(TAG, "Microphone permission denied");
        }
    }

    @Override
    public void onAudioDataAvailable(short[] audioData) {
        if (!isRunning) return;

        boolean detected = speechFilter.mayContainSpeech(audioData);

        if (detected != speechDetected) {
            speechDetected = detected;

            if (detected) {
                displayManager.updateStatus("Possible speech detected");
                Log.d(TAG, "Possible speech detected");
            } else {
                displayManager.updateStatus("Listening...");
            }
        }
    }

    @Override
    public void onAudioError(String errorMessage) {
        Log.e(TAG, "Audio error: " + errorMessage);

        displayManager.updateStatus("Microphone error");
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
