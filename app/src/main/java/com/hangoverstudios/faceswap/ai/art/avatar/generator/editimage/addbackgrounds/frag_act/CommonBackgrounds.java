package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.frag_act;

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

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.DataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addbackgrounds.adapter.BackGroundChangeAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.util.ArrayList;

public class CommonBackgrounds extends Fragment {


    private final ArrayList<DataModel> imageList = new ArrayList<>();
    private final Bundle bundle = new Bundle();
    /**
     * written by rohith desai
     * Date:11/11/2025
     **/


    private String backgroundCatName;
    private View view;
    private String jsonData;
    private RecyclerView recyclerViewBackgrounds;
    private FirebaseAnalytics firebaseAnalytics;
    private Fragment fragment;

    public CommonBackgrounds() {
        // Default constructor
    }


    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
    }


    public CommonBackgrounds(Fragment fragment, String backgroundCatName) {
        this.fragment = fragment;
        this.backgroundCatName = backgroundCatName;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firebaseAnalytics = FirebaseAnalytics.getInstance(requireContext());
        bundle.putString("Screen", "Backgrounds");

        // Retrieve JSON data from RemoteValues safely
        RemoteValues remoteValues = RemoteValues.getRemoteValues();
        if (remoteValues != null && remoteValues.getBackgroundJson() != null) {
            jsonData = remoteValues.getBackgroundJson();
        } else {
            Log.e("CommonBackgrounds", "RemoteValues or BackgroundJson is null");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_common_backgrounds, container, false);
        recyclerViewBackgrounds = view.findViewById(R.id.recyclerView_backgrounds);

        // Check for non-null jsonData and load the list
        if (jsonData != null && !jsonData.isEmpty() && backgroundCatName != null) {
            if (imageList != null) {
                imageList.clear();
            }
            if (imageList != null) {
                if (CommonMethods.getInstance() != null) {
                    imageList.addAll(CommonMethods.getInstance().getFrameDataModels(jsonData, backgroundCatName));
                }
            }
        } else {
            Log.e("CommonBackgrounds", "JSON data is null or empty");
        }
        setupRecyclerView();

        return view;
    }

    private void setupRecyclerView() {
        if (recyclerViewBackgrounds != null) {
            BackGroundChangeAdapter adapter = new BackGroundChangeAdapter(fragment, imageList, requireContext(), firebaseAnalytics, bundle);
            StaggeredGridLayoutManager gridLayoutManager = new StaggeredGridLayoutManager(4, StaggeredGridLayoutManager.VERTICAL);
            recyclerViewBackgrounds.setLayoutManager(gridLayoutManager);
            recyclerViewBackgrounds.setAdapter(adapter);
        } else {
            Log.e("CommonBackgrounds", "RecyclerView is null");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up any resources if needed
        if (imageList != null) {
            imageList.clear();
        }
    }
}
