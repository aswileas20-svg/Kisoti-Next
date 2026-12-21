

package com.kisotis.app.permission;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;

public class PermissionManager {

    public static final int AUDIO_PERMISSION_CODE = 1001;

    private final Activity activity;

    public PermissionManager(Activity activity) {
        this.activity = activity;
    }

    public boolean hasAudioPermission() {

        return activity.checkSelfPermission(
                Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED;

    }

    public void requestAudioPermission() {

        if (hasAudioPermission()) {
            return;
        }

        activity.requestPermissions(
                new String[]{
                        Manifest.permission.RECORD_AUDIO
                },
                AUDIO_PERMISSION_CODE
        );
    }

    public boolean isAudioPermissionGranted(
            int requestCode,
            int[] grantResults
    ) {

        return requestCode == AUDIO_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED;
    }
}
