package com.example.asynctaskapp;

import android.Manifest;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private TextView statusText;
    private TextView boundText;
    private ProgressBar progressBar;
    private BoundCountingService boundService;
    private boolean isBound;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService asyncExecutor = Executors.newSingleThreadExecutor();

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            BoundCountingService.LocalBinder binder = (BoundCountingService.LocalBinder) service;
            boundService = binder.getService();
            isBound = true;
            updateBoundCount();
            setStatus("Bound service connected. Tap again to refresh the current count.");
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
            boundService = null;
            boundText.setText("Bound service: disconnected");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestNotificationPermissionIfNeeded();
        setContentView(buildContentView());
    }

    private View buildContentView() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(0xFFF7F9F6);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(28));
        scrollView.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        TextView title = new TextView(this);
        title.setText("AsyncTask App");
        title.setTextColor(0xFF17211F);
        title.setTextSize(28);
        title.setGravity(Gravity.START);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Lab 5: background service, foreground service, bound service, AsyncTask, and async UI updates.");
        subtitle.setTextColor(0xFF43524D);
        subtitle.setTextSize(15);
        subtitle.setPadding(0, dp(8), 0, dp(18));
        root.addView(subtitle);

        root.addView(button("Start Background Task", R.drawable.button_primary, view -> {
            startService(new Intent(this, BackgroundCountingService.class));
            setStatus("Background service started. Watch Logcat for BackgroundCountingService progress.");
        }));

        root.addView(button("Start Foreground Service", R.drawable.button_secondary, view -> {
            Intent intent = new Intent(this, ForegroundCountingService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            } else {
                startService(intent);
            }
            setStatus("Foreground service started with a live notification.");
        }));

        root.addView(button("Bind to Service", R.drawable.button_primary, view -> {
            if (!isBound) {
                bindService(new Intent(this, BoundCountingService.class), connection, Context.BIND_AUTO_CREATE);
                setStatus("Binding to service...");
            } else {
                updateBoundCount();
                setStatus("Bound service count refreshed asynchronously.");
            }
        }));

        root.addView(button("Run AsyncTask Calculation", R.drawable.button_secondary, view -> {
            new CountingAsyncTask().execute(20);
        }));

        root.addView(button("Run Async UI Task", R.drawable.button_primary, view -> runAsyncUiTask()));

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(18)
        );
        progressParams.setMargins(0, dp(18), 0, dp(12));
        root.addView(progressBar, progressParams);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundResource(R.drawable.status_panel);
        root.addView(panel, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        statusText = new TextView(this);
        statusText.setText("Ready.");
        statusText.setTextColor(0xFF17211F);
        statusText.setTextSize(16);
        panel.addView(statusText);

        boundText = new TextView(this);
        boundText.setText("Bound service: disconnected");
        boundText.setTextColor(0xFF43524D);
        boundText.setTextSize(15);
        boundText.setPadding(0, dp(10), 0, 0);
        panel.addView(boundText);

        return scrollView;
    }

    private Button button(String text, int backgroundRes, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(text);
        button.setTextColor(0xFFFFFFFF);
        button.setTextSize(16);
        button.setGravity(Gravity.CENTER);
        button.setBackgroundResource(backgroundRes);
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, dp(8), 0, dp(4));
        button.setLayoutParams(params);
        return button;
    }

    private void updateBoundCount() {
        if (boundService == null) {
            return;
        }
        asyncExecutor.execute(() -> {
            int count = boundService.getCurrentCount();
            mainHandler.post(() -> boundText.setText(String.format(Locale.US, "Bound service count: %d", count)));
        });
    }

    private void runAsyncUiTask() {
        progressBar.setProgress(0);
        setStatus("Async UI task running...");
        asyncExecutor.execute(() -> {
            for (int i = 1; i <= 10; i++) {
                sleep(250);
                int progress = i * 10;
                mainHandler.post(() -> progressBar.setProgress(progress));
            }
            mainHandler.post(() -> setStatus("Async UI task complete."));
        });
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
        }
    }

    private void setStatus(String message) {
        statusText.setText(message);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    protected void onDestroy() {
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
        asyncExecutor.shutdownNow();
        super.onDestroy();
    }

    private class CountingAsyncTask extends AsyncTask<Integer, Integer, String> {
        @Override
        protected void onPreExecute() {
            progressBar.setProgress(0);
            setStatus("AsyncTask counting...");
        }

        @Override
        protected String doInBackground(Integer... values) {
            int limit = values[0];
            for (int i = 1; i <= limit; i++) {
                sleep(120);
                publishProgress((int) ((i / (float) limit) * 100));
            }
            return "AsyncTask complete: counted to " + limit;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            progressBar.setProgress(values[0]);
        }

        @Override
        protected void onPostExecute(String result) {
            setStatus(result);
        }
    }
}
