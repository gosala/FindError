package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.frag_act;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ImageBitmapLoaderTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.PrivateImageSaver;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.removebgAPI.RemoveBackgroundSingleton;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.BgRemoveImageNotificationListener;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.notificationService.MyFirebaseMessagingService;

import java.io.File;

public class RemoveBGFragment extends BottomSheetDialogFragment implements RemoveBackgroundSingleton.Callback, BgRemoveImageNotificationListener {


    /**
     * written by rohith desai
     * Date:11/11/2025
     **/


    private Bitmap userBitmap;
    private ImageView gifImageView;

    // Constructors

    public RemoveBGFragment() {

    }



    public RemoveBGFragment(Bitmap bitmap) {
        this.userBitmap = bitmap;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
     BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);

     bottomSheetDialog.setCanceledOnTouchOutside(false);

     bottomSheetDialog.setOnShowListener(dialog -> {
         BottomSheetDialog d = (BottomSheetDialog) dialog;
         View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
         if (bottomSheet != null) {
             BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
             behavior.setHideable(false);
             behavior.setDraggable(false);
             Drawable background = ContextCompat.getDrawable(requireActivity(), R.drawable.shape_bottom_sheet_edit);
             bottomSheet.setBackground(background);
         }
     });

     // Prevent dialog from closing on back press
     bottomSheetDialog.setOnKeyListener((dialog, keyCode, event) -> keyCode == android.view.KeyEvent.KEYCODE_BACK);

     return bottomSheetDialog;
    }


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.TransparentBottomSheetDialog);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_remove_b_g, container, false);
        MyFirebaseMessagingService.setImageUrlListener(this);
        gifImageView = view.findViewById(R.id.gifImageView);

        view.findViewById(R.id.cancel_dialog).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        view.findViewById(R.id.continue_to_remove_bg).setOnClickListener(v -> {
            if (userBitmap != null) {
                File userImageFile = PrivateImageSaver.getInstance().saveImageToInternalStorage(requireActivity(), userBitmap, "fsm_private_img");
                String fcmToken = null;
                String appCheckToken = null;
                if (CommonMethods.getInstance() != null) {
                    if (CommonMethods.getInstance().getFcmToken() != null) {
                        fcmToken = CommonMethods.getInstance().getFcmToken();
                    }
                    if (CommonMethods.getInstance().getTokenGenerated() != null) {
                        appCheckToken = CommonMethods.getInstance().getTokenGenerated();
                    }
                }
                if (appCheckToken != null && fcmToken != null) {
                    RemoveBackgroundSingleton.getInstance().uploadImage(requireActivity(), fcmToken, appCheckToken, userImageFile, RemoveBGFragment.this);
                    Glide.with(requireActivity()).asGif().load(R.drawable.ai_sparksl).into(gifImageView);
                    view.findViewById(R.id.continue_to_remove_bg).setForeground(new ColorDrawable(0xBC000000));
                    view.findViewById(R.id.continue_to_remove_bg).setClickable(false);
                    view.findViewById(R.id.cancel_dialog).setVisibility(View.GONE);
                }
            }else{

            }
        });
        return view;
    }


    @Override
    public void onResponse(String response) {
        Log.d("SuccessListener", " onResponse frg  22222222: " + response);

    }

  /*  @Override
    public void onFailure(Exception e) {
        Log.d("SuccessListener", "Exception: " + e);

        if (isAdded() && !isRemoving() && !isDetached()) {
            // Show the bottom sheet when failure occurs
            dismiss();
            NoServerFoundDialogFragment noServerFoundDialogFragment = NoServerFoundDialogFragment.newInstance();
            noServerFoundDialogFragment.show(getParentFragmentManager(), noServerFoundDialogFragment.getTag());
        } else {
            Log.d("RemoveBGFragment", "Fragment not attached or being removed, dialog not shown.");
        }
    }*/


    @Override
    public void onFailure(Exception e) {
        Log.d("SuccessListener", "Exception: " + e);

        if (isAdded() && !isRemoving() && !isDetached()) {
            try {
                dismissAllowingStateLoss(); // Prevents the exception
                NoServerFoundDialogFragment noServerFoundDialogFragment = NoServerFoundDialogFragment.newInstance();
                noServerFoundDialogFragment.show(getParentFragmentManager(), noServerFoundDialogFragment.getTag());
            } catch (IllegalStateException ex) {
                Log.e("RemoveBGFragment", "Failed to dismiss or show dialog: " + ex.getMessage());
            }
        } else {
            Log.d("RemoveBGFragment", "Fragment not attached or being removed, dialog not shown.");
        }
    }





   /* @Override
    public void onImageUrlReceived(String tocken) {
        Log.d("SuccessListener", "onImageUrlReceived frg: " + tocken);
        try {
            if (tocken == null || tocken.isEmpty()) {
                Log.e("Error", "Received empty or null token");
                return;
            }

            double requestId = Double.parseDouble(tocken); // Token parsing with check
            String apiUrl = null;

            // Safely get the remote URL
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getRemoveBGTokenUrl() != null) {
                apiUrl = RemoteValues.getRemoteValues().getRemoveBGTokenUrl();
            } else {
                Log.e("Error", "Remote URL is null");
                return; // Exit if no API URL is available
            }

            String imageUrl = apiUrl + requestId;

            // Make sure the activity is still valid before starting the background task
            if (isAdded() && requireActivity() != null) {
                new ImageBitmapLoaderTask(requireActivity()).execute(imageUrl);
            } else {
                Log.e("Error", "Activity is not attached or invalid");
                return;
            }

            // Use a Handler to delay the next action
            new Handler(requireActivity().getMainLooper()).postDelayed(() -> {
                if (isAdded() && !isRemoving() && !isDetached()) {
                    // Safely dismiss the current dialog
                    dismiss();

                    // Safely create and show the new fragment
                    BackgroundFragEdit backgroundFragEdit = new BackgroundFragEdit();
                    backgroundFragEdit.show(getParentFragmentManager(), "BackgroundFragEdit");

                } else {
                    Log.d("RemoveBGFragment", "Fragment not attached, being removed, or detached.");
                }
            }, 500);

        } catch (NumberFormatException e) {
            Log.e("Error", "Failed to parse token as a number: " + e.getMessage());
        } catch (Exception e) {
            Log.e("Error", "An unexpected error occurred: " + e.getMessage());
        }
    }
*/

    @Override
    public void onImageUrlReceived(String tocken) {
        Log.d("SuccessListener", "onImageUrlReceived frg: " + tocken);
        try {
            if (tocken == null || tocken.isEmpty()) {
                Log.e("Error", "Received empty or null token");
                return;
            }

            double requestId = Double.parseDouble(tocken); // Token parsing with check
            String apiUrl = null;

            // Safely get the remote URL
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getRemoveBGTokenUrl() != null) {
                apiUrl = RemoteValues.getRemoteValues().getRemoveBGTokenUrl();
            } else {
                Log.e("Error", "Remote URL is null");
                return; // Exit if no API URL is available
            }

            String imageUrl = apiUrl + requestId;

            // Make sure the activity is still valid before starting the background task
            if (isAdded() && requireActivity() != null) {
                new ImageBitmapLoaderTask(requireActivity()).execute(imageUrl);
            } else {
                Log.e("Error", "Activity is not attached or invalid");
                return;
            }

            // Use a Handler to delay the next action
            new Handler(requireActivity().getMainLooper()).postDelayed(() -> {
                if (isAdded() && !isRemoving() && !isDetached() && !isStateSaved()) {
                    // Safely dismiss the current dialog
                    dismissAllowingStateLoss();

                    // Safely create and show the new fragment
                    BackgroundFragEdit backgroundFragEdit = new BackgroundFragEdit();
                    backgroundFragEdit.show(getParentFragmentManager(), "BackgroundFragEdit");


                } else {
                    Log.d("RemoveBGFragment", "Fragment not in a valid state for transactions.");
                }
            }, 500);

        } catch (NumberFormatException e) {
            Log.e("Error", "Failed to parse token as a number: " + e.getMessage());
        } catch (Exception e) {
            Log.e("Error", "An unexpected error occurred: " + e.getMessage());
        }
    }

}
