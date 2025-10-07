package com.hangoverstudios.faceswap.ai.art.avatar.generator.fragments;


import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.TempApiRequestTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.DataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters.ImageAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class CommonFrag extends Fragment {
    public static RecyclerView recyclerView;
    private final Bundle trythisBundle = new Bundle();
    private final Object lock = new Object();
    public ArrayList<DataModel> imageList;
    private ProgressBar progressBarLoader;
    private FrameLayout dummyScollView;
    private FirebaseAnalytics firebaseAnalytics;
    private String categoryName;
    private String jsonData, filterType;
    private View view;
    private ImageAdapter adapter;
    private int oldSize;

    public CommonFrag() {
    }

    public CommonFrag(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_common, container, false);
        return view;
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onResume() {
        super.onResume();



    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);


    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

//        Executors.newSingleThreadExecutor().execute(() -> {
        new Handler(Looper.getMainLooper()).post(() -> {

            if (!isAdded() || getActivity() == null || isDetached()) {
                return;
            }

            FrameLayout ad_view_frames_list = view.findViewById(R.id.ad_view_frames_list);
            View layoutShimmer = view.findViewById(R.id.layoutShimmer);
            if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                if (Splash.splashInstance != null) {
                    if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableCollapsingBannerInFaceSwapSeeAll()) {
                        Splash.splashInstance.bannerAdShowCollapsible(requireActivity(), layoutShimmer, ad_view_frames_list, getString(R.string.banner_ad_common_frag));
                    } else {
                        ad_view_frames_list.setVisibility(View.GONE);
                    }
                }
            } else {
                ad_view_frames_list.setVisibility(View.GONE);
            }

            recyclerView = view.findViewById(R.id.recyclerView_common);
            progressBarLoader = view.findViewById(R.id.progress_bar);
            dummyScollView = view.findViewById(R.id.dummyScollView);



            firebaseAnalytics = FirebaseAnalytics.getInstance(view.getContext());
            trythisBundle.putString("Screen", "TraditionalCat");
            imageList = new ArrayList<>();


            if (CommonMethods.getInstance() != null) {
                if (CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                    switch (CommonMethods.getInstance().getSelectedCatNameForImage()) {
                        case "men":
                            if (CommonMethods.getInstance().getMenFrames() != null) {
                                jsonData = CommonMethods.getInstance().getMenFrames();
                            }
                            break;
                        case "women":
                            if (CommonMethods.getInstance().getWomenFrames() != null) {
                                jsonData = CommonMethods.getInstance().getWomenFrames();
                            }
                            break;
                        case "girl":
                            if (CommonMethods.getInstance().getGirlsFrames() != null) {
                                jsonData = CommonMethods.getInstance().getGirlsFrames();
                            }
                            break;

                        case "boy":
                            if (CommonMethods.getInstance().getBoyFrames() != null) {
                                jsonData = CommonMethods.getInstance().getBoyFrames();
                            }
                            break;

                        case "couple":
                            if (CommonMethods.getInstance().getCoupleJson() != null) {
                                jsonData = CommonMethods.getInstance().getCoupleJson();
                            }
                            break;

                        case "all":
                        default:
                            if (CommonMethods.getInstance().getAllFrames() != null) {
                                jsonData = CommonMethods.getInstance().getAllFrames();
                            }
                            break;
                    }

                }
            }
            if (jsonData != null && !jsonData.isEmpty() && categoryName != null) {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getFrameUrlPaths(jsonData, categoryName) != null) {
                    if (CommonMethods.getInstance().getFrameDataModelsForNativeAd(jsonData, categoryName) != null && CommonMethods.getInstance().getFrameUrlPaths(jsonData, categoryName).size() > 0) {
                        imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForNativeAd(jsonData, categoryName));
                    } else {

                    }
                }
            }


            if (imageList != null && !imageList.isEmpty()) {
                GridLayoutManager layoutManager = new GridLayoutManager(requireActivity(), 2);
                recyclerView.setLayoutManager(layoutManager);
                recyclerView.setHasFixedSize(true);
                adapter = new ImageAdapter(getContext(), imageList);
                recyclerView.setAdapter(adapter);
                recyclerView.setItemAnimator(null);
                oldSize = imageList.size();
                boolean[] isLoading = {false};


                recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                    @Override
                    public void onScrolled(@NonNull RecyclerView recView, int dx, int dy) {
                        super.onScrolled(recView, dx, dy);

                        GridLayoutManager layoutManager = (GridLayoutManager) recView.getLayoutManager();
                        int lastVisiblePosition = 0;
                        if (layoutManager != null) {
                            lastVisiblePosition = layoutManager.findLastVisibleItemPosition() + 1;
                        }

                        if (!recView.canScrollVertically(1) && !isLoading[0]) {
                            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                                    if (CommonMethods.getInstance().getSelectedCatNameForImage().equals("all")) {
                                        isLoading[0] = true;
                                        progressBarLoader.setVisibility(View.VISIBLE);
                                        dummyScollView.setVisibility(View.VISIBLE);

                                        CommonMethods.getInstance().setPaginationCount(String.valueOf(lastVisiblePosition));
                                        Log.d("APICHECK :: ", "lastVisiblePosition :::" + lastVisiblePosition);

                                        loadMoreItems(isLoading);
                                        Log.d("CheckAPICallCount :: ", "onScrolled: 1");
                                    }
                                }
                            }
                        }
                    }
                });


            } else {

            }


        });


    }


    private void loadMoreItems(boolean[] isLoading) {
        if (adapter != null) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                TempApiRequestTask tempApiRequestTask = new TempApiRequestTask();

                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTokenGenerated() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                    if (RemoteValues.getRemoteValues().getTempAPIAppId() != null && RemoteValues.getRemoteValues().getUserCountry() != null) {

                        TempApiRequestTask.Callback callback = new TempApiRequestTask.Callback() {
                            @Override
                            public void onAllSuccess(String result) {
                                if (CommonMethods.getInstance() != null && result != null) {
                                    try {
                                        JSONObject newJson = new JSONObject(result);
                                        if (CommonMethods.getInstance().getSelectedFragmentNameAsCategory() != null) {
                                            JSONArray newTemplates = newJson.getJSONObject(CommonMethods.getInstance().getSelectedFragmentNameAsCategory()).getJSONArray("Templates");
                                            if (newTemplates.length() > 0) {
                                                CommonMethods.getInstance().updateCategoryData("", result, CommonMethods.getInstance().getSelectedFragmentNameAsCategory());
                                                newData("success", isLoading);
                                            } else {
                                                newData("empty", isLoading);
                                            }
                                        }
                                    } catch (JSONException e) {
                                        newData("empty", isLoading);
                                        throw new RuntimeException(e);
                                    }

                                } else {
                                    newData("empty", isLoading);
                                }
                            }

                            @Override
                            public void onMenSuccess(String result) {
                                if (CommonMethods.getInstance() != null && result != null) {
                                    try {
                                        JSONObject newJson = new JSONObject(result);
                                        if (CommonMethods.getInstance().getSelectedFragmentNameAsCategory() != null) {
                                            JSONArray newTemplates = newJson.getJSONObject(CommonMethods.getInstance().getSelectedFragmentNameAsCategory()).getJSONArray("Templates");
                                            if (newTemplates.length() > 0) {
                                                CommonMethods.getInstance().updateCategoryData("", result, CommonMethods.getInstance().getSelectedFragmentNameAsCategory());
                                                newData("success", isLoading);
                                            } else {
                                                newData("empty", isLoading);
                                            }
                                        }
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }

                            @Override
                            public void onmWomenSuccess(String result) {
                                if (CommonMethods.getInstance() != null && result != null) {
                                    try {
                                        JSONObject newJson = new JSONObject(result);
                                        if (CommonMethods.getInstance().getSelectedFragmentNameAsCategory() != null) {
                                            JSONArray newTemplates = newJson.getJSONObject(CommonMethods.getInstance().getSelectedFragmentNameAsCategory()).getJSONArray("Templates");
                                            if (newTemplates.length() > 0) {
                                                CommonMethods.getInstance().updateCategoryData("", result, CommonMethods.getInstance().getSelectedFragmentNameAsCategory());
                                                newData("success", isLoading);
                                            } else {
                                                newData("empty", isLoading);
                                            }
                                        }
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }


                            @Override
                            public void onmBoySuccess(String result) {
                                if (CommonMethods.getInstance() != null && result != null) {
                                    try {
                                        JSONObject newJson = new JSONObject(result);
                                        if (CommonMethods.getInstance().getSelectedFragmentNameAsCategory() != null) {
                                            JSONArray newTemplates = newJson.getJSONObject(CommonMethods.getInstance().getSelectedFragmentNameAsCategory()).getJSONArray("Templates");
                                            if (newTemplates.length() > 0) {
                                                CommonMethods.getInstance().updateCategoryData("", result, CommonMethods.getInstance().getSelectedFragmentNameAsCategory());
                                                newData("success", isLoading);
                                            } else {
                                                newData("empty", isLoading);
                                            }
                                        }
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }

                            @Override
                            public void onmGirlSuccess(String result) {
                                if (CommonMethods.getInstance() != null && result != null) {
                                    try {
                                        JSONObject newJson = new JSONObject(result);
                                        if (CommonMethods.getInstance().getSelectedFragmentNameAsCategory() != null) {
                                            JSONArray newTemplates = newJson.getJSONObject(CommonMethods.getInstance().getSelectedFragmentNameAsCategory()).getJSONArray("Templates");
                                            if (newTemplates.length() > 0) {
                                                CommonMethods.getInstance().updateCategoryData("", result, CommonMethods.getInstance().getSelectedFragmentNameAsCategory());
                                                newData("success", isLoading);
                                            } else {
                                                newData("empty", isLoading);
                                            }
                                        }
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }

                            public void coupleSuccess(String result) {
                                if (CommonMethods.getInstance() != null && result != null) {
                                    try {
                                        JSONObject newJson = new JSONObject(result);
                                        if (CommonMethods.getInstance().getSelectedFragmentNameAsCategory() != null) {
                                            JSONArray newTemplates = newJson.getJSONObject(CommonMethods.getInstance().getSelectedFragmentNameAsCategory()).getJSONArray("Templates");
                                            if (newTemplates.length() > 0) {
                                                CommonMethods.getInstance().updateCategoryData("", result, CommonMethods.getInstance().getSelectedFragmentNameAsCategory());
                                                newData("success", isLoading);
                                            } else {
                                                newData("empty", isLoading);
                                            }
                                        }
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            }

                            @Override
                            public void onCoupleError(String errorMessage) {
                                if (CommonMethods.getInstance() != null && errorMessage != null) {
                                    newData("error", isLoading);
                                }
                            }


                            @Override
                            public void onAllError(String errorMessage) {
                                if (CommonMethods.getInstance() != null && errorMessage != null) {

                                    newData("error", isLoading);
                                } else {
                                }
                            }

                            @Override
                            public void onMenError(String errorMessage) {
                                if (CommonMethods.getInstance() != null && errorMessage != null) {
                                    newData("error", isLoading);
                                }
                            }

                            @Override
                            public void onWomenError(String errorMessage) {
                                if (CommonMethods.getInstance() != null && errorMessage != null) {
                                    newData("error", isLoading);
                                }
                            }

                            @Override
                            public void onBoyError(String errorMessage) {
                                if (CommonMethods.getInstance() != null && errorMessage != null) {
                                    newData("error", isLoading);
                                }
                            }

                            @Override
                            public void onGirlError(String errorMessage) {
                                if (CommonMethods.getInstance() != null && errorMessage != null) {
                                    newData("error", isLoading);
                                }
                            }

                        };

                        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTokenGenerated() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedFragmentNameAsCategory() != null) {
                                if (RemoteValues.getRemoteValues().getTempAPIAppId() != null && RemoteValues.getRemoteValues().getUserCountry() != null) {
                                    if (!imageList.isEmpty() && imageList.size() > 0) {
                                        tempApiRequestTask.startApiRequest(view.getContext(), RemoteValues.getRemoteValues().getTempAPIAppId(), CommonMethods.getInstance().getTokenGenerated(), CommonMethods.getInstance().getSelectedCatNameForImage(), RemoteValues.getRemoteValues().getUserCountry(), callback, CommonMethods.getInstance().getSelectedFragmentNameAsCategory(), imageList.size());
                                    }
                                } else {
                                    Log.d("loadingWithoutAPI", "called api: 3");
                                }
                            } else {
                                Log.d("loadingWithoutAPI", "called api: 2");
                            }
                        }
                    } else {
                        Log.d("loadingWithoutAPI", "called api: 3");
                    }
                } else {
                    Log.d("loadingWithoutAPI", "called api: 2");
                }
            }

        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private void newData(String from, boolean[] isLoading) {
        if (from != null) {
            if (from.equals("success")) {


                isLoading[0] = false;

                if (CommonMethods.getInstance() != null) {
                    if (CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                        switch (CommonMethods.getInstance().getSelectedCatNameForImage()) {
                            case "men":
                                if (CommonMethods.getInstance().getMenFrames() != null) {
                                    jsonData = CommonMethods.getInstance().getMenFrames();
                                }
                                break;
                            case "women":
                                if (CommonMethods.getInstance().getWomenFrames() != null) {
                                    jsonData = CommonMethods.getInstance().getWomenFrames();
                                }
                                break;
                            case "girl":
                                if (CommonMethods.getInstance().getGirlsFrames() != null) {
                                    jsonData = CommonMethods.getInstance().getGirlsFrames();
                                }
                                break;

                            case "boy":
                                if (CommonMethods.getInstance().getBoyFrames() != null) {
                                    jsonData = CommonMethods.getInstance().getBoyFrames();
                                }
                                break;

                            case "couple":
                                if (CommonMethods.getInstance().getCoupleJson() != null) {
                                    jsonData = CommonMethods.getInstance().getCoupleJson();
                                }
                                break;

                            case "all":
                            default:
                                if (CommonMethods.getInstance().getAllFrames() != null) {
                                    jsonData = CommonMethods.getInstance().getAllFrames();
                                }
                                break;

                        }

                    }
                }

                imageList.clear();
                requireActivity().runOnUiThread(() -> {

                    if (!isAdded() || getActivity() == null || isDetached()) {
                        return;
                    }

                    if (jsonData != null && !jsonData.isEmpty() && categoryName != null) {
                        if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getFrameUrlPaths(jsonData, categoryName) != null) {
                            if (CommonMethods.getInstance().getFrameDataModelsForNativeAd(jsonData, categoryName) != null && CommonMethods.getInstance().getFrameUrlPaths(jsonData, categoryName).size() > 0) {
                                imageList.addAll(CommonMethods.getInstance().getFrameDataModelsForNativeAd(jsonData, categoryName));
                            } else {

                            }
                        }

                    }


                    if (!isAdded() || adapter == null || CommonMethods.getInstance() == null)
                        return;


                    int oldSize = imageList.size();
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setPaginationCount(String.valueOf(oldSize));
                        Log.d("APICHECK", "aftercall size set: " + oldSize);
                    }
                    adapter.notifyDataSetChanged();
                    progressBarLoader.setVisibility(View.INVISIBLE);
                    dummyScollView.setVisibility(View.INVISIBLE);

                });


            } else if (from.equals("empty")) {
                isLoading[0] = false;
                progressBarLoader.setVisibility(View.INVISIBLE);
                dummyScollView.setVisibility(View.INVISIBLE);
                Log.d("calledStop", "run: 2");
            } else {
                isLoading[0] = false;
                progressBarLoader.setVisibility(View.INVISIBLE);
                dummyScollView.setVisibility(View.INVISIBLE);
                Log.d("calledStop", "run: 3");
            }
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }


}