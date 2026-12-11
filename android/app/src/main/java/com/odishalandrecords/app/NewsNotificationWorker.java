package com.odishalandrecords.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class NewsNotificationWorker extends Worker {

    private static final String CHANNEL_ID = "odisha_land_news";
    private static final int NOTIFICATION_ID = 1001;

    private static final String[] NEWS_TITLES = {
        "✨ New land scheme announced for farmers in Odisha",
        "📋 RoR digitization completed for 15 more districts",
        "🌾 PM-KISAN 16th installment date announced",
        "⚠️ Revenue department issues new mutation guidelines",
        "💰 Land price revision notified for urban areas",
        "🏠 Housing scheme plots allotment begins in 5 districts",
        "📄 Online land conversion process now available",
        "✔️ Bhulekh portal updated with latest RoR data",
        "📅 Last date for land tax payment extended",
        "📱 Mobile app now supports offline record viewing",
        "🌾 Crop insurance registration deadline approaching",
        "⚙️ Land survey using drone technology starts in Odisha",
        "📊 District-wise land records statistics released",
        "🔔 New circular on encroachment removal issued",
        "🏘️ Smart city land acquisition update for 3 cities"
    };

    private static final String[] NEWS_BODIES = {
        "Check the latest updates on government schemes for land owners.",
        "View your updated RoR records in the app now.",
        "Check eligibility and payment status for the new installment.",
        "Important changes in mutation process - read the new guidelines.",
        "Updated land valuation rates for registration purposes.",
        "Apply online for housing plots in selected districts.",
        "Convert agricultural land to non-agricultural use online.",
        "Verify your land details with the latest data update.",
        "Pay your pending land tax before the new deadline.",
        "Download records for offline access in the latest update.",
        "Register for Pradhan Mantri Fasal Bima Yojana before deadline.",
        "High-precision land survey begins in select tahasils.",
        "View detailed statistics for your district's land records.",
        "Important notice regarding government land encroachments.",
        "Latest progress on smart city land acquisition notifications."
    };

    public NewsNotificationWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        createNotificationChannel();
        showNotification();
        return Result.success();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Land Records News",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Latest Odisha land records news and updates");
            channel.enableVibration(true);
            channel.setShowBadge(true);

            NotificationManager manager = getApplicationContext()
                .getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void showNotification() {
        int index = (int) (System.currentTimeMillis() % NEWS_TITLES.length);

        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("from_notification", true);
        intent.putExtra("news_index", index);

        PendingIntent pendingIntent = PendingIntent.getActivity(
            getApplicationContext(), 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                getApplicationContext(), CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(NEWS_TITLES[index])
            .setContentText(NEWS_BODIES[index])
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText(NEWS_BODIES[index]))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(new long[]{0, 250, 100, 250});

        NotificationManager manager = (NotificationManager) getApplicationContext()
            .getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, builder.build());
        }
    }
}
