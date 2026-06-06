package com.example.asynctaskapp;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class BoundCountingService extends Service {
    private final IBinder binder = new LocalBinder();
    private final AtomicInteger currentCount = new AtomicInteger(0);
    private ExecutorService executorService;

    public class LocalBinder extends Binder {
        BoundCountingService getService() {
            return BoundCountingService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        executorService = Executors.newSingleThreadExecutor();
        executorService.execute(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                currentCount.incrementAndGet();
                sleep(1000);
            }
        });
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public int getCurrentCount() {
        return currentCount.get();
    }

    @Override
    public void onDestroy() {
        executorService.shutdownNow();
        super.onDestroy();
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
