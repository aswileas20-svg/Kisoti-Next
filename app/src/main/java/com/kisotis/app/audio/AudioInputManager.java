

package com.kisotis.app.audio;

import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.content.Context;

public class AudioInputManager {

    private final AudioManager audioManager;

    public AudioInputManager(Context context) {
        audioManager = (AudioManager)
                context.getSystemService(Context.AUDIO_SERVICE);
    }

    public boolean isExternalMicrophoneAvailable() {

        if (audioManager == null) {
            return false;
        }

        AudioDeviceInfo[] devices =
                audioManager.getDevices(
                        AudioManager.GET_DEVICES_INPUTS
                );

        for (AudioDeviceInfo device : devices) {

            if (device.getType() == AudioDeviceInfo.TYPE_USB_DEVICE
                    || device.getType() == AudioDeviceInfo.TYPE_USB_HEADSET
                    || device.getType() == AudioDeviceInfo.TYPE_WIRED_HEADSET
                    || device.getType() == AudioDeviceInfo.TYPE_BLUETOOTH_SCO) {

                return true;
            }
        }

        return false;
    }

    public AudioDeviceInfo[] getAvailableInputDevices() {

        if (audioManager == null) {
            return new AudioDeviceInfo[0];
        }

        return audioManager.getDevices(
                AudioManager.GET_DEVICES_INPUTS
        );
    }
}
