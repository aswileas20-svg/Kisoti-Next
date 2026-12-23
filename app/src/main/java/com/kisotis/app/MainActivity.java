
package com.kisotis.app;

import android.app.Activity;
import android.os.Bundle;

import com.kisotis.app.controller.KisotiController;

public class MainActivity extends Activity {

    private KisotiController kisotiController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        kisotiController = new KisotiController(this);
        kisotiController.start();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults
    ) {
        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (kisotiController != null) {
            kisotiController.onAudioPermissionResult(
                    requestCode,
                    grantResults
            );
        }
    }

    @Override
    protected void onDestroy() {
        if (kisotiController != null) {
            kisotiController.stop();
        }

        super.onDestroy();
    }
}
