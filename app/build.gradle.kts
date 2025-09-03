plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.imagenaudioclassification"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.imagenaudioclassification"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures{
        viewBinding =true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {

    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    //Image classification dependency
    implementation("com.google.mlkit:image-labeling:17.0.7")

    //audio classification
    implementation("org.tensorflow:tensorflow-lite-task-audio:0.2.0")

    //gif
    implementation("pl.droidsonroids.gif:android-gif-drawable:1.2.28")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}