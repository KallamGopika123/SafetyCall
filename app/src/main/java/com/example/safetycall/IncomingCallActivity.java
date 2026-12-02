package com.example.safetycall;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * IncomingCallActivity — Shows the incoming call screen, handles ringtone and vibration.
 */
public class IncomingCallActivity extends AppCompatActivity {

    private MediaPlayer ringtonePlayer;
    private Vibrator    vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // These flags make the activity pop over the lock screen and wake the screen.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED   |
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON     |
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON     |
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        );

        setContentView(R.layout.activity_incoming_call);

        // Display saved contact name
        SharedPreferences pref = getSharedPreferences("SafeCall", MODE_PRIVATE);
        String name = pref.getString("name", "Emergency Contact");
        TextView nameView = findViewById(R.id.incomingName);
        if (nameView != null) nameView.setText(name);

        startPulseAnimation();
        playRingtone();
        startVibration();

        ImageButton acceptBtn = findViewById(R.id.acceptBtn);
        if (acceptBtn != null) acceptBtn.setOnClickListener(v -> acceptCall());

        ImageButton rejectBtn = findViewById(R.id.rejectBtn);
        if (rejectBtn != null) rejectBtn.setOnClickListener(v -> rejectCall());
    }

    private void acceptCall() {
        stopRingtone();
        stopVibration();
        startActivity(new Intent(this, FakeCallActivity.class));
        finish();
    }

    private void rejectCall() {
        stopRingtone();
        stopVibration();
        Intent intent = new Intent(this, SosActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void playRingtone() {
        try {
            Uri ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
            ringtonePlayer = new MediaPlayer();
            ringtonePlayer.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            ringtonePlayer.setDataSource(this, ringtoneUri);
            ringtonePlayer.setLooping(true);
            ringtonePlayer.prepare();
            ringtonePlayer.start();
        } catch (Exception e) {
            // Ringtone unavailable — silent fallback
        }
    }

    private void stopRingtone() {
        if (ringtonePlayer != null) {
            try {
                if (ringtonePlayer.isPlaying()) ringtonePlayer.stop();
                ringtonePlayer.release();
            } catch (Exception ignored) {}
            ringtonePlayer = null;
        }
    }

    private void startVibration() {
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(new long[]{0, 800, 600, 800, 600}, 0);
        }
    }

    private void stopVibration() {
        if (vibrator != null) { vibrator.cancel(); vibrator = null; }
    }

    private void startPulseAnimation() {
        android.view.View ring = findViewById(R.id.incomingPulseRing);
        if (ring == null) return;
        AlphaAnimation pulse = new AlphaAnimation(0.15f, 0.6f);
        pulse.setDuration(700);
        pulse.setRepeatMode(Animation.REVERSE);
        pulse.setRepeatCount(Animation.INFINITE);
        ring.startAnimation(pulse);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopRingtone();
        stopVibration();
    }

    @Override
    public void onBackPressed() {
        // Block back — user must Accept or Reject
    }
}
