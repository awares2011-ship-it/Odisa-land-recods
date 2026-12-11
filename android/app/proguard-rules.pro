-keepclassmembers class com.odishalandrecords.app.WebAppInterface {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.google.android.gms.ads.** { *; }
-keep class com.odishalandrecords.app.NewsNotificationWorker { *; }
-keep class com.odishalandrecords.app.BootReceiver { *; }
-keep class androidx.work.** { *; }
