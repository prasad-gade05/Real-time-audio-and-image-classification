package com.example.imagenaudioclassification.supporter;

import android.Manifest;
import android.content.pm.PackageManager;
import android.media.AudioRecord;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.imagenaudioclassification.R;

import org.tensorflow.lite.support.audio.TensorAudio;
import org.tensorflow.lite.support.label.Category;
import org.tensorflow.lite.task.audio.classifier.AudioClassifier;
import org.tensorflow.lite.task.audio.classifier.Classifications;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class AudioSupporterActivity extends AppCompatActivity {

    // Request code for recording audio permission
    public final static int REQUEST_RECORD_AUDIO = 2033;
    // Path to the TensorFlow Lite audio classification model
    private final String model = "yamnet_classification.tflite";
    // UI components
    protected TextView outputTextView;
    protected TextView specsTextView;
    protected Button startRecordingButton;
    protected Button stopRecordingButton;
    protected ImageView iv2;
    protected LinearLayout l;
    // Probability threshold for classifying audio
    float probabilityThreshold = 0.3f;
    // Audio recording variables
    private AudioRecord audioRecord;
    private TimerTask timerTask;
    private AudioClassifier audioClassifier;
    private TensorAudio tensorAudio;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_audio_supporter);

        // Initialize UI components
        outputTextView = findViewById(R.id.textViewOutput);
        specsTextView = findViewById(R.id.textViewSpec);
        startRecordingButton = findViewById(R.id.buttonStartRecording);
        stopRecordingButton = findViewById(R.id.buttonStopRecording);
        iv2 = findViewById(R.id.sw);
        l = findViewById(R.id.ll);
        l.setVisibility(View.VISIBLE);
        iv2.setVisibility(View.VISIBLE);
        iv2.setImageResource(getResources().getIdentifier("sound", "drawable", getPackageName()));

        // Disable stop recording button initially
        stopRecordingButton.setEnabled(false);

        // Request audio recording permission if not granted
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO);
        }
    }

    // Method invoked when start recording button is clicked
    public void onStartRecording(View view) {
        iv2.setImageResource(getResources().getIdentifier("soundwave", "drawable", getPackageName()));
        iv2.setVisibility(View.VISIBLE);
        l.setVisibility(View.VISIBLE);
        startRecordingButton.setEnabled(false);
        stopRecordingButton.setEnabled(true);
        try {
            // Create an AudioClassifier from the TensorFlow Lite model
            audioClassifier = AudioClassifier.createFromFile(this, model);
            if (audioClassifier != null) {
                tensorAudio = audioClassifier.createInputTensorAudio();

                // Retrieve audio format information and display
                TensorAudio.TensorAudioFormat format = audioClassifier.getRequiredTensorAudioFormat();
                String specs = "Number of channels: " + format.getChannels() + "\n"
                        + "Sample Rate: " + format.getSampleRate();
                specsTextView.setText(specs);

                // Create an AudioRecord instance for recording audio
                audioRecord = audioClassifier.createAudioRecord();
                audioRecord.startRecording();

                // Schedule a task to classify audio at fixed intervals
                timerTask = new TimerTask() {
                    @Override
                    public void run() {
                        int numberOfSamples = tensorAudio.load(audioRecord);
                        List<Classifications> output = audioClassifier.classify(tensorAudio);

                        // Filtering out classifications with low probability
                        List<Category> finalOutput = new ArrayList<>();
                        for (Classifications classifications : output) {
                            for (Category category : classifications.getCategories()) {
                                if (category.getScore() > probabilityThreshold) {
                                    finalOutput.add(category);
                                }
                            }
                        }

                        // Sort the final output by probability score
                        Collections.sort(finalOutput, (o1, o2) -> (int) (o1.getScore() - o2.getScore()));

                        // Format the output for display
                        StringBuilder outputStr = new StringBuilder();
                        for (Category category : finalOutput) {
                            outputStr.append(category.getLabel())
                                    .append(": ").append(Double.parseDouble(new DecimalFormat("0.00").format(category.getScore() * 100))).append("%\n");
                        }

                        // Update UI with classification results
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (finalOutput.isEmpty()) {
                                    outputTextView.setText("Could not classify");
                                } else {
                                    outputTextView.setText(outputStr.toString());
                                }
                            }
                        });
                    }
                };

                // Start the timer task
                new Timer().scheduleAtFixedRate(timerTask, 1, 500);

            } else {
                Log.e("ERROR", "1001 Failed to create AudioClassifier");
                // Handle the error, show a message, or finish the activity if necessary
            }
        } catch (IOException e) {
            e.printStackTrace();
            Log.e("ERROR", "Error creating AudioClassifier from file");
            // Handle the error, show a message, or finish the activity if necessary
        }
    }

    // Method invoked when stop recording button is clicked
    public void onStopRecording(View view) {
        iv2.setImageResource(getResources().getIdentifier("sound", "drawable", getPackageName()));
        iv2.setVisibility(View.VISIBLE);
        startRecordingButton.setEnabled(true);
        stopRecordingButton.setEnabled(false);
        outputTextView.setText("Classification Output:");
        specsTextView.setText("Specification");

        // Cancel the timer task and stop audio recording
        timerTask.cancel();
        audioRecord.stop();
    }
}
