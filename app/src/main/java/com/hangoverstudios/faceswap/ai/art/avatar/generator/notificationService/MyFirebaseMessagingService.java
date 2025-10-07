package com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService;

import android.app.ActivityManager;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.NotifyDialogActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.PremiumScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Processing;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Result;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ArrayListPreferenceHandler;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackResultActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.BgRemoveImageNotificationListener;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.PackCallback;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonScreenAdCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonScreenAdCountManagerForBottomReward;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoLeftTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialCountManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.ShowPremiumScreenCountManeger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static BgRemoveImageNotificationListener bgRemoveImageNotificationListener;  // Static reference for the listener
    private static PackCallback packCallbackListner;
    private final ConcurrentLinkedQueue<String> notificationQueue = new ConcurrentLinkedQueue<>();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private String msgFrom = "";

    public static void setImageUrlListener(BgRemoveImageNotificationListener listener) {
        bgRemoveImageNotificationListener = listener;
    }

    public static void setImageUrlListener(PackCallback packCallback) {
        packCallbackListner = packCallback;
    }

    @Override
    public void onNewToken(@NonNull String s) {
        super.onNewToken(s);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        if (!isAppInForeground()) {
            stopSelf();
        }
    }


    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        if (remoteMessage.getNotification() != null && remoteMessage.getNotification().getBody() != null) {
            String message = remoteMessage.getNotification().getBody();
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setNotificationReceived(true);
            }
            notificationQueue.add(message); // Add message to queue
            processQueue(); // Process the queue

        }
        if (remoteMessage.getData() != null) {
            // Process data payload if needed
        }
    }

    private void processQueue() {
        // Process notifications in the background thread
        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isChangeThreadInPushNotificationClass()) {
            //exsting thread
            executorService.submit(() -> {
                new Handler(Looper.getMainLooper()).post(() -> {
                    while (!notificationQueue.isEmpty()) {
                        String message = notificationQueue.poll();
                        if (message != null) {
                            handleNotification(message);
                        }
                    }
                });
            });
        } else {
            AsyncTask.execute(new Runnable() {
                @Override
                public void run() {
                    while (!notificationQueue.isEmpty()) {
                        String message = notificationQueue.poll();
                        if (message != null) {
                            handleNotification(message);
                        }
                    }
                }
            });
        }


    }

    private void handleBabyProcessing(String message) {
        RemoteValues remoteValues = RemoteValues.getRemoteValues();
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isProcessesingActivityOpened()) {

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (remoteValues != null && remoteValues.getFaceSwapTokenUrl() != null) {
                    String[] parts = message.split(":");
                    String imageName = parts[parts.length - 1].trim();
                    Intent intent = new Intent(this, Result.class);
                    intent.putExtra("Inappropriate", "false");
                    intent.putExtra("resultImageId", imageName);
                    intent.putExtra("fromOption", "baby");
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                    if (Processing.processingInstace != null && Processing.processingInstace instanceof Processing) {
                        startActivity(intent, options.toBundle());
                    }
                    if (Processing.processingInstace != null) {
                        Processing.processingInstace.finish();
                    }
                    Intent finishProcessingIntent = new Intent(Processing.ACTION_FINISH_PROCESSING);
                    LocalBroadcastManager.getInstance(this).sendBroadcast(finishProcessingIntent);
                }
            }, 1000);
        }
    }


    private void handleNotification(String message) {
        Log.d("messgeFromFirebase", "handleNotification: " + message);
        this.msgFrom = message;
        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isChangeThreadInPushNotificationClass()) {
            //exsting thread
            executorService.submit(() -> {
                new Handler(Looper.getMainLooper()).post(() -> {
                    commonFuctionForAllData(message);
                });
            });
        } else {
            AsyncTask.execute(new Runnable() {
                @Override
                public void run() {
                    commonFuctionForAllData(message);
                }
            });
        }


    }

    private void commonFuctionForAllData(String message) {
        String[] parts = message.split(":");
        String imageName = parts[parts.length - 1].trim();
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setVideoWithtTokenToPlay(imageName);
        }
        if (message.contains("is Aborted as the face detection")) {

            MyFirebaseLogEvents.logCustomEvent(this,"aborted_notification_received");
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isChangeThreadInPushNotificationClass()) {
                //exsting thread
                mainHandler.post(this::handleFaceNotFoundNotification);
            } else {
                AsyncTask.execute(new Runnable() {
                    @Override
                    public void run() {
                        handleFaceNotFoundNotification();
                    }
                });
            }
        } else if (message.contains("Server is busy process is cancelled")) {
            MyFirebaseLogEvents.logCustomEvent(this,"server_busy_notification_received");
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isChangeThreadInPushNotificationClass()) {
                //exsting thread
                mainHandler.post(this::handleAbortedNotification);
            } else {
                AsyncTask.execute(new Runnable() {
                    @Override
                    public void run() {
                        handleAbortedNotification();
                    }
                });
            }
        } else if (message.contains("The Template image processing is completed successfully")) {
            MyFirebaseLogEvents.logCustomEvent(this,"template_image_processing_completed");
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isChangeThreadInPushNotificationClass()) {
                //exsting thread
                mainHandler.post(() -> backgrounRemovedProcessAndShowing(message));
            } else {
                AsyncTask.execute(new Runnable() {
                    @Override
                    public void run() {
                        backgrounRemovedProcessAndShowing(message);
                    }
                });
            }
        } else if (message.contains("The image packs processing is completed")) {
            MyFirebaseLogEvents.logCustomEvent(this,"image_packs_processing_completed");

            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isChangeThreadInPushNotificationClass()) {
                //exsting thread
                checkNotifcationForFacePack(imageName);
                mainHandler.post(() -> handleImagePacksProcessing(message));
            } else {
                AsyncTask.execute(new Runnable() {
                    @Override
                    public void run() {

                        checkNotifcationForFacePack(imageName);
                        handleImagePacksProcessing(message);
                    }
                });
            }
        } else if (message.contains("The baby prediction is completed successfully")) {
            MyFirebaseLogEvents.logCustomEvent(this,"baby_prediction_processioning_completed");
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isChangeThreadInPushNotificationClass()) {
                //exsting thread
                Log.d("CheckNotification", "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA: " + imageName);
                checkNotificationInBackgroundOrNot(imageName);
                mainHandler.post(() -> handleBabyProcessing(message));
            } else {
                AsyncTask.execute(new Runnable() {
                    @Override
                    public void run() {
                        Log.d("CheckNotification", "BBBBBBBBBBBBBBBBBBBBBBBBBBBBBB: " + imageName);
                        checkNotificationInBackgroundOrNot(imageName);
                        handleBabyProcessing(message);
                    }
                });
            }

        } else if (message.contains("The image processing is completed successfully")) {
            MyFirebaseLogEvents.logCustomEvent(this,"image_processing_completed");
            RemoteValues remoteValues = RemoteValues.getRemoteValues();
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser()) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isChangeThreadInPushNotificationClass()) {
                    //exsting thread
                    mainHandler.post(() -> {
                        navigateResultForCustomFaceAndFaceSwap(imageName);
                        checkNotificationInBackgroundOrNot(imageName);
                        Log.d("CommonScreenIntAd", "premium:::: ");
                    });
                } else {
                    AsyncTask.execute(new Runnable() {
                        @Override
                        public void run() {
                            checkNotificationInBackgroundOrNot(imageName);
                            navigateResultForCustomFaceAndFaceSwap(imageName);
                            Log.d("CommonScreenIntAd", "premium:::: ");
                        }
                    });
                }


            } else {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isChangeThreadInPushNotificationClass()) {
                    if (remoteValues != null && remoteValues.getFcmInternalDelayToNavigatePackResultScreen() != -1 && remoteValues.getFcmInternalDelayToNavigatePackResultScreen() > 0) {
                        int fcmDelay = remoteValues.getFcmInternalDelayToNavigatePackResultScreen() * 1000;
                        // Post the task with the delay
                        mainHandler.postDelayed(() -> {
                            Log.d("CommonScreenIntAd", "!premium:::: ");

                            checkNotificationInBackgroundOrNot(imageName);
                            navigateResultForCustomFaceAndFaceSwap(imageName);
                        }, fcmDelay); // Delay in milliseconds
                    } else {
                        // If no delay is needed, execute immediately
                        mainHandler.post(() -> {

                            navigateResultForCustomFaceAndFaceSwap(imageName);
                        });
                    }
                } else {
                    AsyncTask.execute(new Runnable() {
                        @Override
                        public void run() {
                            if (remoteValues != null && remoteValues.getFcmInternalDelayToNavigatePackResultScreen() != -1
                                    && remoteValues.getFcmInternalDelayToNavigatePackResultScreen() > 0) {

                                final int fcmDelay = remoteValues.getFcmInternalDelayToNavigatePackResultScreen() * 1000;

                                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                                    @Override
                                    public void run() {

                                        Log.d("asdfffffff", "xxxxxxxxxxxx:::: ");
                                        checkNotificationInBackgroundOrNot(imageName);
                                        navigateResultForCustomFaceAndFaceSwap(imageName);
                                    }
                                }, fcmDelay);
                            } else {
                                Log.d("asdfffffff", "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx:::: ");
                                checkNotificationInBackgroundOrNot(imageName);
                                navigateResultForCustomFaceAndFaceSwap(imageName);
                            }
                        }
                    });
                }
            }
        } else if (message.contains("The video processing is completed successfully")) {

            MyFirebaseLogEvents.logCustomEvent(this,"video_processing_completed");

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isProcessesingActivityOpened()) {
                passTheCommonDataWithIntent();
                mainHandler.post(() -> checkNotificationInBackgroundOrNot(imageName));

                if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                    Log.d("newPremiumFLow", "navigateResultForCustomFaceAndFaceSwap: 1");
                    int visitCount = ShowPremiumScreenCountManeger.getVisitCount(this);
                    if (RemoteValues.getRemoteValues() != null) {
                        if (RemoteValues.getRemoteValues().getSwapCountBeforeSubscriptionPrompt() != -1 && RemoteValues.getRemoteValues().getSwapCountBeforeSubscriptionPrompt() > 0) {
                            if (visitCount >= 0 && visitCount % RemoteValues.getRemoteValues().getSwapCountBeforeSubscriptionPrompt() == 0) {
                                Log.d("newPremiumFLow", "navigateResultForCustomFaceAndFaceSwap: 2");


                                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableFreeVideoSwapFlow()) {
                                    int freevisitCount = FreeVideoTrialCountManager.getVisitCount(this);
                                    if (RemoteValues.getRemoteValues().getFreeVideoTrialCount() != -1 &&
                                            RemoteValues.getRemoteValues().getFreeVideoTrialCount() > 0) {
                                        if (freevisitCount <= RemoteValues.getRemoteValues().getFreeVideoTrialCount()) {
                                            int leftCount = FreeVideoLeftTrialCountManager.getVisitCount(this);
                                            if (leftCount > 0) {
                                                leftCount--;
                                                FreeVideoLeftTrialCountManager.setVisitCount(this, leftCount);
                                                Log.d("LEFTCOUNT", "after decrement: " + leftCount);
                                            } else {
                                                Log.d("LEFTCOUNT", "No left counts to decrement");
                                            }
                                        } else {
                                            Log.d("LEFTCOUNT", "Free visit count exceeds the allowed trial count.");
                                        }
                                    }
                                }


                                Intent intent = new Intent(this, PremiumScreen.class);
                                intent.putExtra("enablePremiumFlowAndChooseAction", "afterGettingResultPremium");
                                intent.putExtra("from", "MyfirebaseClass");
                                intent.putExtra("resultImageId", imageName);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                                startActivity(intent, options.toBundle());
                                if (CommonMethods.getInstance() != null) {
                                    CommonMethods.getInstance().setWhilePurchasingPassTokenID(imageName);
                                }
                                if (Processing.processingInstace != null) {
                                    Processing.processingInstace.finish();
                                }
                                Intent finishProcessingIntent = new Intent(Processing.ACTION_FINISH_PROCESSING);
                                LocalBroadcastManager.getInstance(this).sendBroadcast(finishProcessingIntent);


                            } else {
                                Log.d("newPremiumFLow", "navigateResultForCustomFaceAndFaceSwap: 3");
                                mainHandler.post(this::passDataForVideoSwapIntent);
                            }
                        }

                    }

                } else {
                    Log.d("newPremiumFLow", "navigateResultForCustomFaceAndFaceSwap: 5");
                    mainHandler.post(this::passDataForVideoSwapIntent);
                }

            } else {
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setVideoSwap(true);
                }
                mainHandler.post(() -> checkNotificationInBackgroundOrNot(imageName));
                Log.d("ddd", "handleNotification: run");
            }
        }
    }


    private void backgrounRemovedProcessAndShowing(String string) {
        if (bgRemoveImageNotificationListener != null) {
            String[] parts = string.split(":");
            String value = parts[parts.length - 1].trim();
            bgRemoveImageNotificationListener.onImageUrlReceived(value);
        }
    }


    private void navigateResultForCustomFaceAndFaceSwap(String imageName) {
        passTheCommonDataWithIntent();
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isProcessesingActivityOpened()) {

            if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {

                Log.d("newPremiumFLow", "navigateResultForCustomFaceAndFaceSwap: 1");
                int visitCount = ShowPremiumScreenCountManeger.getVisitCount(this);
                if (RemoteValues.getRemoteValues() != null) {
                    if (RemoteValues.getRemoteValues().getSwapCountBeforeSubscriptionPrompt() != -1 && RemoteValues.getRemoteValues().getSwapCountBeforeSubscriptionPrompt() > 0) {
                        if (visitCount >= 0 && visitCount % RemoteValues.getRemoteValues().getSwapCountBeforeSubscriptionPrompt() == 0) {
                            Log.d("newPremiumFLow", "navigateResultForCustomFaceAndFaceSwap: 2");
                            Intent intent = new Intent(this, PremiumScreen.class);
                            intent.putExtra("enablePremiumFlowAndChooseAction", "afterGettingResultPremium");
                            intent.putExtra("from", "MyfirebaseClass");
                            intent.putExtra("resultImageId", imageName);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                            startActivity(intent, options.toBundle());
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setWhilePurchasingPassTokenID(imageName);
                            }


                            if (Processing.processingInstace != null) {
                                Processing.processingInstace.finish();
                            }
                            Intent finishProcessingIntent = new Intent(Processing.ACTION_FINISH_PROCESSING);
                            LocalBroadcastManager.getInstance(this).sendBroadcast(finishProcessingIntent);

                        } else {
                            Log.d("newPremiumFLow", "navigateResultForCustomFaceAndFaceSwap: 3");
                            resultScreenIntent(imageName);
                        }
                    }
                }

            } else {
                Log.d("newPremiumFLow", "navigateResultForCustomFaceAndFaceSwap: 5");
                resultScreenIntent(imageName);
            }
        }
    }

    private void resultScreenIntent(String imageName) {
        Intent intent = new Intent(this, Result.class);
        intent.putExtra("Inappropriate", "false");
        intent.putExtra("resultImageId", imageName);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
        if (Processing.processingInstace != null && Processing.processingInstace instanceof Processing) {
            startActivity(intent, options.toBundle());
        }
        if (Processing.processingInstace != null) {
            Processing.processingInstace.finish();
        }
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setResultscreenOpen(true);
            CommonMethods.getInstance().setFromResultUserCameBack(false);
            if (!CommonMethods.getInstance().isVideoSwap()) {
            }
        }

        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals("couple")) {
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setCoupleUserCustomFaceUploadedPhotoPath(null);
            }
        }

        Intent finishProcessingIntent = new Intent(Processing.ACTION_FINISH_PROCESSING);
        LocalBroadcastManager.getInstance(this).sendBroadcast(finishProcessingIntent);

    }

    private void handleImagePacksProcessing(String message) {


        if (packCallbackListner != null) {
            Log.d("FacePackBottomProcessing", "set true value");
            packCallbackListner.onResponse(true, message);
        } else {
            Log.d("FacePackBottomProcessing", "packCallbackListner is null ");
        }

        RemoteValues remoteValues = RemoteValues.getRemoteValues();
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isFaceProcessesingActivityOpened()) {
            if (remoteValues != null && remoteValues.getFcmInternalDelayToNavigatePackResultScreen() != -1 && remoteValues.getFcmInternalDelayToNavigatePackResultScreen() > 0) {
                if (remoteValues != null && remoteValues.getFaceSwapTokenUrl() != null) {
                    synchronized (this) {
                        ArrayList<String> imageList = new ArrayList<>();
                        ArrayList<String> beforePurchaseList = new ArrayList<>();
                        String[] images = message.substring(message.indexOf("[") + 1, message.indexOf("]")).replace("'", "").split(", ");
                        for (String image : images) {
                            imageList.add(remoteValues.getFaceSwapTokenUrl() + image);
                            beforePurchaseList.add(remoteValues.getFaceSwapTokenUrl() + image);
                        }
                        Log.d("imageList", "before adding the data FCM  : " + imageList.size());
                        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().afterPurchaseMadeCall()) {
                            Log.d("imageList", "before added data  : " + beforePurchaseList);
                            ArrayListPreferenceHandler handler = new ArrayListPreferenceHandler(this);
                            handler.clearStringArrayList();

                            handler.saveStringArrayList(beforePurchaseList);
                            CommonMethods.getInstance().setFacePackResultArraylistBeforePurchase(beforePurchaseList);
                        }


                        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().afterPurchaseMadeCall()) {

                            Log.d("imageList", "after paid also block executing");

                            String[] placeholderImages = getPlaceholderImages();
                            ArrayList<String> placeholderList = new ArrayList<>(Arrays.asList(placeholderImages));
                            Collections.shuffle(placeholderList);
                            placeholderList.toArray(placeholderImages);

                            int packImageTotalCount = getPackImageTotalCount();
                            int currentSize = imageList.size();
                            int placeholdersNeeded = Math.min(packImageTotalCount - currentSize, placeholderImages.length);

                            for (int i = 0; i < placeholdersNeeded; i++) {
                                imageList.add(placeholderImages[i]);
                                Log.d("finalData", "afterAdded : " + imageList.size());
                            }

                            Log.d("finalData", "finalCount : " + imageList.size());
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setFacePackResultArraylist(imageList);
                            }

                        }

                        int timeToWaitForFacepack2ndReq = remoteValues.getFcmInternalDelayToNavigatePackResultScreen() * 1000;

                        Log.d("imageList", "1    time to wait time for face packs : " + timeToWaitForFacepack2ndReq);

                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            Intent intent = new Intent(this, FacePackResultActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
                            startActivity(intent, options.toBundle());

                        }, timeToWaitForFacepack2ndReq);

                    }
                }

            }
        }
    }


    private String[] getPlaceholderImages() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedGender() != null) {
            if (CommonMethods.getInstance().getSelectedGender().equals("Male")) {
                return new String[]{"pack_dummy_m_1", "pack_dummy_m_2", "pack_dummy_m_3", "pack_dummy_m_4", "pack_dummy_m_5", "pack_dummy_m_6", "pack_dummy_m_7", "pack_dummy_m_8", "pack_dummy_m_9", "pack_dummy_m_10", "pack_dummy_m_11", "pack_dummy_m_12", "pack_dummy_m_13", "pack_dummy_m_14"};
            } else {
                return new String[]{"pack_dummy_w_1", "pack_dummy_w_2", "pack_dummy_w_3", "pack_dummy_w_4", "pack_dummy_w_5", "pack_dummy_w_6", "pack_dummy_w_7", "pack_dummy_w_8", "pack_dummy_w_9", "pack_dummy_w_10", "pack_dummy_w_11", "pack_dummy_w_12", "pack_dummy_w_13", "pack_dummy_w_14"};
            }
        }
        return new String[0];
    }

    private int getPackImageTotalCount() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTotalPackItemCount() != null) {
            return Integer.parseInt(CommonMethods.getInstance().getTotalPackItemCount());
        }
        return 14; // Default count if not available
    }

    private void handleFaceNotFoundNotification() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isProcessesingActivityOpened()) {
            Intent intent = new Intent(this, NotifyDialogActivity.class);
            intent.putExtra("type", "face_not_found");
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
            startActivity(intent, options.toBundle());
        }
    }


    private void checkNotificationInBackgroundOrNot(String imageName) {
        CommonMethods commonMethods = CommonMethods.getInstance();

        Log.d("CheckNotification", "Method called with imageName: " + imageName);

        if (commonMethods != null) {
            Log.d("CheckNotification", "CommonMethods instance is not null.");

            boolean isFCMcome = commonMethods.isNotificationReceived();
            boolean processesingActivityOpened = commonMethods.isProcessesingActivityOpened();


            Log.d("CheckNotification", "isFCMcome: " + isFCMcome + ", isResultscreenOpen: " + processesingActivityOpened);

            if (!isFCMcome) {
                if (Splash.splashInstance != null && Splash.splashInstance.successIds != null) {
                    Splash.splashInstance.successIds.add(imageName);
                    Log.d("CheckNotification", "Image name added to successIds: " + imageName);
                } else {
                    Log.w("CheckNotification", "Splash instance or successIds is null.");
                }
            } else if (!processesingActivityOpened) {
                Intent intent = new Intent(getApplicationContext(), NotifyDialogActivity.class);
                intent.putExtra("forPacksAlso", msgFrom);
                intent.putExtra("imageID", imageName);
                intent.putExtra("msgFromFCM", msgFrom);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                Log.d("CheckNotification", "Starting NotifyDialogActivity with imageID: " + imageName);
                startActivity(intent);

                Log.d("NotifyDialogActivity", "checkNotificationInBackgroundOrNot: " + msgFrom);
            }
        } else {
            Log.e("CheckNotification", "CommonMethods instance is null.");
        }
    }

    private void checkNotifcationForFacePack(String imageName) {
        CommonMethods commonMethods = CommonMethods.getInstance();

        Log.d("CheckNotification", "Method called with imageName: " + imageName);

        if (commonMethods != null) {
            Log.d("CheckNotification", "CommonMethods instance is not null.");

            boolean isFCMcome = commonMethods.isNotificationReceived();
            boolean faceProcessesingActivityOpened = commonMethods.isFaceProcessesingActivityOpened();


            Log.d("CheckNotification", "isFCMcome: " + isFCMcome + ", isResultscreenOpen: " + faceProcessesingActivityOpened);

            if (!isFCMcome) {
                if (Splash.splashInstance != null && Splash.splashInstance.successIds != null) {
                    Splash.splashInstance.successIds.add(imageName);
                    Log.d("CheckNotification", "Image name added to successIds: " + imageName);
                } else {
                    Log.w("CheckNotification", "Splash instance or successIds is null.");
                }
            } else if (!faceProcessesingActivityOpened) {
                Intent intent = new Intent(getApplicationContext(), NotifyDialogActivity.class);
                intent.putExtra("forPacksAlso", msgFrom);
                intent.putExtra("imageID", imageName);
                intent.putExtra("msgFromFCM", msgFrom);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                Log.d("CheckNotification", "Starting NotifyDialogActivity with imageID: " + imageName);
                startActivity(intent);

                Log.d("NotifyDialogActivity", "checkNotificationInBackgroundOrNot: " + msgFrom);
            }
        } else {
            Log.e("CheckNotification", "CommonMethods instance is null.");
        }
    }


    private void handleAbortedNotification() {
        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isProcessesingActivityOpened() || CommonMethods.getInstance() != null && CommonMethods.getInstance().isFaceProcessesingActivityOpened()) {
            Intent intent = new Intent(this, NotifyDialogActivity.class);
            intent.putExtra("type", "aborted");
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
            startActivity(intent, options.toBundle());
        }
    }

    public void passDataForVideoSwapIntent() {
        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableFreeVideoSwapFlow()) {
            int freevisitCount = FreeVideoTrialCountManager.getVisitCount(this);
            if (RemoteValues.getRemoteValues().getFreeVideoTrialCount() != -1 &&
                    RemoteValues.getRemoteValues().getFreeVideoTrialCount() > 0) {
                if (freevisitCount <= RemoteValues.getRemoteValues().getFreeVideoTrialCount()) {
                    int leftCount = FreeVideoLeftTrialCountManager.getVisitCount(this);
                    if (leftCount > 0) {
                        leftCount--;
                        FreeVideoLeftTrialCountManager.setVisitCount(this, leftCount);
                        Log.d("LEFTCOUNT", "after decrement: " + leftCount);
                    } else {
                        Log.d("LEFTCOUNT", "No left counts to decrement");
                    }
                } else {
                    Log.d("LEFTCOUNT", "Free visit count exceeds the allowed trial count.");
                }
            }
        }

        // Start Result Activity with custom animation
        Intent intent = new Intent(this, Result.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ActivityOptions options = ActivityOptions.makeCustomAnimation(this, R.anim.slide_in_right, R.anim.slide_out_left);
        startActivity(intent, options.toBundle());

        // Finish the Processing activity if it's running
        if (Processing.processingInstace != null) {
            Processing.processingInstace.finish();
        }

    }

    private void passTheCommonDataWithIntent() {

        if (!CommonMethods.getInstance().isResultBottomItemClicked()) {
            int visitCount = CommonScreenAdCountManager.getVisitCount(this);
            Log.d("RDDDDDDDDDD", "msg before :::: " + visitCount);
            visitCount++;
            Log.d("RDDDDDDDDDD", "msg after :::: " + visitCount);
            CommonScreenAdCountManager.setVisitCount(this, visitCount);

        } else {
            Log.d("RDDDDDDDDDD", " false case in firebase class");
        }

        int visitPremiumScreenCount = ShowPremiumScreenCountManeger.getVisitCount(this);
        visitPremiumScreenCount++;
        ShowPremiumScreenCountManeger.setVisitCount(this, visitPremiumScreenCount);

        int commonScreenRewadAdDialogCount = CommonScreenAdCountManagerForBottomReward.getVisitCount(this);
        commonScreenRewadAdDialogCount++;
        CommonScreenAdCountManagerForBottomReward.setVisitCount(this, commonScreenRewadAdDialogCount);

    }

    private boolean isAppInForeground() {
        ActivityManager activityManager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> appProcesses = activityManager.getRunningAppProcesses();
        if (appProcesses == null) return false;
        for (ActivityManager.RunningAppProcessInfo appProcess : appProcesses) {
            if (appProcess.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) {
                return appProcess.processName.equals(getPackageName());
            }
        }
        return false;
    }
}
