package com.example.prm392_classwork_service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class DownloadBackgroundService extends Service {
    private static final String TAG = "DownloadBackgroundService";

    public static final String ACTION_DOWNLOAD_IMAGE = "com.example.prm392_classwork_service.action.DOWNLOAD_IMAGE";
    public static final String EXTRA_IMAGE_URL = "com.example.prm392_classwork_service.extra.IMAGE_URL";
    public static final String ACTION_DOWNLOAD_COMPLETE = "com.example.prm392_classwork_service.action.DOWNLOAD_COMPLETE";
    public static final String EXTRA_FILE_PATH = "com.example.prm392_classwork_service.extra.FILE_PATH";
    public static final String EXTRA_DOWNLOAD_STATUS = "com.example.prm392_classwork_service.extra.DOWNLOAD_STATUS";

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "onCreate");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "onStartCommand");

        if (intent != null && ACTION_DOWNLOAD_IMAGE.equals(intent.getAction())) {
            final String imageUrl = intent.getStringExtra(EXTRA_IMAGE_URL);
            if (imageUrl != null) {
                startDownload(imageUrl, startId);
            } else {
                Log.e(TAG, "Image URL is null in intent.");
                sendDownloadCompleteBroadcast(null, false);
                stopSelf(startId);
            }
        } else {
            Log.d(TAG, "Service started with unexpected action or null intent.");
            stopSelf(startId);
        }

        return START_NOT_STICKY; // Service sẽ không tự khởi động lại nếu bị hệ thống giết
    }

    private void startDownload(final String imageUrl, final int startId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                File downloadedFile = null;
                boolean success = false;
                try {
                    URL url = new URL(imageUrl);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setDoInput(true);
                    connection.connect();

                    InputStream input = connection.getInputStream();
                    String fileName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
                    if (fileName.isEmpty() || !fileName.contains(".")) { // Basic check for file extension
                        fileName = "downloaded_image_" + System.currentTimeMillis() + ".jpg"; // Default
                    }

                    // Lưu file vào cache directory của ứng dụng
                    File cacheDir = getApplicationContext().getCacheDir();
                    downloadedFile = new File(cacheDir, fileName);
                    FileOutputStream output = new FileOutputStream(downloadedFile);

                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = input.read(buffer)) != -1) {
                        output.write(buffer, 0, bytesRead);
                    }
                    output.flush();
                    output.close();
                    input.close();
                    connection.disconnect();

                    Log.d(TAG, "Image downloaded to: " + downloadedFile.getAbsolutePath());
                    success = true;

                } catch (IOException e) {
                    Log.e(TAG, "Error downloading image: " + e.getMessage());
                    e.printStackTrace();
                } finally {
                    sendDownloadCompleteBroadcast(downloadedFile != null ? downloadedFile.getAbsolutePath() : null, success);
                    stopSelf(startId); // Dừng service sau khi hoàn thành hoặc thất bại
                }
            }
        }).start();
    }

    private void sendDownloadCompleteBroadcast(String filePath, boolean success) {
        Intent broadcastIntent = new Intent(ACTION_DOWNLOAD_COMPLETE);
        broadcastIntent.putExtra(EXTRA_FILE_PATH, filePath);
        broadcastIntent.putExtra(EXTRA_DOWNLOAD_STATUS, success);
        LocalBroadcastManager.getInstance(this).sendBroadcast(broadcastIntent);
        Log.d(TAG, "Download complete broadcast sent. Success: " + success + ", Path: " + filePath);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
