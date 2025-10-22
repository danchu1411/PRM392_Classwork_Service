package com.example.prm392_classwork_service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

public class MusicBackgroundService extends Service {
    private static final String TAG = "MusicBackgroundService";
    private MediaPlayer mediaPlayer;
    public static final String ACTION_PLAY = "com.example.prm392_classwork_service.action.PLAY_MUSIC";
    public static final String ACTION_STOP = "com.example.prm392_classwork_service.action.STOP_MUSIC";

    private static final String CHANNEL_ID = "MusicPlayerChannel";
    private static final int NOTIFICATION_ID = 1;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate: Service created");
        createNotificationChannel();
        mediaPlayer = MediaPlayer.create(this, R.raw.myMusicBackground);
        if (mediaPlayer != null) {
            mediaPlayer.setLooping(true);
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand: Service started");

        if (intent != null) {
            String action = intent.getAction();
            if (action != null) {
                switch (action) {
                    case ACTION_PLAY:
                        startForeground(NOTIFICATION_ID, buildNotification());
                        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                            mediaPlayer.start();
                            Toast.makeText(this, "Music Playing", Toast.LENGTH_SHORT).show();
                            Log.d(TAG, "Music Started");
                        }
                        break;
                    case ACTION_STOP:
                        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                            mediaPlayer.pause();
                            mediaPlayer.seekTo(0);
                            stopForeground(true);
                            stopSelf(); // Dừng service
                            Toast.makeText(this, "Music Stopped", Toast.LENGTH_SHORT).show();
                            Log.d(TAG, "Music Stopped");
                        } else {
                            stopSelf();
                        }
                        break;
                }
            }
        }

        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        Log.d(TAG, "onDestroy: Service destroyed");
        Toast.makeText(this, "Music Service Destroyed", Toast.LENGTH_SHORT).show();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null; // Chúng ta không sử dụng bound service ở đây
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "Music Player Channel",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    private Notification buildNotification() {
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this,
                0, notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Music Player")
                .setContentText("Playing background music...")
                .setSmallIcon(R.drawable.ic_launcher_foreground) // Thay bằng icon của bạn
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW) // Đặt độ ưu tiên thấp
                .build();
    }
}
