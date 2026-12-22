
package com.nexcut.india;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class EditorActivity extends Activity {

    private VideoView videoView;
    private TextView status;
    private static final int PICK_VIDEO = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 25, 20, 20);
        root.setBackgroundColor(Color.rgb(18, 18, 24));

        TextView title = new TextView(this);
        title.setText("NEXCUT INDIA");
        title.setTextSize(26);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Professional Video Editor");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        videoView = new VideoView(this);
        LinearLayout.LayoutParams videoParams =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 280);
        videoParams.topMargin = 25;
        root.addView(videoView, videoParams);

        status = new TextView(this);
        status.setText("Import a video to start editing");
        status.setTextColor(Color.WHITE);
        status.setPadding(0, 20, 0, 20);
        root.addView(status);

        Button importButton = new Button(this);
        importButton.setText("IMPORT VIDEO");
        root.addView(importButton);

        Button playButton = new Button(this);
        playButton.setText("PLAY / PAUSE");
        root.addView(playButton);

        importButton.setOnClickListener(v -> openVideoPicker());

        playButton.setOnClickListener(v -> {
            if (videoView.isPlaying()) {
                videoView.pause();
            } else if (videoView.getDuration() > 0) {
                videoView.start();
            }
        });

        setContentView(root);
    }

    private void openVideoPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("video/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, PICK_VIDEO);
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_VIDEO &&
                resultCode == RESULT_OK && data != null) {

            Uri videoUri = data.getData();

            if (videoUri != null) {
                videoView.setVideoURI(videoUri);
                status.setText("Video imported successfully");

                videoView.setOnPreparedListener(mp -> {
                    status.setText("Video ready to edit");
                });
            }
        }
    }
}
