package com.synthalorian.clockwidget;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * Launcher entry: renders the exact widget face full-screen.
 * Gives the app drawer icon somewhere to land, shows users what the
 * widget looks like, and doubles as the previewImage capture harness.
 *
 * When Android hasn't granted "Alarms & reminders" (denied by default on
 * Android 14+), the widget still works but may lag; a banner at the bottom
 * offers a one-tap shortcut to that settings page.
 */
public class PreviewActivity extends Activity {

    private TextView banner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ImageView iv = new ImageView(this);
        iv.setImageBitmap(new BlackshieldWidget().drawFace(this));
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        iv.setAdjustViewBounds(true);
        iv.setBackgroundColor(0xFF101014); // steel tile dark

        banner = new TextView(this);
        banner.setText(R.string.exact_alarm_banner);
        banner.setTextColor(0xFFE8E6E3);
        banner.setTextSize(14f);
        banner.setTypeface(Typeface.DEFAULT_BOLD);
        banner.setGravity(Gravity.CENTER);
        banner.setBackgroundColor(0xFFC1121F);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        banner.setPadding(pad, pad, pad, pad);
        banner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openExactAlarmSettings();
            }
        });

        FrameLayout root = new FrameLayout(this);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(iv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(banner, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The user may have just come back from the settings page: re-arm the tick
        // with whatever they chose, and hide the banner if exact alarms are now allowed.
        BlackshieldWidget.refresh(this);
        banner.setVisibility(BlackshieldWidget.canTickExactly(this) ? View.GONE : View.VISIBLE);
    }

    private void openExactAlarmSettings() {
        Intent intent;
        if (Build.VERSION.SDK_INT >= ExactAlarmPolicy.FIRST_SDK_WITH_EXACT_ALARM_GATE) {
            intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:" + getPackageName()));
        } else {
            intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName()));
        }
        try {
            startActivity(intent);
        } catch (RuntimeException e) {
            // OEM without that settings screen: fall back to the app-info page.
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName())));
        }
    }
}
