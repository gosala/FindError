package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.fragments;

import android.annotation.SuppressLint;
import android.app.ActivityOptions;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.view.animation.RotateAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Save;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.SelectedUserLastFilter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.TempApiRequestTask;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.MainActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters.HomeAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePacksHomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.ApplyingStyle;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.FreeVideoTrialBooleanManager;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.UserSelectedStyle;

import java.util.ArrayList;
import java.util.Objects;

public class FaceMagicFragment extends Fragment implements TempApiRequestTask.Callback {

    private final Handler handler = new Handler(Looper.getMainLooper());
    public HomeAdapter adapter;
    public ArrayList<String> categoryList = new ArrayList<>();
    public ArrayList<String> locanameTabsList = new ArrayList<>();
    public FirebaseAnalytics mFirebaseAnaytics;
    public RecyclerView images_home_fr;
    private RelativeLayout sorting_rel_layout;
    private View view;
    private ImageView girlIcon, closeFilterDialog, filterSelectionGif, allIcon, menIcon, womenIcon, boyIcon, sorting_clicked, coupleIcon;
    private Dialog changeImageStyle;
    private TextView alltxt, mentxt, womentxt, boytxt, girltxt, changeStyle, coupleTxt;
    private LinearLayout girlSelection, allSelection, menSelection, womenSelection, boySelection, coupleLayaout;
    private CardView coupleCardLayaout;

    public FaceMagicFragment() {

    }

    private void startWobble() {
        RotateAnimation rotate = new RotateAnimation(-5, 5, Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);

        rotate.setDuration(100);
        rotate.setRepeatCount(5);
        rotate.setRepeatMode(Animation.REVERSE);
        sorting_clicked.startAnimation(rotate);

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                startWobble();
            }
        }, rotate.getDuration() * rotate.getRepeatCount() + 1000);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_face_magic, container, false);
        return view;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setBottomSelectedMenu("FaceMagicFragment");
        }


        sorting_rel_layout = view.findViewById(R.id.sorting_rel_layoutfr);

        images_home_fr = view.findViewById(R.id.images_home_fr);


        ShimmerFrameLayout shimmerContainer = view.findViewById(R.id.shimmerLay);
        ShimmerFrameLayout shimmerContainerPacks = view.findViewById(R.id.shimmerLayPacks);

        shimmerContainer.startShimmer();
        shimmerContainerPacks.startShimmer();


        enableDisableFiilterIcon();
        categoryList.clear();
        locanameTabsList.clear();


        if (HomeActivity.homeActivity != null) {
            if (HomeActivity.homeActivity.getCatList() != null && !HomeActivity.homeActivity.getCatList().isEmpty()) {
                locanameTabsList.addAll(HomeActivity.homeActivity.loadLocalisedCatNameString(requireActivity()));
                categoryList.addAll(HomeActivity.homeActivity.getCatList());

                Log.d("xyzROhith", "onCreateView: 111111111111");

                Log.d("checkdata", "categoryList size: 1" + categoryList.size());
                Log.d("checkdata", "locanameTabsList size: 1" + locanameTabsList.size());
                Log.d("checkdata", "categoryList contents:1 " + categoryList.toString());
                Log.d("checkdata", "locanameTabsList contents: 1" + locanameTabsList.toString());

                for(int i=0; i<locanameTabsList.size();i++){
                    if(Objects.equals(locanameTabsList.get(i), "Videos")){
                        CommonMethods.getInstance().setVideoTabPosition(i);
                    }
                }

                if (locanameTabsList != null && !locanameTabsList.isEmpty() && categoryList != null && !categoryList.isEmpty()) {
                    setNewViewOfHomeScreen();
                    images_home_fr.setNestedScrollingEnabled(false);


                    adapter = new HomeAdapter(requireActivity(), categoryList, locanameTabsList);
                    images_home_fr.setAdapter(adapter);


                }

            } else {
                Log.d("checkdata", "onCreateView: null1111111");
            }
        }


        setOnClicks(view);

    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);


        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getTimeToWaitForAIFaceSwap() != -1) {
            RemoteValues.getRemoteValues().setTimeToWait(RemoteValues.getRemoteValues().getTimeToWaitForAIFaceSwap());
        }

        mFirebaseAnaytics = FirebaseAnalytics.getInstance(requireActivity());

        intChangeImageStyle();
        showFilterDialogToChangeCat();
        setHilightBottomFilterDefaultSelectedCat();
        startWobble();

    }

    private void setOnClicks(View view) {

        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().isEnableHomeScreenTopCards()) {
//                view.findViewById(R.id.homeScreenParentCardLay).setVisibility(View.VISIBLE);
            } else {
                view.findViewById(R.id.homeScreenParentCardLay).setVisibility(View.GONE);
            }
        }

        view.findViewById(R.id.babyGenCard).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*if (getActivity() != null) {
                    FirebaseAnalytics mFirebaseAnaytics = FirebaseAnalytics.getInstance(getActivity());
                    mFirebaseAnaytics.logEvent(AnalyticsConstants.home_baby_click, null);
                }
                Intent intent = new Intent(requireActivity(), AiBabyInput.class);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(requireActivity(), R.anim.slide_in_right, R.anim.slide_out_left);
                startActivity(intent, options.toBundle());
                if (CommonMethods.getInstance() != null) {

                    CommonMethods.getInstance().setVideoSwap(false);
                }
               */

                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setCategoryNameInInnerAdapter("Videos");
                }
                if(CommonMethods.getInstance()!=null){
                    if(CommonMethods.getInstance().getVideoTabPosition()>0){
                        int finalPositionV = CommonMethods.getInstance().getVideoTabPosition();
                        int passingPostionForCategoryV =0;
                        if (finalPositionV > 0) {
                            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableNativeHomeAdapter() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                passingPostionForCategoryV = finalPositionV - 2;
                                Log.e("newISSUEVIAJAY", "A  : ");
                            } else if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enableAppPromotionalBannerInHome() && CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                                passingPostionForCategoryV = finalPositionV - 2;
                                Log.e("newISSUEVIAJAY", "B  : ");
                            } else {
                                passingPostionForCategoryV = finalPositionV;
                                Log.e("newISSUEVIAJAY", "C  : ");
                            }
                        }
                        startActivity(new Intent(requireActivity(), MainActivity.class).putExtra("tabposition", passingPostionForCategoryV));
                    }else{
                        startActivity(new Intent(requireActivity(), MainActivity.class).putExtra("tabposition", 1));
                    }
                }else{
                    startActivity(new Intent(requireActivity(), MainActivity.class).putExtra("tabposition", 1));
                }
                if (CommonMethods.getInstance() != null) {

                    CommonMethods.getInstance().setVideoSwap(false);
                }
            }
        });

        view.findViewById(R.id.facePacksCard).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getActivity() != null) {
                    FirebaseAnalytics mFirebaseAnaytics = FirebaseAnalytics.getInstance(getActivity());
                    mFirebaseAnaytics.logEvent(AnalyticsConstants.home_pack_click, null);
                }
                Intent intent = new Intent(requireActivity(), FacePacksHomeActivity.class);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(requireActivity(), R.anim.slide_in_right, R.anim.slide_out_left);
                startActivity(intent, options.toBundle());
                if (CommonMethods.getInstance() != null) {

                    CommonMethods.getInstance().setVideoSwap(false);
                }
            }
        });


    }

    private void setNewViewOfHomeScreen() {
        GridLayoutManager gridLayoutManager = new GridLayoutManager(requireContext(), 2);

            gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                // First two items take full width (2 columns), others take half width (1 column)
                if (CommonMethods.getInstance()!=null && CommonMethods.getInstance().isPremiumUser()) {
                    return position < 1 ? 2 : 1;
                }else if (CommonMethods.getInstance()!=null && RemoteValues.getRemoteValues() !=null && !RemoteValues.getRemoteValues().enableNativeHomeAdapter() && !CommonMethods.getInstance().isPremiumUser()) {
                    return position < 1 ? 2 : 1;
                }else{
                    return position < 2 ? 2 : 1;

                }
            }
        });
        if (!(images_home_fr.getLayoutManager() instanceof GridLayoutManager)) {
            images_home_fr.setLayoutManager(gridLayoutManager);
        }

    }

  /*  private void setNewViewOfHomeScreen() {
        GridLayoutManager gridLayoutManager = new GridLayoutManager(requireContext(), 2);

        // Evaluate once – avoids calling the same methods for every item.

        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                // If premium ⇒ every item spans both columns; otherwise keep the old rule.
                boolean isPremium = RemoteValues.getRemoteValues() != null && CommonMethods.getInstance() != null && CommonMethods.getInstance().isPremiumUser();
                if (isPremium) {
                    return 2;
                } else {
                    return position < 2 ? 2 : 1;
                }
            }
        });

        if (!(images_home_fr.getLayoutManager() instanceof GridLayoutManager)) {
            images_home_fr.setLayoutManager(gridLayoutManager);
        }
    }*/


    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void onResume() {
        super.onResume();
        setHilightBottomFilterDefaultSelectedCat();

        if (requireActivity() instanceof HomeActivity) {

            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().isIapPuchasedFromBillingClassLocal()) {
                if (adapter != null && adapter.getItemCount() > 0) {
                    adapter.notifyDataSetChanged();
                    Log.d("FaceSwapFragment", "onResume: bbbbb");
                    CommonMethods.getInstance().setIapPuchasedFromBillingClassLocal(false);
                } else {
                    Log.d("FaceSwapFragment", "onResume: 2");
                }
            }
        }

        if (requireActivity() instanceof HomeActivity) {
            if (adapter != null) {
                if (RemoteValues.getRemoteValues() != null) {
                    if (RemoteValues.getRemoteValues().isSortingChanged()) {
                        if (adapter != null && adapter.getItemCount() > 0) {
                            adapter.notifyDataSetChanged();
                            Log.d("FaceSwapFragment", "onResume: xxxx");
                            updateDataWithFilter();
                        }
                        Log.d("FaceSwapFragment", "sorting changed data not changes");
                    } else {
                        Log.d("FaceSwapFragment", "onResume: 5");
                    }
                }
            }
        }
        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            if (FreeVideoTrialBooleanManager.isTrialUsed(getActivity())) {
                if (checkUserVideoTrailAndRefreshTheData(this)) {
                    if (adapter != null && adapter.getItemCount() > 0) {
                        adapter.notifyDataSetChanged();
                        Log.d("FaceSwapFragment", "after trial completed refreshed ");
                    }
                }
            }
        }

    }


    public boolean checkUserVideoTrailAndRefreshTheData(Fragment fragment) {
        // Ensure fragment and its activity are not null
        if (fragment == null || fragment.getActivity() == null) {
            return false;
        }

        // Access SharedPreferences safely with a null check
        SharedPreferences preferences = fragment.getActivity().getPreferences(Context.MODE_PRIVATE);
        if (preferences == null) {
            return false;
        }

        boolean ranBefore = preferences.getBoolean("checkUserTrialIsCompletedOrNot", false);

        if (!ranBefore) {
            SharedPreferences.Editor editor = preferences.edit();
            if (editor != null) {
                editor.putBoolean("checkUserTrialIsCompletedOrNot", true);
                editor.apply();
                return true;
            }
        }

        return false;
    }


    private void enableDisableFiilterIcon() {
        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().enableSortinglayoutInHome()) {
                sorting_rel_layout.setVisibility(View.VISIBLE);
            } else {
                sorting_rel_layout.setVisibility(View.GONE);
            }
        }
    }

    private void showFilterDialogToChangeCat() {
        sorting_clicked = view.findViewById(R.id.sorting_clicked);
        sorting_clicked.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                changeImageStyle();
            }
        });
    }

    private void changeImageStyle() {
        setHilightBottomFilterDefaultSelectedCat();
        String tempSelectedStyle = UserSelectedStyle.getSharePreference(requireActivity());
        if (requireActivity().isFinishing()) {
            return;
        }

        final FrameLayout nativeExit = changeImageStyle.findViewById(R.id.native_ad_filter_sheet);

        if (CommonMethods.getInstance() != null) {
            if (!CommonMethods.getInstance().isPremiumUser()) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isNativeAdOnFilterDialog()) {


                    CommonMethods.getInstance().loadNativeAd(requireActivity(), nativeExit);


                } else {
                    if (nativeExit != null) {
                        nativeExit.setVisibility(View.GONE);
                    }
                }
            } else {
                if (nativeExit != null) {
                    nativeExit.setVisibility(View.GONE);
                }
            }
        }
        closeFilterDialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                UserSelectedStyle.saveSharePreference(requireActivity(), tempSelectedStyle);
                if (changeImageStyle != null && changeImageStyle.isShowing()) {
                    changeImageStyle.dismiss();
                }

            }
        });
        changeStyle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    String currentCategory = UserSelectedStyle.getSharePreference(requireActivity());
                    if (CommonMethods.getInstance().getSelectedCatNameForImage() != null && CommonMethods.getInstance().getSelectedCatNameForImage().equals(currentCategory)) {
                        Snackbar snackbar = Snackbar.make(view, CommonMethods.getInstance().getSelectedCatNameForImage() + " is already selected. Select another category", Snackbar.LENGTH_SHORT);
                        View snackbarView = snackbar.getView();
                        snackbarView.setBackgroundColor(Color.RED);
                        TextView textView = snackbarView.findViewById(com.google.android.material.R.id.snackbar_text);
                        textView.setTextColor(Color.WHITE);
                        snackbar.show();
                        return;
                    }
                    if (CommonMethods.getInstance().getDummyCatFilterName() != null) {
                        switch (CommonMethods.getInstance().getDummyCatFilterName()) {
                            case "men":
                                CommonMethods.getInstance().setSelectedCatNameForImage("men");
                                break;
                            case "women":
                                CommonMethods.getInstance().setSelectedCatNameForImage("women");
                                break;
                            case "girl":
                                CommonMethods.getInstance().setSelectedCatNameForImage("girl");
                                break;
                            case "boy":
                                CommonMethods.getInstance().setSelectedCatNameForImage("boy");

                                break;

                            case "couple":
                                CommonMethods.getInstance().setSelectedCatNameForImage("couple");
                                break;

                            case "all":
                                CommonMethods.getInstance().setSelectedCatNameForImage("all");
                            default:
                                break;
                        }
                    }
                    if (CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                        SelectedUserLastFilter.saveSharePreferenceFilter(requireActivity(),CommonMethods.getInstance().getSelectedCatNameForImage());

                        switch (CommonMethods.getInstance().getSelectedCatNameForImage()) {
                            case "men":
                            case "women":
                            case "girl":
                            case "boy":
                            case "couple":
                            case "all":
                            default:
                                if (requireActivity() instanceof Save) {
                                    if (RemoteValues.getRemoteValues() != null) {
                                        Log.d("setSortingChanged", "onClick: ");
                                        RemoteValues.getRemoteValues().setSortingChanged(true);
                                    }
                                }
                                categoryList.clear();
                                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                                    TempApiRequestTask task = new TempApiRequestTask();
                                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getTokenGenerated() != null && CommonMethods.getInstance().getSelectedCatNameForImage() != null) {
                                        if (RemoteValues.getRemoteValues().getTempAPIAppId() != null && RemoteValues.getRemoteValues().getUserCountry() != null) {
                                            if (CommonMethods.getInstance().getPaginationCount() != null) {
                                                CommonMethods.getInstance().setPaginationCount(String.valueOf(0));
                                            }
                                            Log.d("loadingWithoutAPI", "called api: 4");
                                            task.startApiRequest(getActivity(), RemoteValues.getRemoteValues().getTempAPIAppId(), CommonMethods.getInstance().getTokenGenerated(), CommonMethods.getInstance().getSelectedCatNameForImage(), RemoteValues.getRemoteValues().getUserCountry(), FaceMagicFragment.this, "",RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount());
                                        } else {
                                            Log.d("loadingWithoutAPI", "called api: 3");
                                        }
                                    }
                                } else {
                                    synchronized (this) {
                                        Log.d("loadingWithoutAPI", "without api:  fragment");
                                        updateDataWithFilter();
                                    }
                                }

                                break;
                        }
                    }
                }

                new ApplyingStyle(requireActivity(), requireActivity()).execute();

                if (CommonMethods.getInstance() != null) {
                    if (CommonMethods.getInstance().isPremiumUser()) {
                        if (changeImageStyle != null && changeImageStyle.isShowing()) {
                            changeImageStyle.dismiss();
                        }
                    } else {
                        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (changeImageStyle != null && changeImageStyle.isShowing()) {
                                    changeImageStyle.dismiss();
                                }

                            }
                        }, 3000);
                    }
                }
            }
        });


        girlSelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(requireActivity(), "girl");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.WHITE);
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.WHITE);
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("girl");
                }
            }
        });

        coupleLayaout.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(requireActivity(), "couple");
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleIcon.setColorFilter(Color.WHITE);
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.WHITE);
                    CommonMethods.getInstance().setDummyCatFilterName("couple");
                }
            }
        });

        allSelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(requireActivity(), "all");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.WHITE);
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    alltxt.setTextColor(Color.WHITE);
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));

                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("all");
                }
            }
        });

        boySelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(requireActivity(), "boy");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.WHITE);
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.WHITE);
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("boy");
                }
            }
        });

        womenSelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(requireActivity(), "women");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    womenIcon.setColorFilter(Color.WHITE);
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    womentxt.setTextColor(Color.WHITE);
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("women");
                }
            }
        });

        menSelection.setOnClickListener(new View.OnClickListener() {
            @SuppressLint("UseCompatLoadingForDrawables")
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    UserSelectedStyle.saveSharePreference(requireActivity(), "men");
                    girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    menSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                    womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    menIcon.setColorFilter(Color.WHITE);
                    womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    mentxt.setTextColor(Color.WHITE);
                    womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
                    coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
                    coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));
                    CommonMethods.getInstance().setDummyCatFilterName("men");
                }
            }
        });

        if (changeImageStyle != null && !changeImageStyle.isShowing()) {
            changeImageStyle.show();


        }

    }

    private void intChangeImageStyle() {
        if (!requireActivity().isFinishing()) {
            changeImageStyle = new Dialog(requireActivity());
            changeImageStyle.requestWindowFeature(Window.FEATURE_NO_TITLE);
            changeImageStyle.setContentView(R.layout.dialog_bottomsheet_filter_selection);
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(changeImageStyle);
            }
            Objects.requireNonNull(changeImageStyle.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            changeImageStyle.getWindow().setGravity(Gravity.BOTTOM);
            changeImageStyle.setCanceledOnTouchOutside(true);
            changeImageStyle.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(changeImageStyle);
            }

            changeImageStyle.getWindow().getAttributes().windowAnimations = R.style.DialogAnimations;

            girlSelection = changeImageStyle.findViewById(R.id.girlFrames);
            closeFilterDialog = changeImageStyle.findViewById(R.id.closeFilterDialog);
            allSelection = changeImageStyle.findViewById(R.id.allFrames);
            menSelection = changeImageStyle.findViewById(R.id.menFrames);
            womenSelection = changeImageStyle.findViewById(R.id.womenFrames);
            boySelection = changeImageStyle.findViewById(R.id.boyFrames);
            coupleLayaout = changeImageStyle.findViewById(R.id.coupleLayaout);

            changeStyle = changeImageStyle.findViewById(R.id.changeStyle);

            allIcon = changeImageStyle.findViewById(R.id.allIcon);
            menIcon = changeImageStyle.findViewById(R.id.menIcon);
            womenIcon = changeImageStyle.findViewById(R.id.womenIcon);
            boyIcon = changeImageStyle.findViewById(R.id.boyIcon);
            girlIcon = changeImageStyle.findViewById(R.id.girlIcon);
            coupleIcon = changeImageStyle.findViewById(R.id.coupleIcon);


            alltxt = changeImageStyle.findViewById(R.id.alltxt);
            mentxt = changeImageStyle.findViewById(R.id.mentxt);
            womentxt = changeImageStyle.findViewById(R.id.womentxt);
            boytxt = changeImageStyle.findViewById(R.id.boytxt);
            girltxt = changeImageStyle.findViewById(R.id.girltxt);
            coupleTxt = changeImageStyle.findViewById(R.id.coupleTxt);

            coupleCardLayaout = changeImageStyle.findViewById(R.id.coupleCardLayaout);

            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableCoupleCategory()) {
                coupleCardLayaout.setVisibility(View.VISIBLE);
            } else {
                coupleCardLayaout.setVisibility(View.GONE);
            }

            alltxt.setSelected(true);
            mentxt.setSelected(true);
            womentxt.setSelected(true);
            boytxt.setSelected(true);
            girltxt.setSelected(true);
            coupleTxt.setSelected(true);

        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void setHilightBottomFilterDefaultSelectedCat() {
        String selectedStyle = UserSelectedStyle.getSharePreference(requireActivity());

        if (selectedStyle == null || selectedStyle.isEmpty()) {
            return;
        }

        girlSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        allSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        menSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        womenSelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        boySelection.setBackground(getResources().getDrawable(R.drawable.filter_unselect));
        coupleLayaout.setBackground(getResources().getDrawable(R.drawable.filter_unselect));

        allIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        menIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        womenIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        boyIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        girlIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));
        coupleIcon.setColorFilter(Color.parseColor("#5ED1D1D1"));

        alltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        mentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        womentxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        boytxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        girltxt.setTextColor(Color.parseColor("#5ED1D1D1"));
        coupleTxt.setTextColor(Color.parseColor("#5ED1D1D1"));

        switch (selectedStyle) {
            case "girl":
                girlSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                girlIcon.setColorFilter(Color.WHITE);
                girltxt.setTextColor(Color.WHITE);
                break;
            case "all":
                allSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                allIcon.setColorFilter(Color.WHITE);
                alltxt.setTextColor(Color.WHITE);
                break;
            case "boy":
                boySelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                boyIcon.setColorFilter(Color.WHITE);
                boytxt.setTextColor(Color.WHITE);
                break;
            case "women":
                womenSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                womenIcon.setColorFilter(Color.WHITE);
                womentxt.setTextColor(Color.WHITE);
                break;
            case "men":
                menSelection.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                menIcon.setColorFilter(Color.WHITE);
                mentxt.setTextColor(Color.WHITE);
                break;
            case "couple":
                coupleLayaout.setBackground(getResources().getDrawable(R.drawable.app_button_gradient_stroke));
                coupleIcon.setColorFilter(Color.WHITE);
                coupleTxt.setTextColor(Color.WHITE);
                break;
            default:
                break;
        }
    }


    private void setRecyclerViewAnimation() {
        Context context = requireActivity();
        LayoutAnimationController animation = AnimationUtils.loadLayoutAnimation(context, R.anim.layout_animation_fall_down);
        images_home_fr.setLayoutAnimation(animation);
        images_home_fr.scheduleLayoutAnimation();  // Trigger animation
    }


    private void updateDataWithFilter() {
        if (!isAdded()) {
            Log.d("TAnotifyDataSetChangedG", "Fragment not attached to an activity");
            return;
        }

        requireActivity().runOnUiThread(new Runnable() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void run() {
                // Clear existing data and fetch new data
                categoryList.clear();
                locanameTabsList.clear();

                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }

                if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.getCatList() != null && !HomeActivity.homeActivity.getCatList().isEmpty()) {
                    categoryList.addAll(HomeActivity.homeActivity.getCatList());
                }
                if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.loadLocalisedCatNameString(requireActivity()) != null && !HomeActivity.homeActivity.loadLocalisedCatNameString(requireActivity()).isEmpty()) {
                    locanameTabsList.addAll(HomeActivity.homeActivity.loadLocalisedCatNameString(requireActivity()));
                }
                for(int i=0; i<locanameTabsList.size();i++){
                    if(Objects.equals(locanameTabsList.get(i), "Videos")){
                        CommonMethods.getInstance().setVideoTabPosition(i);
                    }
                }
                // Ensure adapter is initialized before calling notifyDataSetChanged
                if (adapter != null) {
                    if (locanameTabsList != null && !locanameTabsList.isEmpty() && categoryList != null && !categoryList.isEmpty()) {
                        adapter = new HomeAdapter(requireActivity(), categoryList, locanameTabsList);
                        setNewViewOfHomeScreen();
                        Log.d("SETTINFACESWAPFRAG", "run1 11: ");
                        images_home_fr.setAdapter(adapter);

                        setRecyclerViewAnimation();

                        if (adapter.getItemCount() > 0) {
                            adapter.notifyDataSetChanged();
                        }
                    }
                } else {
                    categoryList.clear();
                    locanameTabsList.clear();
                }

                // Dismiss dialogs if they are showing
                if (changeImageStyle != null && changeImageStyle.isShowing()) {
                    changeImageStyle.dismiss();
                }

               /* new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (ApplyingStyle.getInstance().progressDialog != null && ApplyingStyle.getInstance().progressDialog.isShowing()) {
                            ApplyingStyle.getInstance().progressDialog.dismiss();
                        }
                    }
                }, 1000);*/

            }
        });
    }


    @Override
    public void onAllSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            Log.d("dataLoded", "onAllSuccess: ");



            CommonMethods.getInstance().setAllFrames(result);
            updateDataWithFilter();
        }
    }

    @Override
    public void onMenSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            Log.d("dataLoded", "onMenSuccess: ");
            CommonMethods.getInstance().setMenFrames(result);
            updateDataWithFilter();
        }
    }

    @Override
    public void onmWomenSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            CommonMethods.getInstance().setWomenFrames(result);
            updateDataWithFilter();
        }
    }


    @Override
    public void onmBoySuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            CommonMethods.getInstance().setBoyFrames(result);
            updateDataWithFilter();
        }
    }

    @Override
    public void onmGirlSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            CommonMethods.getInstance().setGirlsFrames(result);
            updateDataWithFilter();
        }

    }

    @Override
    public void coupleSuccess(String result) {
        if (CommonMethods.getInstance() != null && result != null) {
            CommonMethods.getInstance().setCoupleJson(result);
            updateDataWithFilter();
        }
    }

    @Override
    public void onCoupleError(String errorMessage) {
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setCoupleJson(errorMessage);
        }
    }

    @Override
    public void onAllError(String errorMessage) {
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            Log.d("dataLoded", "onAllError: ");
            CommonMethods.getInstance().setAllFrames(errorMessage);
            updateDataWithFilter();
        }

    }

    @Override
    public void onMenError(String errorMessage) {
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            Log.d("dataLoded", "onMenError: ");
            CommonMethods.getInstance().setMenFrames(errorMessage);
            updateDataWithFilter();
        }

    }

    @Override
    public void onWomenError(String errorMessage) {
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setWomenFrames(errorMessage);
            updateDataWithFilter();
        }

    }

    @Override
    public void onBoyError(String errorMessage) {
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setBoyFrames(errorMessage);
            updateDataWithFilter();
        }

    }

    @Override
    public void onGirlError(String errorMessage) {
        if (CommonMethods.getInstance() != null && errorMessage != null) {
            CommonMethods.getInstance().setGirlsFrames(errorMessage);
            updateDataWithFilter();
        }
    }


}