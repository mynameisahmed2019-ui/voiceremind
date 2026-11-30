package com.my.voicereminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class AlarmReceiver extends BroadcastReceiver {
    private static Ringtone currentRingtone;
    private static TextToSpeech tts;

    @Override
    public void onReceive(Context context, Intent intent) {
        String msg = intent != null ? intent.getStringExtra("MSG") : null;
        if (msg == null || msg.trim().isEmpty()) {
            msg = "حان موعد التذكير الآن";
        }

        String toneStr = intent != null ? intent.getStringExtra("TONE") : null;
        Uri toneUri = (toneStr != null && !toneStr.isEmpty())
                ? Uri.parse(toneStr)
                : RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);

        stopPreviousMedia();

        if (toneUri != null) {
            currentRingtone = RingtoneManager.getRingtone(context.getApplicationContext(), toneUri);
            if (currentRingtone != null) {
                currentRingtone.play();
            }
        }

        final String finalMsg = msg;
        final Context appCtx = context.getApplicationContext();

        new Handler(Looper.getMainLooper()).postDelayed(() -> speakMessage(appCtx, finalMsg), 1200);

        Intent alertIntent = new Intent(appCtx, ReminderAlertActivity.class);
        alertIntent.putExtra("MSG", finalMsg);
        alertIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        appCtx.startActivity(alertIntent);
    }

    private static void speakMessage(Context ctx, String text) {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }

        tts = new TextToSpeech(ctx, status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                int res = tts.setLanguage(new Locale("ar"));
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts.setLanguage(Locale.getDefault());
                }
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "REMINDER_TTS_ID");
            }
        });
    }

    public static void stopAlertMedia() {
        stopPreviousMedia();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
    }

    private static void stopPreviousMedia() {
        if (currentRingtone != null) {
            if (currentRingtone.isPlaying()) {
                currentRingtone.stop();
            }
            currentRingtone = null;
        }
    }
}
