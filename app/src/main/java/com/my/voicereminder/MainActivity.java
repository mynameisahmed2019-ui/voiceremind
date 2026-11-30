package com.my.voicereminder;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;

public class MainActivity extends Activity {
    private static final String PREFS_NAME = "VoiceReminderPrefs";
    private static final String KEY_MSG = "reminder_msg";
    private static final String KEY_HOUR = "reminder_hour";
    private static final String KEY_MINUTE = "reminder_minute";
    private static final String KEY_TONE = "reminder_tone";

    private EditText etMessage;
    private TextView tvTime, tvTone;
    private int selectedHour = 12, selectedMinute = 0;
    private Uri selectedToneUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }

        selectedToneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 80, 50, 50);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("إعداد تذكير ناطق");
        title.setTextSize(24);
        layout.addView(title);

        etMessage = new EditText(this);
        etMessage.setHint("اكتب نص التذكير (مثلاً: اليوم موعد العيادة)");
        etMessage.setTextSize(18);
        layout.addView(etMessage);

        Button btnPickTime = new Button(this);
        btnPickTime.setText("اختر الوقت");
        layout.addView(btnPickTime);

        tvTime = new TextView(this);
        tvTime.setText("الوقت المحدد: 12:00");
        tvTime.setTextSize(18);
        layout.addView(tvTime);

        Button btnPickTone = new Button(this);
        btnPickTone.setText("اختر نغمة التنبيه");
        layout.addView(btnPickTone);

        tvTone = new TextView(this);
        tvTone.setText("النغمة: الافتراضية");
        layout.addView(tvTone);

        Button btnSave = new Button(this);
        btnSave.setText("حفظ وتفعيل التذكير");
        btnSave.setTextSize(18);
        layout.addView(btnSave);

        setContentView(layout);

        loadSavedReminder();

        btnPickTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                selectedHour = hourOfDay;
                selectedMinute = minute;
                tvTime.setText(String.format("الوقت المحدد: %02d:%02d", selectedHour, selectedMinute));
            }, selectedHour, selectedMinute, true).show();
        });

        btnPickTone.setOnClickListener(v -> {
            Intent intent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
            intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM);
            intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "اختر نغمة التذكير");
            startActivityForResult(intent, 999);
        });

        btnSave.setOnClickListener(v -> setAlarm());
    }

    private void loadSavedReminder() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String savedMsg = prefs.getString(KEY_MSG, "");
        selectedHour = prefs.getInt(KEY_HOUR, 12);
        selectedMinute = prefs.getInt(KEY_MINUTE, 0);
        String savedTone = prefs.getString(KEY_TONE, "");

        if (!savedMsg.isEmpty()) {
            etMessage.setText(savedMsg);
        }
        tvTime.setText(String.format("الوقت المحدد: %02d:%02d", selectedHour, selectedMinute));

        if (!savedTone.isEmpty()) {
            selectedToneUri = Uri.parse(savedTone);
            tvTone.setText("النغمة: مخصصة (محفوظة)");
        } else {
            tvTone.setText("النغمة: الافتراضية");
        }
    }

    private void saveReminderToPrefs(String msg, String toneStr) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit()
                .putString(KEY_MSG, msg)
                .putInt(KEY_HOUR, selectedHour)
                .putInt(KEY_MINUTE, selectedMinute)
                .putString(KEY_TONE, toneStr)
                .apply();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 999 && resultCode == RESULT_OK && data != null) {
            selectedToneUri = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
            tvTone.setText("تم اختيار نغمة مخصصة");
        }
    }

    private void setAlarm() {
        String msg = etMessage.getText().toString().trim();
        if (msg.isEmpty()) msg = "حان موعد التذكير الآن";

        String toneStr = selectedToneUri != null ? selectedToneUri.toString() : "";
        saveReminderToPrefs(msg, toneStr);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
        calendar.set(Calendar.MINUTE, selectedMinute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DATE, 1);
        }

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("MSG", msg);
        intent.putExtra("TONE", toneStr);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            Toast.makeText(this, "تم حفظ وضبط التذكير بنجاح!", Toast.LENGTH_LONG).show();
        }
    }
}
