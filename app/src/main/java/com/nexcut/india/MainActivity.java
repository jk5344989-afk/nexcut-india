package com.nexcut.india;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.SeekBar;
import android.widget.Toast;

public class MainActivity extends Activity {

    private VideoView videoView;
    private TextView status;
    private SeekBar timeline;

    private final int PICK_VIDEO = 100;
    private final android.os.Handler handler =
        new android.os.Handler();

    private final Runnable updater = new Runnable() {
        @Override
        public void run() {
            if (videoView != null && videoView.isPlaying()) {
                timeline.setMax(
                    Math.max(1, videoView.getDuration())
                );
                timeline.setProgress(videoView.getCurrentPosition());
                handler.postDelayed(this, 500);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 30, 24, 24);
        root.setBackgroundColor(Color.rgb(10, 12, 24));

        TextView title = new TextView(this);
        title.setText("NEXCUT INDIA");
        title.setTextSize(27);
        title.setTextColor(Color.rgb(170, 130, 255));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView heading = new TextView(this);
        heading.setText("Professional Video Editor");
        heading.setTextSize(18);
        heading.setTextColor(Color.WHITE);
        heading.setPadding(0, 25, 0, 15);
        root.addView(heading);

        videoView = new VideoView(this);
        root.addView(videoView,
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 260
            )
        );

        status = new TextView(this);
        status.setText("Import your video to begin");
        status.setTextColor(Color.LTGRAY);
        status.setPadding(0, 15, 0, 15);
        root.addView(status);

        Button importButton = new Button(this);
        importButton.setText("Import Video");
        root.addView(importButton);

        Button playButton = new Button(this);
        playButton.setText("Play / Pause");
        root.addView(playButton);

        TextView timelineTitle = new TextView(this);
        timelineTitle.setText("Video Timeline");
        timelineTitle.setTextColor(Color.WHITE);
        timelineTitle.setPadding(0, 20, 0, 5);
        root.addView(timelineTitle);

        timeline = new SeekBar(this);
        root.addView(timeline);

        setContentView(root);

        importButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                Intent.ACTION_OPEN_DOCUMENT
            );
            intent.setType("video/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
            );
            startActivityForResult(intent, PICK_VIDEO);
        });

        playButton.setOnClickListener(v -> {
            if (videoView.isPlaying()) {
                videoView.pause();
                handler.removeCallbacks(updater);
            } else if (videoView.getDuration() > 0) {
                videoView.start();
                handler.post(updater);
            } else {
                Toast.makeText(this,
                    "Please import a video first",
                    Toast.LENGTH_SHORT).show();
            }
        });

        videoView.setOnPreparedListener(mp -> {
            status.setText("Video ready");
            timeline.setMax(videoView.getDuration());
        });

        timeline.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar, int progress, boolean user
                ) {
                    if (user && videoView.getDuration() > 0) {
                        videoView.seekTo(progress);
                    }
                }

                public void onStartTrackingTouch(SeekBar bar) {}

                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_VIDEO &&
            resultCode == RESULT_OK && data != null) {

            Uri uri = data.getData();

            try {
                getContentResolver().takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
            } catch (Exception ignored) {}

            videoView.setVideoURI(uri);
            status.setText("Loading video...");
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(updater);
        super.onDestroy();
    }
}
