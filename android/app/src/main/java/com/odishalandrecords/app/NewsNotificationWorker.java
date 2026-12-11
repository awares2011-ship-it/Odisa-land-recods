package com.odishalandrecords.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.text.Html;
import android.text.Spanned;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class NewsNotificationWorker extends Worker {

    private static final String CHANNEL_ID = "odisha_land_news";

    private static final String[][] NEWS_DATA = {
        // {Odia title, English subtitle, source}
        {
            "ଓଡ଼ିଶାରେ କୃଷକମାନଙ୍କ ପାଇଁ ନୂଆ ଭୂମି ଯୋଜନା ଘୋଷଣା",
            "New land scheme announced for Odisha farmers - check eligibility now",
            "Board of Revenue, Odisha"
        },
        {
            "ଆଉ ୧୫ଟି ଜିଲ୍ଲାରେ RoR ଡିଜିଟାଇଜେସନ୍ ସମ୍ପୂର୍ଣ୍ଣ",
            "RoR digitization completed for 15 more districts - view updated records",
            "Bhulekh Odisha (bhulekh.ori.nic.in)"
        },
        {
            "ରାଜସ୍ୱ ବିଭାଗ ନୂଆ ମ୍ୟୁଟେସନ୍ ନିର୍ଦ୍ଦେଶାବଳୀ ଜାରି କଲା",
            "Revenue dept issues new mutation guidelines - important changes",
            "District Revenue Offices"
        },
        {
            "ସହରାଞ୍ଚଳ ପାଇଁ ଭୂମି ମୂଲ୍ୟ ସଂଶୋଧନ ବିଜ୍ଞପ୍ତି",
            "Land price revision notified for urban areas - updated valuation rates",
            "IGRS Odisha (igrodisha.gov.in)"
        },
        {
            "୫ ଜିଲ୍ଲାରେ ଗୃହ ଯୋଜନା ପ୍ଲଟ୍ ବଣ୍ଟନ ଆରମ୍ଭ",
            "Housing scheme plots allotment begins in 5 districts - apply online",
            "Board of Revenue, Odisha"
        },
        {
            "ଅନଲାଇନ୍ ଭୂମି ରୂପାନ୍ତର ପ୍ରକ୍ରିୟା ଏବେ ଉପಲబ୍ଧ",
            "Online land conversion process now available - agricultural to non-agricultural",
            "Bhulekh Odisha (bhulekh.ori.nic.in)"
        },
        {
            "ଭୂଲେଖ ପୋର୍ଟାଲ ସର୍ବଶେଷ RoR ତଥ୍ୟ ସହ ଅପଡେଟ୍",
            "Bhulekh portal updated with latest RoR data - verify your land details",
            "NIC, Odisha"
        },
        {
            "ଭୂମି ଟ୍ୟାକ୍ସ ପ୍ରଦାନ ପାଇଁ ଶେଷ ତାରିଖ ବଢ଼ାଗଲା",
            "Last date for land tax payment extended - pay pending dues before deadline",
            "District Revenue Offices"
        },
        {
            "ଫସଲ ବୀମା ପଞ୍ଜୀକରଣ ଶେଷ ତାରିଖ ନିକଟତର",
            "Crop insurance registration deadline approaching - register for PMFBY now",
            "Odisha Agriculture Department"
        },
        {
            "ଡ୍ରୋନ ପ୍ରଯୁକ୍ତି ଦ୍ୱାରା ଭୂମି ସର୍ବେକ୍ଷଣ ଆରମ୍ଭ",
            "Land survey using drone technology starts in Odisha - high precision mapping",
            "ORSAC & Survey Settlement Dept."
        },
        {
            "ଜିଲ୍ଲା ଭିତ୍ତିକ ଭୂମି ରେକର୍ଡ ପରିସଂଖ୍ୟାନ ପ୍ରକାଶିତ",
            "District-wise land records statistics released - view detailed data",
            "DILRMP (dilrmp.gov.in)"
        },
        {
            "ସରକାରୀ ଭୂମି ବେଦଖଲ ବିଷୟରେ ନୂଆ ସର୍କୁଲାର",
            "New circular on encroachment removal issued - check your area status",
            "Board of Revenue, Odisha"
        },
        {
            "ସ୍ମାର୍ଟ ସିଟି ଭୂମି ଅଧିଗ୍ରହଣ ଅପଡେଟ୍",
            "Smart city land acquisition update for 3 cities - compensation details",
            "Odisha Housing & Urban Development"
        },
        {
            "ଓଡ଼ିଶା ଖତିୟାନ ରେକର୍ଡ ଅନଲାଇନ ଯାଞ୍ଚ କରନ୍ତୁ",
            "Check your Odisha Khatiyan records online - all 30 districts available",
            "Bhulekh Odisha (bhulekh.ori.nic.in)"
        },
        {
            "କୃଷି ସବସିଡି ଯୋଜନା ପାଇଁ ଆବେଦନ ଆରମ୍ଭ",
            "Applications open for agriculture subsidy scheme - farmers can apply now",
            "Odisha Agriculture Department"
        },
        {
            "ନୂଆ ଜମି ପଟ୍ଟା ବିତରଣ କାର୍ଯ୍ୟକ୍ରମ ଘୋଷଣା",
            "New land patta distribution program announced for landless families",
            "Board of Revenue, Odisha"
        },
        {
            "ଭୂମି ବିବାଦ ସମାଧାନ ସିବିରା ୧୦ ଜିଲ୍ଲାରେ",
            "Land dispute resolution camps in 10 districts - free legal aid available",
            "District Revenue Offices"
        },
        {
            "ଡିଜିଟାଲ୍ ଭୂମି ରେକର୍ଡ ଆଧୁନିକୀକରଣ ଅଗ୍ରଗତି",
            "Digital land records modernization progress - DILRMP Phase 2 update",
            "DILRMP (dilrmp.gov.in)"
        },
        {
            "ପ୍ଲଟ୍ ନକ୍ସା ଡାଉନଲୋଡ୍ ସୁବିଧା ଏବେ ଉପଲବ୍ଧ",
            "Plot map download facility now available - get your land maps online",
            "ORSAC & Survey Settlement Dept."
        },
        {
            "ଭୂମି ପଞ୍ଜୀକରଣ ଦସ୍ତାବିଜ ଅନଲାଇନ ଯାଞ୍ଚ",
            "Land registration documents can now be verified online at IGRS portal",
            "IGRS Odisha (igrodisha.gov.in)"
        }
    };

    private static final int[] NOTIFICATION_COLORS = {
        Color.parseColor("#1e40af"),  // blue
        Color.parseColor("#16a34a"),  // green
        Color.parseColor("#dc2626"),  // red
        Color.parseColor("#7c3aed"),  // purple
        Color.parseColor("#ea580c"),  // orange
        Color.parseColor("#0d9488"),  // teal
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
                "ଓଡ଼ିଶା ଭୂମି ସମାଚାର | Odisha Land News",
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("ଓଡ଼ିଶା ଭୂମି ରେକର୍ଡ ସମାଚାର ଓ ଅପଡେଟ୍ | Latest Odisha land records news and updates");
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 300, 150, 300});
            channel.enableLights(true);
            channel.setLightColor(Color.parseColor("#16a34a"));
            channel.setShowBadge(true);

            NotificationManager manager = getApplicationContext()
                .getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void showNotification() {
        int index = (int) (System.currentTimeMillis() / 60000 % NEWS_DATA.length);
        int colorIndex = index % NOTIFICATION_COLORS.length;
        int notificationId = 1001 + (int) (System.currentTimeMillis() % 50);

        String odiaTitle = NEWS_DATA[index][0];
        String engSubtitle = NEWS_DATA[index][1];
        String source = NEWS_DATA[index][2];

        String bigTextHtml = "<b>" + odiaTitle + "</b><br/><br/>"
            + engSubtitle + "<br/><br/>"
            + "<font color='#2563eb'><small>📰 " + source + "</small></font>";

        Spanned bigTextSpanned;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            bigTextSpanned = Html.fromHtml(bigTextHtml, Html.FROM_HTML_MODE_COMPACT);
        } else {
            bigTextSpanned = Html.fromHtml(bigTextHtml);
        }

        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("from_notification", true);
        intent.putExtra("news_index", index);

        PendingIntent pendingIntent = PendingIntent.getActivity(
            getApplicationContext(), notificationId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                getApplicationContext(), CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🔔 " + odiaTitle)
            .setContentText(engSubtitle)
            .setSubText("📰 " + source)
            .setStyle(new NotificationCompat.BigTextStyle()
                .bigText(bigTextSpanned)
                .setSummaryText("ଓଡ଼ିଶା ଭୂମି ରେକର୍ଡ | Odisha Land Records"))
            .setColor(NOTIFICATION_COLORS[colorIndex])
            .setColorized(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(new long[]{0, 300, 150, 300})
            .setCategory("news")
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);

        NotificationManager manager = (NotificationManager) getApplicationContext()
            .getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(notificationId, builder.build());
        }
    }
}
