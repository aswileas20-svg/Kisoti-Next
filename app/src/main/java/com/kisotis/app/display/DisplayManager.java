
package com.kisotis.app.display;

import android.app.Activity;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public class DisplayManager {

    private final Activity activity;
    private TextView statusText;

    public DisplayManager(Activity activity) {
        this.activity = activity;
    }

    public void show() {
        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(activity);
        title.setText("Kisoti");
        title.setTextSize(30);
        title.setTextColor(Color.BLACK);
        title.setGravity(Gravity.CENTER);

        statusText = new TextView(activity);
        statusText.setText("Initializing...");
        statusText.setTextSize(18);
        statusText.setTextColor(Color.DKGRAY);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 0);

        layout.addView(title);
        layout.addView(statusText);

        activity.setContentView(layout);
    }

    public void updateStatus(String message) {
        if (statusText == null) return;

        activity.runOnUiThread(() ->
                statusText.setText(message)
        );
    }
}
