package com.hegocoreplay.care;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;

public class PlayerActivity extends Activity {
    VideoView video; int posisi;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        FrameLayout root = new FrameLayout(this);
        video = new VideoView(this);
        root.addView(video, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        setContentView(root);
        MediaController c = new MediaController(this);
        c.setAnchorView(video);
        video.setMediaController(c);
        video.setVideoURI(getIntent().getData());
        video.start();
    }

    @Override protected void onPause() { posisi = video.getCurrentPosition(); super.onPause(); }

    @Override protected void onResume() { super.onResume(); if (posisi > 0) { video.seekTo(posisi); video.start(); } }
}
