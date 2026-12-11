package com.odishalandrecords.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.concurrent.TimeUnit;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Fire one notification immediately after boot
            OneTimeWorkRequest immediateWork = new OneTimeWorkRequest.Builder(
                NewsNotificationWorker.class)
                .build();
            WorkManager.getInstance(context).enqueue(immediateWork);

            // Re-schedule the periodic 30-min notifications
            PeriodicWorkRequest newsWork = new PeriodicWorkRequest.Builder(
                NewsNotificationWorker.class, 30, TimeUnit.MINUTES)
                .setInitialDelay(30, TimeUnit.MINUTES)
                .build();

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "odisha_news_notifications",
                ExistingPeriodicWorkPolicy.UPDATE,
                newsWork
            );
        }
    }
}
