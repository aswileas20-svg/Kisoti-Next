

package com.kisotis.app.audio;

import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.media.AudioFormat;
import android.media.AudioDeviceInfo;

import android.content.Context;
import android.os.Process;
import android.util.Log;

import java.util.concurrent.atomic.AtomicBoolean;

public class AudioEngine {

    private static final String TAG = "KisotiAudio";

    public static final int SAMPLE_RATE = 16000;
    public static final int CHANNEL_CONFIG =
            AudioFormat.CHANNEL_IN_MONO;
    public static final int AUDIO_FORMAT =
            AudioFormat.ENCODING_PCM_16BIT;

    private static final int CHUNK_SIZE = 1600;

    private final Context context;
    private final AudioInputManager inputManager;
    private final AtomicBoolean running = new AtomicBoolean(false);

    private AudioRecord audioRecord;
    private Thread recordingThread;
    private AudioDataListener listener;

    public AudioEngine(Context context) {
        this.context = context.getApplicationContext();
        inputManager = new AudioInputManager(this.context);
    }

    public void setAudioDataListener(AudioDataListener listener) {
        this.listener = listener;
    }

    public boolean start() {

        if (running.get()) {
            return true;
        }

        int minBuffer = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT
        );

        if (minBuffer <= 0) {
            notifyError("Unsupported audio configuration");
            return false;
        }

        int bufferSize = Math.max(
                minBuffer * 2,
                CHUNK_SIZE * 2
        );

        try {

            audioRecord = new AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    SAMPLE_RATE,
                    CHANNEL_CONFIG,
                    AUDIO_FORMAT,
                    bufferSize
            );

            if (audioRecord.getState()
                    != AudioRecord.STATE_INITIALIZED) {

                notifyError("Microphone initialization failed");
                release();
                return false;
            }

            selectPreferredMicrophone();

            audioRecord.startRecording();

            if (audioRecord.getRecordingState()
                    != AudioRecord.RECORDSTATE_RECORDING) {

                notifyError("Microphone failed to start");
                release();
                return false;
            }

            running.set(true);

            recordingThread = new Thread(
                    this::recordLoop,
                    "KisotiAudioThread"
            );

            recordingThread.start();

            Log.i(TAG, "Audio engine started");

            return true;

        } catch (Exception e) {

            notifyError(e.getMessage());
            release();
            return false;
        }
    }

    private void selectPreferredMicrophone() {

        if (audioRecord == null) {
            return;
        }

        AudioDeviceInfo[] devices =
                inputManager.getAvailableInputDevices();

        for (AudioDeviceInfo device : devices) {

            int type = device.getType();

            if (type == AudioDeviceInfo.TYPE_USB_DEVICE
                    || type == AudioDeviceInfo.TYPE_USB_HEADSET
                    || type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                    || type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) {

                if (audioRecord.setPreferredDevice(device)) {
                    Log.i(TAG, "External microphone selected");
                    return;
                }
            }
        }

        Log.i(TAG, "Using default microphone");
    }

    private void recordLoop() {

        Process.setThreadPriority(
                Process.THREAD_PRIORITY_AUDIO
        );

        short[] buffer = new short[CHUNK_SIZE];

        while (running.get()) {

            int read = audioRecord.read(
                    buffer,
                    0,
                    buffer.length
            );

            if (read > 0) {

                short[] audioData = new short[read];

                System.arraycopy(
                        buffer,
                        0,
                        audioData,
                        0,
                        read
                );

                AudioDataListener currentListener = listener;

                if (currentListener != null) {
                    currentListener.onAudioDataAvailable(audioData);
                }

            } else if (read < 0) {

                notifyError("Audio recording error: " + read);
                break;
            }
        }

        running.set(false);
    }

    public void stop() {

        if (!running.getAndSet(false)) {
            release();
            return;
        }

        if (audioRecord != null) {
            try {
                audioRecord.stop();
            } catch (Exception ignored) {
            }
        }

        if (recordingThread != null) {
            try {
                recordingThread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        release();

        Log.i(TAG, "Audio engine stopped");
    }

    private void notifyError(String message) {

        AudioDataListener currentListener = listener;

        if (currentListener != null) {
            currentListener.onAudioError(message);
        }

        Log.e(TAG, String.valueOf(message));
    }

    private void release() {

        if (audioRecord != null) {

            try {
                audioRecord.release();
            } catch (Exception ignored) {
            }

            audioRecord = null;
        }
    }

    public boolean isRunning() {
        return running.get();
    }
}
