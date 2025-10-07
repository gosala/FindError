package com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService;

import static android.content.Context.MODE_PRIVATE;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.widget.RemoteViews;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class AboutAppReminderBroadcast extends BroadcastReceiver {
    public static int number = (int) System.currentTimeMillis();
    public static int NOTIFICATION_ID = 0;
    public static int num = (int) System.currentTimeMillis();
    public static String NOTIFICATION_NAME = "";
    public static String FROMNOTIFICATION = "NOTIFICATON";
    int randomImages;
    private Context localizedContext;
    private String shuffle;
    private Context mContex;
    private int i;
    private SharedPreferences sharedPreferences;

    @SuppressLint("MissingPermission")
    @Override
    public void onReceive(Context context, Intent intent) {

        SharedPreferences prefs = context.getSharedPreferences("Nature_Notifications_Cal_check", MODE_PRIVATE);
        if (prefs.getBoolean("STARTSERVICE", true)) {
            Context localizedContext = LocaleHelper.onAttach(context);
            String[] messages = new String[]{localizedContext.getString(R.string.notification_1),
                    localizedContext.getString(R.string.notification_2),
                    localizedContext.getString(R.string.notification_3),
                    localizedContext.getString(R.string.notification_4),
                    localizedContext.getString(R.string.notification_5),
                    "Swap faces, create magic in motion!",
                    "Craft your unique digital identity!",
                    "Transform snapshots into stunning swaps!"};

            Integer[] imageIds = {R.drawable.notification_image_1,
                    R.drawable.notification_image_2,
                    R.drawable.notification_image_3,
                    R.drawable.notification_image_4,
                    R.drawable.notification_image_5,
                    R.drawable.notification_image_6,
                    R.drawable.notification_image_7,
                    R.drawable.notification_image_8
            };

            System.out.println(Arrays.toString(messages));
            List<String> daysList = Arrays.asList(messages);
            List<Integer> imagesList = Arrays.asList(imageIds);
            int len = daysList.size();
            int len1 = imagesList.size();
            System.out.println("Shuffled array...");
            if (messages.length == imageIds.length) {
                for (i = 0; i < messages.length; i++) {
                    int index = new Random().nextInt(len);
                    int randomImage = new Random().nextInt(len1);
                    switch (index) {
                        case 0:
                            randomImage = index;
                            NOTIFICATION_NAME = "NOTIFY_ILLUST";
                            System.out.println(imagesList);
                            System.out.println(NOTIFICATION_NAME);
                            break;
                        case 1:
                            randomImage = index;
                            NOTIFICATION_NAME = "NOTIFY_3DCART";
                            System.out.println(imagesList);
                            System.out.println(NOTIFICATION_NAME);
                            break;
                        case 2:
                            randomImage = index;
                            NOTIFICATION_NAME = "NOTIFY_COMIC";
                            System.out.println(imagesList);
                            System.out.println(NOTIFICATION_NAME);
                            break;
                        case 3:
                            randomImage = index;
                            NOTIFICATION_NAME = "NOTIFY_ARCANE";
                            System.out.println(imagesList);
                            System.out.println(NOTIFICATION_NAME);
                            break;
                        case 4:
                            randomImage = index;
                            NOTIFICATION_NAME = "NOTIFY_PIXER";
                            System.out.println(imagesList);
                            System.out.println(NOTIFICATION_NAME);
                            break;
                        case 5:
                            randomImage = index;
                            NOTIFICATION_NAME = "NOTIFY_CARICATURE";
                            System.out.println(imagesList);
                            System.out.println(randomImage);
                            System.out.println(NOTIFICATION_NAME);
                            System.out.println("rd");
                            break;

                        case 6:
                            randomImage = index;
                            NOTIFICATION_NAME = "NOTIFY_CARICATURE";
                            System.out.println(imagesList);
                            System.out.println(randomImage);
                            System.out.println(NOTIFICATION_NAME);
                            System.out.println("dr");

                            break;

                        case 7:
                            randomImage = index;
                            NOTIFICATION_NAME = "NOTIFY_CARICATURE";
                            System.out.println(imagesList);
                            System.out.println(randomImage);
                            System.out.println(NOTIFICATION_NAME);
                            System.out.println("rr");

                            break;
                    }
                    shuffle = daysList.get(index);
                    System.out.println(shuffle);
                    randomImages = imagesList.get(randomImage);
                }
            } else {
                Log.d("not match", "onReceive: not trigred");
            }

            Intent tooSplash = new Intent(context, Splash.class);
            intent.putExtra("Notification", "NotificationDetails");
            PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, tooSplash, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            RemoteViews remoteViewCollapse = new RemoteViews(context.getPackageName(), R.layout.notification_collapse);
            remoteViewCollapse.setTextViewText(R.id.n_date_txt, shuffle);
            remoteViewCollapse.setTextViewText(R.id.click_to_open, localizedContext.getString(R.string.click_to_open));
            RemoteViews remoteViewExpand = new RemoteViews(context.getPackageName(), R.layout.full_notification);
            remoteViewExpand.setTextViewText(R.id.disscription, shuffle);
            remoteViewExpand.setTextViewText(R.id.click_to_open, localizedContext.getString(R.string.click_to_open));
            remoteViewExpand.setImageViewResource(R.id.notify_image, randomImages);
            NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "My Notification");
            builder.setContentTitle(context.getResources().getString(R.string.app_name));
            builder.setPriority(NotificationCompat.PRIORITY_HIGH);
            builder.setCustomContentView(remoteViewCollapse);
            builder.setCustomBigContentView(remoteViewExpand);
            builder.setCustomBigContentView(remoteViewExpand);
            builder.setCustomContentView(remoteViewCollapse);
            builder.setColor(context.getResources().getColor(R.color.white));

            builder.setSmallIcon(R.drawable.notif_icon);
            builder.setLargeIcon(BitmapFactory.decodeResource(context.getResources(), randomImages));
            builder.setAutoCancel(true);
            builder.setContentIntent(pendingIntent);
            NotificationManagerCompat managerCompat = NotificationManagerCompat.from(context);
            managerCompat.notify(num, builder.build());
            try {
                TimeUnit.MILLISECONDS.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        } else {
            SharedPreferences.Editor editor = context.getSharedPreferences("Nature_Notifications_Cal_check", MODE_PRIVATE).edit();
            editor.putBoolean("STARTSERVICE", true);
            editor.apply();
        }
    }
}



