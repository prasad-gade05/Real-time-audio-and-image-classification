# Real-time Image and Audio Classification App

This Android application performs real-time image labeling and audio classification. It's a demonstration of using on-device machine learning models for media categorization.

## Features

- **Image Classification:**
  - Select an image from the gallery or capture a new one using the camera.
  - Uses Google's ML Kit to identify objects and scenes in images.
  - Displays a list of labels and their confidence scores.
- **Audio Classification:**
  - Records audio from the device's microphone in real-time.
  - Uses the YAMNet model from TensorFlow Hub to classify audio events.
  - Displays a list of classified audio events and their confidence scores.

## Tech Stack

- **Android SDK:** The native Android development kit.
- **Java:** The primary programming language for the application.
- **Google ML Kit:** Used for the image labeling feature.
- **TensorFlow Lite:** Used for running the YAMNet audio classification model.
- **YAMNet:** A pre-trained deep neural network for audio event classification.

## How to Set Up and Run the Project

1.  **Clone the repository:**
    ```bash
    git clone https://github.com/prasad-gade05/Real-time-audio-and-image-classification.git
    ```
2.  **Open in Android Studio:**
    - Open Android Studio.
    - Click on "Open an existing Android Studio project".
    - Navigate to the cloned repository and select the project.
3.  **Build the project:**
    - Android Studio will automatically sync the Gradle files and download the required dependencies.
    - Once the sync is complete, you can build the project by clicking on `Build > Make Project`.
4.  **Run the application:**
    - Connect an Android device or start an emulator.
    - Click on `Run > Run 'app'`.

## Disclaimer

- The image labeling feature uses the base model provided by Google ML Kit and is subject to its limitations.
- The audio classification feature uses the YAMNet model, which is trained on the AudioSet-YouTube corpus. It can recognize over 500 audio events and its accuracy may vary depending on the input audio.
