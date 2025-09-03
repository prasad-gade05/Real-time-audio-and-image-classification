package com.example.imagenaudioclassification.supporter;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.imagenaudioclassification.R;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;

import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

// Defining the class for the Image Supporter Activity
public class ImageSupporterActivity extends AppCompatActivity {

    // Request codes for picking and capturing images
    private final int REQUEST_PICK_IMG = 1064;
    private final int REQUEST_CAPTURE_IMG = 1065;

    // UI elements
    private ImageView showImg1; // ImageView to display the selected/captured image
    private TextView showOutput; // TextView to display the classification output

    // ML Kit Vision components for image labeling
    private ImageLabeler imageLabeler; // ImageLabeler instance for labeling images

    // File to store the captured image
    private File photoFile;

    // Method called when the activity is created
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_supporter); // Set the layout for the activity

        // Initialize UI elements
        showImg1 = findViewById(R.id.showImg1); // Get the ImageView from the layout
        showOutput = findViewById(R.id.showOutput); // Get the TextView from the layout

        // Create an ImageLabeler with a confidence threshold
        imageLabeler = ImageLabeling.getClient(new ImageLabelerOptions.Builder().setConfidenceThreshold(0.5f).build());

        // Request permission to read external storage if not granted already
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 0);
        }
    }


    // Method called when the user clicks on the button to pick an image from the gallery
    public void onPickImage(View view) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT); // Create an intent to pick an image
        intent.setType("image/*"); // Set the type of data to pick (image)
        startActivityForResult(intent, REQUEST_PICK_IMG); // Start activity to pick an image
    }

    // Method to load a Bitmap from a given Uri
    private Bitmap loadFromUri(Uri uri) {
        Bitmap image = null;
        try {
            Log.d(ImageSupporterActivity.class.getSimpleName(), "DEBUGGING Called load from uri");
            // Check the SDK version for loading images using appropriate method
            if (Build.VERSION.SDK_INT > 27) {
                ImageDecoder.Source source = ImageDecoder.createSource(this.getContentResolver(), uri);
                image = ImageDecoder.decodeBitmap(source);
            } else {
                image = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return image;
    }


    // Method called when the result of an activity is available (e.g., image picking or capturing)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Check if the result is from picking an image
        if (requestCode == REQUEST_PICK_IMG) {
            // Check if the operation was successful
            if (resultCode == RESULT_OK) {
                assert data != null;
                Uri uri = data.getData(); // Get the Uri of the selected image
                Bitmap bitmap = loadFromUri(uri); // Load the image Bitmap from the Uri
                showImg1.setImageBitmap(bitmap); // Display the selected image in ImageView
                runClassification(bitmap); // Run image classification on the selected image
            } else {
                // If the operation was not successful, show a message to the user
                showOutput.setText("Classification Output");
                showImg1.setImageResource(getResources().getIdentifier("img_add3", "drawable", getPackageName()));
                Toast.makeText(this, "Picture wasn't selected!", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_CAPTURE_IMG) {
            // Check if the result is from capturing a new image
            if (resultCode == RESULT_OK) {
                Bitmap bitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath()); // Decode the captured image file into a Bitmap
                bitmap = rotateIfRequired(bitmap); // Rotate the image if required
                showImg1.setImageBitmap(bitmap); // Display the captured image in ImageView
                runClassification(bitmap); // Run image classification on the captured image
            } else {
                // If the operation was not successful, show a message to the user
                showOutput.setText("Classification Output");
                showImg1.setImageResource(getResources().getIdentifier("img_add3", "drawable", getPackageName()));
                Toast.makeText(this, "Picture wasn't taken!", Toast.LENGTH_SHORT).show();
            }
        }
    }


    // Method to run image classification on a given Bitmap
    private void runClassification(Bitmap image) {
        InputImage inputImage = InputImage.fromBitmap(image, 0); // Create an InputImage from the Bitmap
        // Process the input image for classification using ImageLabeler
        imageLabeler.process(inputImage).addOnSuccessListener(new OnSuccessListener<List<ImageLabel>>() {
            @Override
            public void onSuccess(List<ImageLabel> imageLabels) {
                if (imageLabels.size() > 0) {
                    // If labels are detected in the image, build a string with labels and confidence scores
                    StringBuilder builder = new StringBuilder();
                    for (ImageLabel label : imageLabels) {
                        builder.append(label.getText()).append(" : ").append(Double.parseDouble(new DecimalFormat("0.00").format(label.getConfidence() * 100))).append("%\n");
                    }
                    showOutput.setText(builder.toString()); // Display the classification output
                } else {
                    // If no labels are detected, show a message
                    showOutput.setText("Could Not classify Image");
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                e.printStackTrace();
            }
        });
    }

    // Method called when the user clicks on the button to capture a new image
    public void onClickImage(View view) {
        // Create a file to store the captured image
        photoFile = createPhotoFile();
        // Get a content Uri for the file using FileProvider
        Uri fileUri = FileProvider.getUriForFile(this, "com.iago.fileprovider1", photoFile);

        // Create an intent to capture an image
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        intent.putExtra(MediaStore.EXTRA_OUTPUT, fileUri); // Set the output file Uri

        // Start activity to capture an image
        startActivityForResult(intent, REQUEST_CAPTURE_IMG);
    }

    // Method to create a file for storing the captured image
    private File createPhotoFile() {
        // Define the directory to store the image file
        File photofileDir = new File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "ML Image Helper");
        // Create the directory if it doesn't exist
        if (!photofileDir.exists()) {
            photofileDir.mkdirs();
        }
        // Generate a unique file name for the image
        String name = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        // Create the file in the directory with the generated name
        File file = new File(photofileDir.getPath() + File.separator + name);
        return file;
    }

    // Method to rotate the image if required based on Exif information
    private Bitmap rotateIfRequired(Bitmap bitmap) {
        try {
            // Read Exif information from the captured image file
            ExifInterface exifInterface = new ExifInterface(photoFile.getAbsolutePath());
            // Get the orientation attribute from Exif
            int orientation = exifInterface.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED);

            // Rotate the image based on orientation
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                return rotateImage(bitmap, 90f);
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                return rotateImage(bitmap, 180f);
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                return rotateImage(bitmap, 270f);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bitmap;
    }

    // Method to rotate the image by a specified angle
    private Bitmap rotateImage(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle); // Set the rotation angle
        // Create a new rotated Bitmap from the source Bitmap using the matrix transformation
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }
}
