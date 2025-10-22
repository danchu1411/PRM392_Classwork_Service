package com.example.prm392_classwork_service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager; // Giữ lại nếu cần cho các mục đích khác

import com.bumptech.glide.Glide; // Import Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import java.io.File;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private EditText imageUrlEditText;
    private Button downloadButton;
    private ImageView imageView;
    private Button playMusicButton;
    private Button stopMusicButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imageUrlEditText = findViewById(R.id.imageUrlEditText);
        downloadButton = findViewById(R.id.downloadButton);
        imageView = findViewById(R.id.imageView);
        playMusicButton = findViewById(R.id.playMusicButton);
        stopMusicButton = findViewById(R.id.stopMusicButton);

        downloadButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String imageUrl = imageUrlEditText.getText().toString().trim();
                if (!imageUrl.isEmpty()) {
                    loadImageWithGlide(imageUrl);
                } else {
                    Toast.makeText(MainActivity.this, "Please enter an image URL", Toast.LENGTH_SHORT).show();
                }
            }
        });

        playMusicButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startMusicService();
            }
        });

        stopMusicButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopMusicService();
            }
        });

        imageUrlEditText.setText("https://images.unsplash.com/photo-1549490214-9f79b29e083c?q=80&w=2940&auto=format&fit=crop&ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D");
    }

    private void loadImageWithGlide(String imageUrl) {
        Glide.with(this)
                .load(imageUrl)
                .apply(new RequestOptions()
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_background)
                        .diskCacheStrategy(DiskCacheStrategy.ALL))
                .into(imageView);

        Toast.makeText(this, "Starting image load with Glide for: " + imageUrl, Toast.LENGTH_SHORT).show();
    }

    private void startMusicService() {
        Intent serviceIntent = new Intent(this, MusicBackgroundService.class);
        serviceIntent.setAction(MusicBackgroundService.ACTION_PLAY);
        startService(serviceIntent);
        Toast.makeText(this, "Starting Music Service", Toast.LENGTH_SHORT).show();
    }

    private void stopMusicService() {
        Intent serviceIntent = new Intent(this, MusicBackgroundService.class);
        serviceIntent.setAction(MusicBackgroundService.ACTION_STOP);
        startService(serviceIntent); // Gửi lệnh stop đến service
        // Hoặc: stopService(serviceIntent); // Dừng service hoàn toàn, nhưng action STOP trong service xử lý tốt hơn
        Toast.makeText(this, "Stopping Music Service", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Đảm bảo dừng service khi Activity bị hủy để tránh rò rỉ bộ nhớ
        stopMusicService();
    }
}
