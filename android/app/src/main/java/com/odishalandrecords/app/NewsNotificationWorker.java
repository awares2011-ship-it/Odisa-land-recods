package com.odishalandrecords.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class NewsNotificationWorker extends Worker {

    private static final String CHANNEL_ID = "odisha_land_news_v3";

    private static final String[][] NEWS_DATA = {
        {"ଓଡ଼ିଶାରେ କୃଷକମାନଙ୍କ ପାଇଁ ନୂଆ ଭୂମି ଯୋଜନା ଘୋଷଣା",
         "New land scheme announced for Odisha farmers",
         "Board of Revenue, Odisha", "#1e40af"},

        {"ଆଉ ୧୫ଟି ଜିଲ୍ଲାରେ RoR ଡିଜିଟାଇଜେସନ୍ ସମ୍ପୂର୍ଣ୍ଣ",
         "RoR digitization completed for 15 more districts",
         "Bhulekh Odisha (bhulekh.ori.nic.in)", "#16a34a"},

        {"ରାଜସ୍ୱ ବିଭାଗ ନୂଆ ମ୍ୟୁଟେସନ୍ ନିର୍ଦ୍ଦେଶାବଳୀ ଜାରି କଲା",
         "Revenue dept issues new mutation guidelines",
         "District Revenue Offices", "#dc2626"},

        {"ସହରାଞ୍ଚଳ ପାଇଁ ଭୂମି ମୂଲ୍ୟ ସଂଶୋଧନ ବିଜ୍ଞପ୍ତି",
         "Land price revision notified for urban areas",
         "IGRS Odisha (igrodisha.gov.in)", "#7c3aed"},

        {"୫ ଜିଲ୍ଲାରେ ଗୃହ ଯୋଜନା ପ୍ଲଟ୍ ବଣ୍ଟନ ଆରମ୍ଭ",
         "Housing scheme plots allotment begins in 5 districts",
         "Board of Revenue, Odisha", "#ea580c"},

        {"ଅନଲାଇନ୍ ଭୂମି ରୂପାନ୍ତର ପ୍ରକ୍ରିୟା ଏବେ ଉପଲବ୍ଧ",
         "Online land conversion process now available",
         "Bhulekh Odisha (bhulekh.ori.nic.in)", "#0d9488"},

        {"ଭୂଲେଖ ପୋର୍ଟାଲ ସର୍ବଶେଷ RoR ତଥ୍ୟ ସହ ଅପଡେଟ୍",
         "Bhulekh portal updated with latest RoR data",
         "NIC, Odisha", "#1e40af"},

        {"ଭୂମି ଟ୍ୟାକ୍ସ ପ୍ରଦାନ ପାଇଁ ଶେଷ ତାରିଖ ବଢ଼ାଗଲା",
         "Last date for land tax payment extended",
         "District Revenue Offices", "#dc2626"},

        {"ଫସଲ ବୀମା ପଞ୍ଜୀକରଣ ଶେଷ ତାରିଖ ନିକଟତର",
         "Crop insurance registration deadline approaching",
         "Odisha Agriculture Department", "#16a34a"},

        {"ଡ୍ରୋନ ପ୍ରଯୁକ୍ତି ଦ୍ୱାରା ଭୂମି ସର୍ବେକ୍ଷଣ ଆରମ୍ଭ",
         "Land survey using drone technology starts",
         "ORSAC & Survey Settlement Dept.", "#7c3aed"},

        {"ଜିଲ୍ଲା ଭିତ୍ତିକ ଭୂମି ରେକର୍ଡ ପରିସଂଖ୍ୟାନ ପ୍ରକାଶିତ",
         "District-wise land records statistics released",
         "DILRMP (dilrmp.gov.in)", "#ea580c"},

        {"ସରକାରୀ ଭୂମି ବେଦଖଲ ବିଷୟରେ ନୂଆ ସର୍କୁଲାର",
         "New circular on encroachment removal issued",
         "Board of Revenue, Odisha", "#dc2626"},

        {"ସ୍ମାର୍ଟ ସିଟି ଭୂମି ଅଧିଗ୍ରହଣ ଅପଡେଟ୍",
         "Smart city land acquisition update for 3 cities",
         "Odisha Housing & Urban Development", "#0d9488"},

        {"ଓଡ଼ିଶା ଖତିୟାନ ରେକର୍ଡ ଅନଲାଇନ ଯାଞ୍ଚ କରନ୍ତୁ",
         "Check your Odisha Khatiyan records online",
         "Bhulekh Odisha (bhulekh.ori.nic.in)", "#1e40af"},

        {"କୃଷି ସବସିଡି ଯୋଜନା ପାଇଁ ଆବେଦନ ଆରମ୍ଭ",
         "Agriculture subsidy scheme applications open",
         "Odisha Agriculture Department", "#16a34a"},

        {"ନୂଆ ଜମି ପଟ୍ଟା ବିତରଣ କାର୍ଯ୍ୟକ୍ରମ ଘୋଷଣା",
         "New land patta distribution program announced",
         "Board of Revenue, Odisha", "#7c3aed"},

        {"ଭୂମି ବିବାଦ ସମାଧାନ ସିବିରା ୧୦ ଜିଲ୍ଲାରେ",
         "Land dispute resolution camps in 10 districts",
         "District Revenue Offices", "#ea580c"},

        {"ଡିଜିଟାଲ୍ ଭୂମି ରେକର୍ଡ ଆଧୁନିକୀକରଣ ଅଗ୍ରଗତି",
         "Digital land records modernization update",
         "DILRMP (dilrmp.gov.in)", "#0d9488"},

        {"ପ୍ଲଟ୍ ନକ୍ସା ଡାଉନଲୋଡ୍ ସୁବିଧା ଏବେ ଉପଲବ୍ଧ",
         "Plot map download facility now available",
         "ORSAC & Survey Settlement Dept.", "#1e40af"},

        {"ଭୂମି ପଞ୍ଜୀକରଣ ଦସ୍ତାବିଜ ଅନଲାଇନ ଯାଞ୍ଚ",
         "Land registration docs verified online",
         "IGRS Odisha (igrodisha.gov.in)", "#dc2626"}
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
            NotificationManager manager = getApplicationContext()
                .getSystemService(NotificationManager.class);
            if (manager != null) {
                // Delete old channels
                manager.deleteNotificationChannel("odisha_land_news");
                manager.deleteNotificationChannel("odisha_land_news_v2");

                NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "ଓଡ଼ିଶା ଭୂମି ସମାଚାର | Odisha Land News",
                    NotificationManager.IMPORTANCE_HIGH
                );
                channel.setDescription("ଓଡ଼ିଶା ଭୂମି ରେକର୍ଡ ସମାଚାର | Land records news & updates");
                channel.enableVibration(true);
                channel.setVibrationPattern(new long[]{0, 300, 150, 300});
                channel.enableLights(true);
                channel.setLightColor(Color.parseColor("#16a34a"));
                channel.setShowBadge(true);
                channel.setLockscreenVisibility(NotificationCompat.VISIBILITY_PUBLIC);
                manager.createNotificationChannel(channel);
            }
        }
    }

    private Bitmap createLargeIcon(String colorHex) {
        int size = 192;
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        int mainColor = Color.parseColor(colorHex);

        // Colored rounded square background
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(mainColor);
        canvas.drawRoundRect(new RectF(0, 0, size, size), 32, 32, bgPaint);

        // White "OLR" text in center
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(56);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("OLR", size / 2f, size / 2f - 10, textPaint);

        // Small "ଭୂଲେଖ" below
        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setColor(Color.argb(220, 255, 255, 255));
        subPaint.setTextSize(32);
        subPaint.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("ଭୂଲେଖ", size / 2f, size / 2f + 36, subPaint);

        return bmp;
    }

    private Bitmap createBigPictureBanner(String colorHex, String odiaTitle, String engText, String source) {
        int w = 800, h = 220;
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);

        int mainColor = Color.parseColor(colorHex);
        int darkColor = Color.rgb(
            Math.max(0, Color.red(mainColor) - 50),
            Math.max(0, Color.green(mainColor) - 50),
            Math.max(0, Color.blue(mainColor) - 50)
        );

        // Gradient background
        Paint bgPaint = new Paint();
        bgPaint.setShader(new LinearGradient(0, 0, w, h, mainColor, darkColor, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(0, 0, w, h), 20, 20, bgPaint);

        // Top colored strip
        Paint stripPaint = new Paint();
        stripPaint.setColor(Color.argb(60, 255, 255, 255));
        canvas.drawRect(0, 0, w, 6, stripPaint);

        // Odia title - bold white
        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(34);
        titlePaint.setTypeface(Typeface.DEFAULT_BOLD);
        canvas.drawText(odiaTitle.length() > 40 ? odiaTitle.substring(0, 40) + "..." : odiaTitle, 24, 50, titlePaint);

        // English subtitle
        Paint engPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        engPaint.setColor(Color.argb(230, 255, 255, 255));
        engPaint.setTextSize(28);
        canvas.drawText(engText.length() > 50 ? engText.substring(0, 50) + "..." : engText, 24, 95, engPaint);

        // Divider line
        Paint linePaint = new Paint();
        linePaint.setColor(Color.argb(80, 255, 255, 255));
        linePaint.setStrokeWidth(2);
        canvas.drawLine(24, 115, w - 24, 115, linePaint);

        // Source info with icon
        Paint srcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        srcPaint.setColor(Color.argb(200, 255, 255, 230));
        srcPaint.setTextSize(24);
        canvas.drawText("📰 " + source, 24, 150, srcPaint);

        // "ଓଡ଼ିଶା ଭୂମି ରେକର୍ଡ" bottom right branding
        Paint brandPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        brandPaint.setColor(Color.argb(140, 255, 255, 255));
        brandPaint.setTextSize(22);
        brandPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("ଓଡ଼ିଶା ଭୂମି ରେକର୍ଡ", w - 24, 200, brandPaint);

        // "Tap to read more >" bottom left
        Paint tapPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tapPaint.setColor(Color.argb(200, 255, 255, 100));
        tapPaint.setTextSize(22);
        tapPaint.setTypeface(Typeface.DEFAULT_BOLD);
        canvas.drawText("▶ Tap to read more", 24, 200, tapPaint);

        return bmp;
    }

    private void showNotification() {
        int index = (int) (System.currentTimeMillis() / 60000 % NEWS_DATA.length);
        int notificationId = 1001 + (int) (System.currentTimeMillis() % 100);

        String odiaTitle = NEWS_DATA[index][0];
        String engSubtitle = NEWS_DATA[index][1];
        String source = NEWS_DATA[index][2];
        String colorHex = NEWS_DATA[index][3];
        int accentColor = Color.parseColor(colorHex);

        // Create colored large icon and banner
        Bitmap largeIcon = createLargeIcon(colorHex);
        Bitmap banner = createBigPictureBanner(colorHex, odiaTitle, engSubtitle, source);

        // Main tap intent — opens app with ad
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("from_notification", true);
        intent.putExtra("news_index", index);
        intent.putExtra("show_ad_first", true);

        PendingIntent mainPending = PendingIntent.getActivity(
            getApplicationContext(), notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // "View Now" action button
        Intent viewIntent = new Intent(getApplicationContext(), MainActivity.class);
        viewIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        viewIntent.putExtra("from_notification", true);
        viewIntent.putExtra("news_index", index);
        viewIntent.putExtra("show_ad_first", true);

        PendingIntent viewPending = PendingIntent.getActivity(
            getApplicationContext(), notificationId + 5000, viewIntent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                getApplicationContext(), CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setLargeIcon(largeIcon)
            .setContentTitle(odiaTitle)
            .setContentText(engSubtitle)
            .setSubText("📰 " + source)
            .setStyle(new NotificationCompat.BigPictureStyle()
                .bigPicture(banner)
                .bigLargeIcon(largeIcon)
                .setSummaryText(engSubtitle))
            .setColor(accentColor)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(mainPending)
            .addAction(0, "▶ View Now | ଦେଖନ୍ତୁ", viewPending)
            .setAutoCancel(true)
            .setCategory("news")
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setGroup("odisha_land_news")
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_ALL);

        // Group summary notification (Satbara style — inbox)
        NotificationCompat.InboxStyle inboxStyle = new NotificationCompat.InboxStyle()
            .setBigContentTitle("ଓଡ଼ିଶା ଭୂମି ରେକର୍ଡ | Odisha Land Records")
            .setSummaryText("Latest Updates | ସର୍ବଶେଷ ଅପଡେଟ୍")
            .addLine(odiaTitle)
            .addLine(engSubtitle)
            .addLine("📰 Source: " + source);

        NotificationCompat.Builder summaryBuilder = new NotificationCompat.Builder(
                getApplicationContext(), CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("ଓଡ଼ିଶା ଭୂମି ରେକର୍ଡ")
            .setContentText("Odisha Land Records Updates")
            .setStyle(inboxStyle)
            .setColor(Color.parseColor("#16a34a"))
            .setGroup("odisha_land_news")
            .setGroupSummary(true)
            .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) getApplicationContext()
            .getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(notificationId, builder.build());
            manager.notify(1000, summaryBuilder.build());
        }
    }
}
