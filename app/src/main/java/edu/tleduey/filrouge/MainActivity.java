package edu.tleduey.filrouge;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.AnimationDrawable;
import android.os.Build;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        askNotificationPermission();

        ImageView image = findViewById(R.id.imageView);
        image.setBackgroundResource(R.drawable.rotation_animation);
        AnimationDrawable animation = (AnimationDrawable) image.getBackground();
        animation.start();

        findViewById(R.id.goDefault).setOnClickListener(clic -> {
            lancerControlActivity(0);
        });

        findViewById(R.id.option1).setOnClickListener(clic -> {
            lancerControlActivity(1);
        });
    }

    private void lancerControlActivity(int fragmentIndex) {
        Intent intent = new Intent(this, ControlActivity.class);
        intent.putExtra("startMenu", fragmentIndex);
        startActivity(intent);
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
        }
    }
}
