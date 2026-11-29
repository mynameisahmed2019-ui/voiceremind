package com.my.voicereminder;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Locale;

public class AlarmActivity extends Activity {
    private MediaPlayer mediaPlayer;
    private TextToSpeech tts;
    private Handler handler = new Handler();
    private String message;
    private boolean isStopped = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);

        message = getIntent().getStringExtra("MSG");
        String toneStr = getIntent().getStringExtra("TONE");

        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (audioManager != null) {
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC,
                    audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC), 0);
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.parseColor("#B71C1C"));
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(60, 60, 60, 60);

        TextView tvAlert = new TextView(this);
        tvAlert.setText(message);
        tvAlert.setTextColor(Color.WHITE);
        tvAlert.setTextSize(34);
        tvAlert.setGravity(Gravity.CENTER);
        layout.addView(tvAlert);

        Button btnStop = new Button(this);
        btnStop.setText("إيقاف التنبيه");
        btnStop.setTextSize(22);
        btnStop.setPadding(40, 30, 40, 30);
        layout.addView(btnStop);

        setContentView(layout);

        try {
            Uri toneUri = (toneStr != null && !toneStr.isEmpty()) ? Uri.parse(toneStr) : null;
            if (toneUri != null) {
                mediaPlayer = MediaPlayer.create(this, toneUri);
                if (mediaPlayer != null) {
                    mediaPlayer.setLooping(true);
                    mediaPlayer.setVolume(0.35f, 0.35f);
                    mediaPlayer.start();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("ar"));
                tts.setSpeechRate(0.95f);
                speakRepeatedly();
            }
        });

        btnStop.setOnClickListener(v -> stopAlarm());
    }

    private void speakRepeatedly() {
        if (isStopped) return;
        tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "ALARM_TTS");
        handler.postDelayed(this::speakRepeatedly, 6000);
    }

    private void stopAlarm() {
        isStopped = true;
        handler.removeCallbacksAndMessages(null);
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
        }
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        finish();
    }

    @Override
    protected void onDestroy() {
        stopAlarm();
        super.onDestroy();
    }
}
