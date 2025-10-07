package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.frag_act;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;


public class NoServerFoundDialogFragment extends BottomSheetDialogFragment {


    /**
     * written by rohith desai
     * Date:11/11/2025
     **/


    public NoServerFoundDialogFragment() {
        // Required empty public constructor
    }

    public static NoServerFoundDialogFragment newInstance() {
        return new NoServerFoundDialogFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.TransparentBottomSheetDialog);
    }


    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }


    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        bottomSheetDialog.setOnShowListener(dialog -> {
            BottomSheetDialog d = (BottomSheetDialog) dialog;
            View bottomSheet = d.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                Drawable background = ContextCompat.getDrawable(requireActivity(), R.drawable.shape_bottom_sheet_edit);
                bottomSheet.setBackground(background);
                BottomSheetBehavior<View> bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                bottomSheetBehavior.setDraggable(false);
            }
        });
        bottomSheetDialog.setCanceledOnTouchOutside(false);

        return bottomSheetDialog;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.no_server_bottom_sheet, container, false);
        view.findViewById(R.id.cancel_warning_dialog_b_s).setOnClickListener(v -> dismiss());
        return view;
    }
}
