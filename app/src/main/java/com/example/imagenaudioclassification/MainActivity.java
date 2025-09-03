package com.example.imagenaudioclassification;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.imagenaudioclassification.supporter.AudioSupporterActivity;
import com.example.imagenaudioclassification.supporter.ImageSupporterActivity;

public class MainActivity extends AppCompatActivity {


    ImageView imageV, imageV2;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        imageV = findViewById(R.id.im2);
        imageV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MainActivity.this, ImageSupporterActivity.class);
                startActivity(intent);
            }
        });

        imageV2 = findViewById(R.id.iv3);
        imageV2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent2 = new Intent(MainActivity.this, AudioSupporterActivity.class);
                startActivity(intent2);
            }
        });
    }
}