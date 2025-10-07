package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addstickers.frag_act;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addstickers.adapter.StickerViewAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;
import java.util.List;

public class StickerFragment extends BottomSheetDialogFragment {


    /**
     * written by rohith desai
     * Date:11/11/2025
     **/


    private static final String TAG = "StickerFragment";

    private final ArrayList<String> imageList = new ArrayList<>();
    private String jsonData;
    private String stickerType;
    private RecyclerView recyclerViewStickers;
    private Fragment fragment;

    // Empty constructor for Fragment
    public StickerFragment() {
    }

    // Constructor to pass stickerType
    public StickerFragment(Fragment fragment,String stickerType) {
        this.fragment = fragment;
        this.stickerType = stickerType;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sticker, container, false);

        // Initialize RecyclerView
        recyclerViewStickers = view.findViewById(R.id.recyclerView_stickers);

        // Clear the image list before populating it again
        imageList.clear();

        // Fetch the sticker JSON from RemoteValues, if available
        jsonData = (RemoteValues.getRemoteValues() != null) ? RemoteValues.getRemoteValues().getStickerJson() : null;

        // Check if jsonData is valid before proceeding
        if (jsonData != null && !jsonData.isEmpty()) {
            Log.d(TAG, "Sticker JSON Data: " + jsonData);

            // Get sticker images based on stickerType
            List<String> stickers = CommonMethods.getInstance().getFrameUrlPaths(jsonData, stickerType);

            if (stickers != null && !stickers.isEmpty()) {
                imageList.addAll(stickers);
            } else {
                Log.w(TAG, "No stickers found for the given type: " + stickerType);
            }

        } else {
            Log.e(TAG, "Sticker JSON Data is null or empty");
        }

        // Setup RecyclerView
        setupRecyclerView();

        return view;
    }

    private void setupRecyclerView() {
        if (recyclerViewStickers != null && imageList != null && !imageList.isEmpty()) {
            // Avoiding ANRs by making sure adapter operations are handled properly
            try {
                StickerViewAdapter adapter = new StickerViewAdapter(fragment,imageList, requireActivity());

                // Configure the StaggeredGridLayoutManager with 6 columns
                StaggeredGridLayoutManager gridLayoutManager = new StaggeredGridLayoutManager(6, StaggeredGridLayoutManager.VERTICAL);
                recyclerViewStickers.setLayoutManager(gridLayoutManager);
                recyclerViewStickers.setAdapter(adapter);

            } catch (Exception e) {
                Log.e(TAG, "Error setting up RecyclerView: ", e);
            }
        } else {
            Log.e(TAG, "RecyclerView is null in setupRecyclerView");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clear the imageList to prevent memory leaks
        imageList.clear();
    }

    @Override
    public void onDetach() {
        super.onDetach();
        // Perform any cleanup when the fragment is detached
        recyclerViewStickers = null;
    }
}
