package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackapibprocessing;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.GridLayoutManager;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.frag_act.NoServerFoundDialogFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.api.FaceSwapApiCall;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackResultActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackadapter.FacePackResultPremiumAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.PackCallback;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService.MyFirebaseMessagingService;

import java.util.ArrayList;

/**
 * A BottomSheetDialogFragment to handle face pack processing operations.
 * Displays a bottom sheet and listens for broadcast messages to handle various states.
 */
public class FacePackBottomProcessesing extends BottomSheetDialogFragment implements PackCallback {

    private static final String TAG = "FacePackBottomProcessing";
    private BroadcastReceiver abortedReceiver;

    public FacePackBottomProcessesing() {
    }


    /**
     * Sets up the dialog's style.
     *
     * @param savedInstanceState Bundle containing the state of the fragment.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.TransparentBottomSheetDialog);
        setupAbortedReceiver();
    }

    /**
     * Configures the BroadcastReceiver to listen for notifications about aborted operations.
     */
    private void setupAbortedReceiver() {
        abortedReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String imageName = intent != null ? intent.getStringExtra("image_name") : null;
                if ("faceNotFound".equals(imageName) || "abortedAboutExceptFace".equals(imageName)) {
                    if (isAdded()) {
                        requireActivity().runOnUiThread(FacePackBottomProcessesing.this::showNoServerDialog);
                    }
                }
            }
        };
    }

    /**
     * Displays a dialog to indicate that the server was not found.
     */
    private void showNoServerDialog() {
        if (isAdded() && !isRemoving() && !isDetached()) {
            try {
                dismissAllowingStateLoss();
                NoServerFoundDialogFragment noServerFoundDialogFragment = NoServerFoundDialogFragment.newInstance();
                noServerFoundDialogFragment.show(getParentFragmentManager(), NoServerFoundDialogFragment.class.getSimpleName());
            } catch (IllegalStateException ex) {
                Log.e(TAG, "Failed to dismiss or show dialog: " + ex.getMessage());
            }
        } else {
            Log.d(TAG, "Fragment not attached or being removed, dialog not shown.");
        }
    }

    /**
     * Customizes the appearance and behavior of the bottom sheet dialog.
     *
     * @param savedInstanceState Bundle containing the state of the fragment.
     * @return A customized BottomSheetDialog instance.
     */

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);

        // Set up the dialog behavior on show
        bottomSheetDialog.setOnShowListener(dialog -> {
            BottomSheetDialog d = (BottomSheetDialog) dialog;
            View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);

            if (bottomSheet != null) {
                // Set custom background with null check for drawable
                Drawable background = ContextCompat.getDrawable(requireActivity(), R.drawable.bottom_sheet_process);
                if (background != null) {
                    bottomSheet.setBackground(background);
                } else {
                    Log.e(TAG, "Background drawable is null.");
                }

                // Configure BottomSheetBehavior
                BottomSheetBehavior<View> bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
                if (bottomSheetBehavior != null) {
                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                    bottomSheetBehavior.setDraggable(false);
                } else {
                    Log.e(TAG, "BottomSheetBehavior is null.");
                }
            } else {
                Log.e(TAG, "Bottom sheet view is null.");
            }
        });

        // Prevent closing the dialog when the back button is pressed
        bottomSheetDialog.setOnKeyListener((dialog, keyCode, event) -> {
            if (keyCode == android.view.KeyEvent.KEYCODE_BACK && event.getAction() == android.view.KeyEvent.ACTION_UP) {
                Log.d(TAG, "Back button pressed, but dialog will not close.");
                return true; // Consume the back button press
            }
            return false; // Allow other key events to propagate
        });

        bottomSheetDialog.setCanceledOnTouchOutside(false);
        bottomSheetDialog.setCancelable(false);
        return bottomSheetDialog;
    }

    /**
     * Inflates the fragment's layout and starts the API call process.
     *
     * @param inflater           LayoutInflater for inflating views.
     * @param container          ViewGroup for attaching views.
     * @param savedInstanceState Bundle containing the state of the fragment.
     * @return The root view of the inflated layout.
     */
    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_face_pack_bottom_processesing, container, false);
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(abortedReceiver, new IntentFilter("aborted_notifications"));
        MyFirebaseMessagingService.setImageUrlListener(this);

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setFaceProcessesingActivityOpened(true);
        }


        Glide.with(requireContext())
                .asGif()
                .load(R.drawable.processing_)
                .into((ImageView) view.findViewById(R.id.facePackProcessingGif));

        startFaceSwapApiCall();
        return view;
    }

    @Override
    public void dismiss() {
        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setFaceProcessesingActivityOpened(false);
        }
        super.dismiss();
    }

    /**
     * Initiates the FaceSwap API call in a background thread.
     */
    private void startFaceSwapApiCall() {
        new Thread(() -> {
            try {
                new FaceSwapApiCall(requireActivity()).execute();
            } catch (IllegalStateException ex) {
                Log.e(TAG, "Activity not available, FaceSwapApiCall not started: " + ex.getMessage());
            }
        }).start();
    }


    /**
     * Cleans up resources and unregisters the BroadcastReceiver.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unregisterReceiverSafely();
    }

    /**
     * Safely unregisters the BroadcastReceiver to avoid memory leaks.
     */
    private void unregisterReceiverSafely() {
        if (abortedReceiver != null && getActivity() != null) {
            LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(abortedReceiver);
        }
    }


    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onResponse(boolean t, String message) {
        if (t && message != null) {
            Log.d(TAG, "Response: true.");

            if (isAdded() && !isRemoving() && !isDetached()) {
                dismiss();

                try {
                    RemoteValues remoteValues = RemoteValues.getRemoteValues();
                    if (remoteValues == null) {
                        Log.e(TAG, "RemoteValues instance is null.");
                        return;
                    }
                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getFacePackResultArraylistBeforePurchase() != null && !CommonMethods.getInstance().getFacePackResultArraylistBeforePurchase().isEmpty()) {

                        ArrayList<String> imageList = CommonMethods.getInstance().getFacePackResultArraylistBeforePurchase();


                        if (imageList == null) {
                            imageList = new ArrayList<>();
                        }


                        // Log message before parsing
                        Log.d("Message", message);

                        // Safely handle substring and split to prevent errors
                        String imageData = message.substring(message.indexOf("[") + 1, message.indexOf("]"));
                        if (imageData.isEmpty()) {
                            Log.e(TAG, "No images found in the message.");
                            return;
                        }

                        String[] images = imageData.replace("'", "").split(", ");
                        for (String image : images) {
                            String imageUrl = remoteValues.getFaceSwapTokenUrl() + image;
                            imageList.add(imageUrl);
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setFacePackResultArraylist(imageList);
                            }
                        }


                        // Log the populated image list
                        Log.d("imageList", "AFTER adding" + imageList.toString());

                        // Check if the activity instance is valid
                        if (FacePackResultActivity.facePackResultActivityInstance != null) {
                            Log.d("ActivityInstance", "Instance: " + FacePackResultActivity.facePackResultActivityInstance);

                            ArrayList<String> finalImageList = imageList;
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setFinalArrylistForSavingImage(finalImageList);
                            }
                            FacePackResultActivity.facePackResultActivityInstance.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (FacePackResultActivity.facePackResultActivityInstance != null) {
                                        FacePackResultActivity.facePackResultActivityInstance.facePackRecPremium.setVisibility(View.VISIBLE);
                                        FacePackResultActivity.facePackResultActivityInstance.linLayPack.setVisibility(View.GONE);

                                        GridLayoutManager layoutManager = new GridLayoutManager(FacePackResultActivity.facePackResultActivityInstance, 2);
                                        FacePackResultActivity.facePackResultActivityInstance.facePackRecPremium.setLayoutManager(layoutManager);


                                        FacePackResultPremiumAdapter facePackResultPremiumAdapter = new FacePackResultPremiumAdapter(
                                                FacePackResultActivity.facePackResultActivityInstance,
                                                FacePackResultActivity.facePackResultActivityInstance,
                                                finalImageList
                                        );

                                        FacePackResultActivity.facePackResultActivityInstance.facePackRecPremium.setAdapter(facePackResultPremiumAdapter);
                                        facePackResultPremiumAdapter.notifyDataSetChanged();

                                        if (FacePackResultActivity.facePackResultActivityInstance != null) {
                                            FacePackResultActivity.facePackResultActivityInstance.savePacks.setVisibility(View.VISIBLE);
                                        }


                                    } else {
                                        Log.e(TAG, "FacePackResultActivity instance is null on UI thread.");
                                    }
                                }
                            });
                        }
                    } else {
                        Log.d(TAG, "facePackResultActivityInstance is null");
                    }

                } catch (IndexOutOfBoundsException e) {
                    Log.e(TAG, "Error parsing message: " + e.getMessage(), e);
                } catch (Exception ex) {
                    Log.e(TAG, "Failed to set data or dismiss dialog: " + ex.getMessage(), ex);
                }

               /* try {
                    RemoteValues remoteValues = RemoteValues.getRemoteValues();
                    if (remoteValues == null) {
                        Log.e(TAG, "RemoteValues instance is null.");
                        return;
                    }

                    ArrayListPreferenceHandler handler = new ArrayListPreferenceHandler(requireActivity());


                    if (handler != null && handler.getStringArrayList() != null && handler.getStringArrayList().size() > 0 && !handler.getStringArrayList().isEmpty()) {


                        ArrayList<String> imageList = handler.getStringArrayList();

                        Log.e("finalArrayAfterPurchase", imageList.toString());
                        // Log message before parsing
                        Log.d("Message", message);

                        // Safely handle substring and split to prevent errors
                        String imageData = message.substring(message.indexOf("[") + 1, message.indexOf("]"));
                        if (imageData.isEmpty()) {
                            Log.e(TAG, "No images found in the message.");
                            return;
                        }

                        String[] images = imageData.replace("'", "").split(", ");
                        for (String image : images) {
                            String imageUrl = remoteValues.getFaceSwapTokenUrl() + image;
                            imageList.add(imageUrl);
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setFacePackResultArraylist(imageList);
                            }
                        }

                        Log.e("finalArrayAfterPurchase", "After adding final arraylist " + imageList.toString());


                        // Log the populated image list

                        // Check if the activity instance is valid
                        if (FacePackResultActivity.facePackResultActivityInstance != null) {
                            Log.d("ActivityInstance", "Instance: " + FacePackResultActivity.facePackResultActivityInstance);

                            ArrayList<String> finalImageList = imageList;
                            if (CommonMethods.getInstance() != null) {
                                CommonMethods.getInstance().setFinalArrylistForSavingImage(finalImageList);
                            }
                            FacePackResultActivity.facePackResultActivityInstance.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (FacePackResultActivity.facePackResultActivityInstance != null) {
                                        FacePackResultActivity.facePackResultActivityInstance.facePackRecPremium.setVisibility(View.VISIBLE);
                                        FacePackResultActivity.facePackResultActivityInstance.linLayPack.setVisibility(View.GONE);

                                        GridLayoutManager layoutManager = new GridLayoutManager(FacePackResultActivity.facePackResultActivityInstance, 2);
                                        FacePackResultActivity.facePackResultActivityInstance.facePackRecPremium.setLayoutManager(layoutManager);


                                        FacePackResultPremiumAdapter facePackResultPremiumAdapter = new FacePackResultPremiumAdapter(
                                                FacePackResultActivity.facePackResultActivityInstance,
                                                FacePackResultActivity.facePackResultActivityInstance,
                                                finalImageList
                                        );

                                        FacePackResultActivity.facePackResultActivityInstance.facePackRecPremium.setAdapter(facePackResultPremiumAdapter);
                                        facePackResultPremiumAdapter.notifyDataSetChanged();

                                        if (FacePackResultActivity.facePackResultActivityInstance != null) {
                                            FacePackResultActivity.facePackResultActivityInstance.savePacks.setVisibility(View.VISIBLE);
                                        }


                                    } else {
                                        Log.e(TAG, "FacePackResultActivity instance is null on UI thread.");
                                    }
                                }
                            });
                        }
                    } else {
                        Log.d(TAG, "facePackResultActivityInstance is null");
                    }

                } catch (IndexOutOfBoundsException e) {
                    Log.e(TAG, "Error parsing message: " + e.getMessage(), e);
                } catch (Exception ex) {
                    Log.e(TAG, "Failed to set data or dismiss dialog: " + ex.getMessage(), ex);
                }*/
            } else {
                Log.d(TAG, "Fragment not attached or being removed, dialog not shown.");
            }
        } else {
            Log.d(TAG, "Response: false.");
        }
    }


}
