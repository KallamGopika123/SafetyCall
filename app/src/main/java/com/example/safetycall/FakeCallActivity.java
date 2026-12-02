package com.example.safetycall;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class FakeCallActivity extends AppCompatActivity {
    private MediaPlayer audioPlayer;
    private boolean isMuted = false;
    private boolean isSpeaker = false;
    private ImageButton keypadBtn;
    private View keypadLayout;
    private boolean keypadOpen = false;
    private ImageButton muteBtn;
    /* access modifiers changed from: private */
    public int secondsElapsed = 0;
    private ImageButton speakerBtn;
    /* access modifiers changed from: private */
    public Handler timerHandler;
    private Runnable timerRunnable;
    /* access modifiers changed from: private */
    public TextView timerText;

    /* access modifiers changed from: protected */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(128);
        setContentView(R.layout.activity_fake_call);
        SharedPreferences pref = getSharedPreferences("SafeCall", 0);
        String name = pref.getString("name", "Emergency Contact");
        TextView nameView = (TextView) findViewById(R.id.fakeCallName);
        if (nameView != null) {
            nameView.setText(name);
        }
        this.timerText = (TextView) findViewById(R.id.callTimerText);
        this.muteBtn = (ImageButton) findViewById(R.id.muteBtn);
        this.speakerBtn = (ImageButton) findViewById(R.id.speakerBtn);
        this.keypadBtn = (ImageButton) findViewById(R.id.keypadBtn);
        this.keypadLayout = findViewById(R.id.keypadLayout);
        startTimer();
        playEmergencyAudio();
        
        ImageButton endBtn = (ImageButton) findViewById(R.id.fakeEndCallBtn);
        if (endBtn != null) {
            endBtn.setOnClickListener(v -> endCall());
        }
        if (this.muteBtn != null) {
            this.muteBtn.setOnClickListener(this::toggleMute);
        }
        if (this.speakerBtn != null) {
            this.speakerBtn.setOnClickListener(this::toggleSpeaker);
        }
        if (this.keypadBtn != null) {
            this.keypadBtn.setOnClickListener(this::toggleKeypad);
        }
        setupKeypad(pref);
    }

    private void toggleMute(View v) {
        this.isMuted = !this.isMuted;
        if (this.muteBtn != null) {
            this.muteBtn.setImageResource(this.isMuted ? 17301553 : 17301554);
        }
        Toast.makeText(this, this.isMuted ? "Muted" : "Unmuted", Toast.LENGTH_SHORT).show();
    }

    private void toggleSpeaker(View v) {
        this.isSpeaker = !this.isSpeaker;
        if (this.speakerBtn != null) {
            this.speakerBtn.setImageResource(this.isSpeaker ? 17301553 : 17301668);
        }
        Toast.makeText(this, this.isSpeaker ? "Speaker On" : "Speaker Off", Toast.LENGTH_SHORT).show();
    }

    private void toggleKeypad(View v) {
        this.keypadOpen = !this.keypadOpen;
        if (this.keypadLayout != null) {
            this.keypadLayout.setVisibility(this.keypadOpen ? View.VISIBLE : View.GONE);
        }
        if (this.keypadOpen) {
            Toast.makeText(this, "Press 1 = SOS alert  •  Press 2 = Send location", Toast.LENGTH_LONG).show();
        }
    }

    private void setupKeypad(SharedPreferences pref) {
        int[] ids = new int[]{R.id.key1, R.id.key2, R.id.key3, R.id.key4, R.id.key5, R.id.key6, R.id.key7, R.id.key8, R.id.key9, R.id.keyStar, R.id.key0, R.id.keyHash};
        for (int id : ids) {
            View key = findViewById(id);
            if (key != null) {
                key.setOnClickListener(v -> handleKeypadClick(pref, v));
            }
        }
    }

    private void handleKeypadClick(SharedPreferences pref, View v) {
        String tag = (String) v.getTag();
        if ("1".equals(tag)) {
            String phone = pref.getString("contact", "");
            String name = pref.getString("name", "your contact");
            if (!phone.isEmpty()) {
                SmsHelper.sendSMS(this, phone, "🚨 SOS ALERT: I am in danger! Please call the police and come help me immediately!");
                Toast.makeText(this, "🚨 SOS SMS sent to " + name, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "No emergency contact saved!", Toast.LENGTH_SHORT).show();
            }
        } else if ("2".equals(tag)) {
            String phone2 = pref.getString("contact", "");
            String name2 = pref.getString("name", "your contact");
            String location = LocationHelper.getLocation(this);
            if (!phone2.isEmpty()) {
                SmsHelper.sendSMS(this, phone2, "📍 My current location: " + location);
                Toast.makeText(this, "📍 Location sent to " + name2, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "No emergency contact saved!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startTimer() {
        this.timerHandler = new Handler(Looper.getMainLooper());
        this.timerRunnable = new Runnable() {
            @Override
            public void run() {
                secondsElapsed++;
                int m = secondsElapsed / 60;
                int s = secondsElapsed % 60;
                if (timerText != null) {
                    timerText.setText(String.format("%02d:%02d", m, s));
                }
                timerHandler.postDelayed(this, 1000);
            }
        };
        this.timerHandler.postDelayed(this.timerRunnable, 1000);
    }

    private void stopTimer() {
        if (this.timerHandler != null && this.timerRunnable != null) {
            this.timerHandler.removeCallbacks(this.timerRunnable);
        }
    }

    private void playEmergencyAudio() {
        try {
            this.audioPlayer = MediaPlayer.create(this, R.raw.emergency);
            if (this.audioPlayer != null) {
                this.audioPlayer.setLooping(false);
                this.audioPlayer.start();
            }
        } catch (Exception ignored) {
        }
    }

    private void stopAudio() {
        if (this.audioPlayer != null) {
            try {
                if (this.audioPlayer.isPlaying()) {
                    this.audioPlayer.stop();
                }
                this.audioPlayer.release();
            } catch (Exception ignored) {
            }
            this.audioPlayer = null;
        }
    }

    private void endCall() {
        stopTimer();
        stopAudio();
        Intent intent = new Intent(this, SosActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        stopAudio();
    }

    @Override
    public void onBackPressed() {
        Toast.makeText(this, "Press End Call to hang up", Toast.LENGTH_SHORT).show();
    }
}
