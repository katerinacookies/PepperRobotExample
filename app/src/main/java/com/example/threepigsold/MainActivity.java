package com.example.threepigsold;

import android.content.res.AssetFileDescriptor;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.aldebaran.qi.Consumer;
import com.aldebaran.qi.sdk.QiContext;
import com.aldebaran.qi.sdk.QiSDK;
import com.aldebaran.qi.sdk.RobotLifecycleCallbacks;
import com.aldebaran.qi.sdk.builder.AnimateBuilder;
import com.aldebaran.qi.sdk.builder.AnimationBuilder;
import com.aldebaran.qi.sdk.object.actuation.Animate;
import com.aldebaran.qi.sdk.object.actuation.Animation;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements RobotLifecycleCallbacks {
    private QiContext qiContext;
    private List<String> audioFiles = new ArrayList<>();
    private int currentAudioIndex = 0;
    private MediaPlayer mediaPlayer;
    private ImageView pigImageView;
    private LinearLayout quizLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        pigImageView = (ImageView) findViewById(R.id.pigImage);
        quizLayout = (LinearLayout) findViewById(R.id.quizLayout);

        setupAudio();
        setupQuizButtons();
        QiSDK.register(this, this);
    }

    @Override
    public void onRobotFocusGained(QiContext context) {
        this.qiContext = context;
        Log.i("PigsDebug", "ROBOT IS CONNECTED");

        //runAnimation(R.raw.tryy);

        // Start the audio chain of the story
        playNextAudio();
    }

    private void playNextAudio() {
        if (currentAudioIndex >= audioFiles.size()) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (pigImageView != null) pigImageView.setVisibility(View.GONE);
                    if (quizLayout != null) quizLayout.setVisibility(View.VISIBLE);
                }
            });
            return;
        }

        final int step = currentAudioIndex;
        final String fileName = audioFiles.get(step);

        // --- 1. UI UPDATES (images, buttons, background) ---
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                View rootView = findViewById(android.R.id.content);
                if (step == 0) {
                    pigImageView.setImageResource(R.drawable.leavinghome);
                    rootView.setBackgroundColor(Color.WHITE);
                } else if (step == 2) {
                    pigImageView.setImageResource(R.drawable.buildinghouses);
                } else if (step == 6) {
                    pigImageView.setImageResource(R.drawable.badwolf);
                    // Set background to dark red for the wolf
                    rootView.setBackgroundColor(Color.parseColor("#420000"));
                } else if (step == 12) {
                    pigImageView.setImageResource(R.drawable.runfromwolf);
                    rootView.setBackgroundColor(Color.WHITE);
                } else if (step == 26) {
                    pigImageView.setImageResource(R.drawable.allinhouse);
                } else if (step == 27) {
                    pigImageView.setImageResource(R.drawable.wolfrun);
                }
            }
        });

        // --- 2. ANIMATIONS (movements) ---
        // Using custom animations saved in res/raw
        if (step == 0) {
            runAnimation(R.raw.talk);
        } else if (step == 1){
            runAnimation(R.raw.oldestpig);
        }
        else if (step == 2) {
            runAnimation(R.raw.requestmaterials);
        } else if (step == 3) {
            runAnimation(R.raw.oldbuiltahouse);
        } else if (step == 4) {
            runAnimation(R.raw.requestmaterials);
        } else if (step == 5) {
            runAnimation(R.raw.badwolf);
        } else if (step == 6) {
            runAnimation(R.raw.tryy);
        } else if (step == 27) {
            runAnimation(R.raw.tryy);
        }

        // --- 3. AUDIO PLAYBACK ---
        try {
            releaseMediaPlayer();
            mediaPlayer = new MediaPlayer();
            AssetFileDescriptor afd = getAssets().openFd(fileName);
            mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            afd.close();
            mediaPlayer.prepare();
            mediaPlayer.start();

            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    currentAudioIndex++;
                    playNextAudio();
                }
            });
        } catch (Exception e) {
            Log.e("PigsDebug", "Audio error at step " + step + ": " + e.getMessage());
            currentAudioIndex++;
            playNextAudio();
        }
    }

    private void setupQuizButtons() {
        Button btn3 = (Button) findViewById(R.id.btn3); //
        if(btn3 != null) {
            btn3.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    runAnimation(R.raw.tryy); // Pepper celebrates on right btn click
                    Toast.makeText(MainActivity.this, "БРАВО! Тухлената къща е най-здрава!", Toast.LENGTH_LONG).show();
                }
            });
        }
        // TODO: listeners for btn1 and btn2 with "try again" moves
    }

    private void runAnimation(final int animationPath) {
        if (qiContext == null) {
            Log.e("PigsDebug", "Cannot move: No QiContext");
            return;
        }

        // Build the animation from the path string
        AnimationBuilder.with(qiContext)
                .withResources(animationPath)
                .buildAsync()
                .andThenConsume(new Consumer<Animation>() {
                    @Override
                    public void consume(Animation animation) {
                        // Once built, we create the Animate action
                        AnimateBuilder.with(qiContext)
                                .withAnimation(animation)
                                .buildAsync()
                                .andThenConsume(new Consumer<Animate>() {
                                    @Override
                                    public void consume(Animate animate) {
                                        // 'run' is more forceful than 'async().run()'
                                        // It tells Pepper: Do this NOW.
                                        animate.run();
                                    }
                                });
                    }
                });
    }

    private void setupAudio() {
        audioFiles.clear();
        audioFiles.add("robot/АПрасета1.wav"); audioFiles.add("robot/АПрасенца2.wav");
        audioFiles.add("robot/АПрасета3.wav"); audioFiles.add("robot/АПрасета4.wav");
        audioFiles.add("robot/Прасета5.wav"); audioFiles.add("robot/АПрасета6.wav");
        audioFiles.add("robot/АПрасета7.wav"); audioFiles.add("robot/АПрасета8.wav");
        audioFiles.add("robot/АПрасета9.wav"); audioFiles.add("robot/АПрасета10.wav");
        audioFiles.add("robot/АПрасета11.wav"); audioFiles.add("robot/Пухпрах.wav");
        audioFiles.add("robot/АПрасетатича.wav"); audioFiles.add("robot/АПрасета12.wav");
        audioFiles.add("robot/АПрасета13.wav"); audioFiles.add("robot/АПрасета14.wav");
        audioFiles.add("robot/АПрасета7.wav"); audioFiles.add("robot/АПрасета8.wav");
        audioFiles.add("robot/АПрасета9.wav"); audioFiles.add("robot/АПрасета10.wav");
        audioFiles.add("robot/АПрасета11.wav"); audioFiles.add("robot/Пухпрах.wav");
        audioFiles.add("robot/АПрасетатича.wav"); audioFiles.add("robot/АПрасета19.wav");
        audioFiles.add("robot/АПрасета20.wav"); audioFiles.add("robot/АПрасета21.wav");
        audioFiles.add("robot/АПрасета22.wav"); audioFiles.add("robot/АПрасетапредпосл.wav");
        audioFiles.add("robot/АПРасетакрай.wav");
    }

    @Override public void onRobotFocusLost() { this.qiContext = null; }
    @Override public void onRobotFocusRefused(String reason) { }
    @Override protected void onDestroy() { QiSDK.unregister(this, this); super.onDestroy(); }
    private void releaseMediaPlayer() { if (mediaPlayer != null) { mediaPlayer.release(); mediaPlayer = null; } }
}