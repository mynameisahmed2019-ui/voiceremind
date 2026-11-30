package com.my.voicereminder;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ReminderAlertActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                        | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                        | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );

        String msg = getIntent().getStringExtra("MSG");
        if (msg == null || msg.trim().isEmpty()) {
            msg = "حان موعد التذكير الآن";
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 120, 60, 60);
        layout.setGravity(Gravity.CENTER);

        TextView tvTitle = new TextView(this);
        tvTitle.setText("تذكير الآن");
        tvTitle.setTextSize(26);
        tvTitle.setGravity(Gravity.CENTER);
        layout.addView(tvTitle);

        TextView tvMsg = new TextView(this);
        tvMsg.setText("\n" + msg + "\n");
        tvMsg.setTextSize(22);
        tvMsg.setGravity(Gravity.CENTER);
        layout.addView(tvMsg);

        Button btnStop = new Button(this);
        btnStop.setText("إيقاف التنبيه");
        btnStop.setTextSize(18);
        btnStop.setOnClickListener(v -> {
            AlarmReceiver.stopAlertMedia();
            finish();
        });
        layout.addView(btnStop);

        setContentView(layout);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        AlarmReceiver.stopAlertMedia();
    }
}
