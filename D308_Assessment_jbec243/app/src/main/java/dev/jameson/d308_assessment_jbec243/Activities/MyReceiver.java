package dev.jameson.d308_assessment_jbec243.Activities;

import static android.content.Context.NOTIFICATION_SERVICE;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import dev.jameson.d308_assessment_jbec243.R;

public class MyReceiver extends BroadcastReceiver {

    public static final String START_CHANNEL_ID = "START";
    public static final String START_CHANNEL_NAME = "START Channel";
    public static final String START_CHANNEL_DESCRIPTION = "START Channel Description";
    public static final String END_CHANNEL_ID = "END";
    public static final String END_CHANNEL_NAME = "END Channel";
    public static final String END_CHANNEL_DESCRIPTION = "END Channel Description";
    public static final String EXCURSION_CHANNEL_ID = "EXCURSION";
    public static final String EXCURSION_CHANNEL_NAME = "EXCURSION Channel";
    public static final String EXCURSION_CHANNEL_DESCRIPTION = "EXCURSION Channel Description";
    static int notificationID;

    @Override
    public void onReceive(Context context, Intent intent) {
        String dateChannel = intent.getStringExtra("dateChannel");
        String dateTitle = intent.getStringExtra("dateTitle");
        String dateContent = intent.getStringExtra("dateContent");

        createNotification(context, dateChannel, dateTitle, dateContent);
    }

    public void startCreateNotificationChannel(Context context) {
        CharSequence name = START_CHANNEL_NAME;
        String description = START_CHANNEL_DESCRIPTION;
        int importance = NotificationManager.IMPORTANCE_DEFAULT;

        NotificationChannel notificationChannel = new NotificationChannel(START_CHANNEL_ID, name, importance);
        notificationChannel.setDescription(description);

        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        notificationManager.createNotificationChannel(notificationChannel);
    }

    public void endCreateNotificationChannel(Context context) {
        CharSequence name = END_CHANNEL_NAME;
        String description = END_CHANNEL_DESCRIPTION;
        int importance = NotificationManager.IMPORTANCE_DEFAULT;

        NotificationChannel notificationChannel = new NotificationChannel(END_CHANNEL_ID, name, importance);
        notificationChannel.setDescription(description);

        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        notificationManager.createNotificationChannel(notificationChannel);
    }

    public void excursionCreateNotificationChannel(Context context) {
        CharSequence name = EXCURSION_CHANNEL_NAME;
        String description = EXCURSION_CHANNEL_DESCRIPTION;
        int importance = NotificationManager.IMPORTANCE_DEFAULT;

        NotificationChannel notificationChannel = new NotificationChannel(EXCURSION_CHANNEL_ID, name, importance);
        notificationChannel.setDescription(description);

        NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
        notificationManager.createNotificationChannel(notificationChannel);
    }

    public void createNotification(Context context, String channelID, String title, String content) {

        Notification dateNotification = new NotificationCompat.Builder(context, channelID)
                .setSmallIcon(R.mipmap.vacationplanner_icon)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(NOTIFICATION_SERVICE);
        notificationManager.notify(notificationID++, dateNotification);
    }
}