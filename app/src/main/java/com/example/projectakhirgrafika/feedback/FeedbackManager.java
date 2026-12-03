package com.example.projectakhirgrafika.feedback;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import androidx.annotation.NonNull;

/**
 * Feedback audio (ToneGenerator) dan haptic (VibrationEffect API 31+) untuk event simulasi.
 */
public final class FeedbackManager {
    private ToneGenerator toneGenerator;
    private final Vibrator vibrator;

    public FeedbackManager(@NonNull Context context) {
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 55);
        } catch (RuntimeException ignored) {
            toneGenerator = null;
        }
        VibratorManager vm = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
        vibrator = vm != null ? vm.getDefaultVibrator() : null;
    }

    public void playBounce() {
        if (toneGenerator != null) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 55);
        }
        vibrate(20L, 80);
    }

    public void playPairEliminated() {
        if (toneGenerator != null) {
            toneGenerator.startTone(ToneGenerator.TONE_PROP_ACK, 120);
        }
        vibrate(45L, 150);
    }

    public void release() {
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
    }

    private void vibrate(long durationMs, int amplitude) {
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude));
        }
    }
}
