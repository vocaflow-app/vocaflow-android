package com.vocaflow.widget;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import java.util.Locale;

public class SpeakReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        final String w = i.getStringExtra("word");
        if (w == null || w.trim().isEmpty()) return;

        final PendingResult r = goAsync();
        final TextToSpeech[] t = { null };
        t[0] = new TextToSpeech(c.getApplicationContext(), status -> {
            if (status == TextToSpeech.SUCCESS && t[0] != null) {
                t[0].setLanguage(Locale.US);
                t[0].setSpeechRate(0.88f);
                t[0].setOnUtteranceProgressListener(new UtteranceProgressListener() {
                    @Override public void onStart(String utteranceId) {}

                    @Override
                    public void onDone(String utteranceId) {
                        cleanup(t[0], r);
                    }

                    @Override
                    public void onError(String utteranceId) {
                        cleanup(t[0], r);
                    }
                });
                int res = t[0].speak(w.trim(), TextToSpeech.QUEUE_FLUSH, null, "vf-word");
                if (res != TextToSpeech.SUCCESS) {
                    cleanup(t[0], r);
                }
            } else {
                cleanup(t[0], r);
            }
        });
    }

    private void cleanup(TextToSpeech tts, PendingResult r) {
        try {
            if (tts != null) tts.shutdown();
        } catch (Exception ignored) {}
        try {
            r.finish();
        } catch (Exception ignored) {}
    }
}
