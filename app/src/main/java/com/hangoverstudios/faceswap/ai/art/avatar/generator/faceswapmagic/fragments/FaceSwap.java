package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.fragments;

import android.content.res.Configuration;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.ScaleAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.MainActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.fragments.CommonFrag;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FaceSwap extends Fragment {

    private final Bundle faceswapAnlyticsBundle = new Bundle();
    private final ArrayList<String> categoryNamesArrylist = new ArrayList<>();
    private final ArrayList<String> categoryArrylist = new ArrayList<>();
    private FirebaseAnalytics mFirebaseAnaytics;
    private ViewPager viewPager;
    private TabLayout tabLayout;
    private View view;
    private int tabposition;
    private boolean isFirstLoad = true;
    private ScaleAnimation tabPulseAnimation;
    private Handler uiHandler = new Handler(Looper.getMainLooper());
    private boolean isTabAnimating = false;
    private int lastSelectedPosition = 0;


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            if (getActivity() != null) {
                mFirebaseAnaytics = FirebaseAnalytics.getInstance(getActivity());
                faceswapAnlyticsBundle.putString("Fragment", "Faceswap");
            }
            tabposition = requireActivity().getIntent().getIntExtra("tabposition", 0);
            lastSelectedPosition = tabposition;




        } catch (Exception e) {
            Log.e("FaceSwap", "Error in onCreate", e);
        }
    }


    @Override
    public void onResume() {
        super.onResume();

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            view = inflater.inflate(R.layout.fragment_face_swap, container, false);
            initializeViews();
            setupTabPulseAnimation();
            return view;
        } catch (Exception e) {
            Log.e("FaceSwap", "Error in onCreateView", e);
            return null;
        }
    }

    private void initializeViews() {
        if (view == null) return;

        viewPager = view.findViewById(R.id.viewPagerFs);
        tabLayout = view.findViewById(R.id.tabLayoutFs);

        if (viewPager != null) {
            viewPager.setPageTransformer(true, new ZoomOutPageTransformer());
            viewPager.setOffscreenPageLimit(2); // Reduced from 3 to 2 for better performance
        }
    }

    private void setupTabPulseAnimation() {
        tabPulseAnimation = new ScaleAnimation(
                0.95f, 1.05f,
                0.95f, 1.05f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.5f);
        tabPulseAnimation.setDuration(800);
        tabPulseAnimation.setRepeatMode(Animation.REVERSE);
        tabPulseAnimation.setRepeatCount(Animation.INFINITE);
        tabPulseAnimation.setInterpolator(new AccelerateDecelerateInterpolator());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            showLoadingState();
            uiHandler.postDelayed(() -> {
                if (isAdded() && getActivity() != null) {
                    hideLoadingState();
                }
            }, 100);

            uiHandler.postDelayed(() -> {
                if (isAdded() && getActivity() != null) {
                    loadCategories();
                }
            }, 100);

            uiHandler.postDelayed(() -> {
                if (isAdded() && getActivity() != null) {
                    setupTabLayout();
                }
            }, 100);
        } catch (Exception e) {
            Log.e("FaceSwap", "Error in onViewCreated", e);
        }
    }

    private void showLoadingState() {
        if (MainActivity.loadingLayout != null) {
            MainActivity.loadingLayout.setVisibility(View.VISIBLE);
        }
        if (MainActivity.frameLayout != null) {
            MainActivity.frameLayout.setVisibility(View.INVISIBLE);
        }
    }

    private void hideLoadingState() {
        if (!isAdded() || getActivity() == null || isDetached()) return;

        if (MainActivity.loadingLayout != null) {
            MainActivity.loadingLayout.setVisibility(View.GONE);
        }
        if (MainActivity.frameLayout != null) {
            MainActivity.frameLayout.setVisibility(View.VISIBLE);
        }

        if (viewPager != null) {
            viewPager.setAlpha(0f);
            viewPager.setScaleX(0.9f);
            viewPager.setScaleY(0.9f);
            viewPager.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(300)
                    .start();
        }
    }

    private void loadCategories() {
        if (!isAdded() || getActivity() == null || isDetached()) return;

        try {
            categoryArrylist.clear();
            categoryNamesArrylist.clear();

            CommonMethods commonMethods = CommonMethods.getInstance();
            if (commonMethods != null) {
                List<String> catListToFragment = commonMethods.getCatListToFragment(requireActivity());
                if (catListToFragment != null) {
                    categoryArrylist.addAll(catListToFragment);
                }

                List<String> localisedCatNames = commonMethods.loadLocalisedCatNameStringToloadInFarg(requireActivity());
                if (localisedCatNames != null) {
                    categoryNamesArrylist.addAll(localisedCatNames);
                }
            }

            if (viewPager != null) {
                setupViewPager(viewPager, categoryArrylist);
            }

            if (isFirstLoad && tabLayout != null && tabLayout.getTabCount() > 0) {
                TabLayout.Tab firstTab = tabLayout.getTabAt(0);
                if (firstTab != null && firstTab.getCustomView() != null) {
                    firstTab.getCustomView().startAnimation(tabPulseAnimation);
                }
                isFirstLoad = false;
            }
        } catch (Exception e) {
            Log.e("FaceSwap", "Error loading categories", e);
        }
    }

    private void setupTabLayout() {
        if (!isAdded() || getActivity() == null || isDetached() || tabLayout == null || viewPager == null)
            return;

        try {
            tabLayout.setupWithViewPager(viewPager);
            setupCustomTabs();
            selectInitialTab();
            setupViewPagerListeners();
            setupTabSelectionAnalytics();
        } catch (Exception e) {
            Log.e("FaceSwap", "Error setting up tab layout", e);
        }
    }

    private void setupCustomTabs() {
        if (tabLayout == null) return;

        for (int i = 0; i < tabLayout.getTabCount(); i++) {
            TabLayout.Tab tab = tabLayout.getTabAt(i);
            if (tab != null) {
                try {
                    View tabView = LayoutInflater.from(requireActivity()).inflate(R.layout.custom_tab_layout_tabs, null);
                    ImageView tabIcon = tabView.findViewById(R.id.tabIcon);
                    TextView tabText = tabView.findViewById(R.id.tabText);

                    if (i < categoryNamesArrylist.size()) {
                        tabText.setText(categoryNamesArrylist.get(i));
                    }

                    tab.setCustomView(tabView);

                    // Initial state for all tabs
                    if (i != tabposition) {
                        tabView.setScaleX(0.9f);
                        tabView.setScaleY(0.9f);
                        tabView.setAlpha(0.8f);
                    } else {
                        // Active tab state
                        tabView.setScaleX(1f);
                        tabView.setScaleY(1f);
                        tabView.setAlpha(1f);
                    }
                } catch (Exception e) {
                    Log.e("FaceSwap", "Error setting up custom tab", e);
                }
            }
        }

        animateTabsSequentially();
    }

    private void animateTabsSequentially() {
        if (tabLayout == null || isTabAnimating) return;

        isTabAnimating = true;
        final int totalTabs = tabLayout.getTabCount();

        for (int i = 0; i < totalTabs; i++) {
            final int index = i;
            uiHandler.postDelayed(() -> {
                if (tabLayout == null || !isAdded()) return;

                TabLayout.Tab tab = tabLayout.getTabAt(index);
                if (tab != null && tab.getCustomView() != null) {
                    tab.getCustomView().animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .alpha(1f)
                            .setDuration(300)
                            .withEndAction(() -> {
                                if (index == totalTabs - 1) {
                                    isTabAnimating = false;
                                }
                            })
                            .start();
                }
            }, i * 50); // Reduced delay for faster loading
        }
    }

    private void selectInitialTab() {
        if (tabLayout == null) return;

        if (tabposition >= 0 && tabposition < tabLayout.getTabCount()) {
            TabLayout.Tab selectedTab = tabLayout.getTabAt(tabposition);
            if (selectedTab != null) {
                selectedTab.select();
                if (viewPager != null) {
                    viewPager.setCurrentItem(tabposition, false);

                }
            }
        }
    }

    private void setupViewPagerListeners() {
        if (viewPager == null || tabLayout == null) return;



        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                if (positionOffset > 0 && tabLayout != null) {
                    TabLayout.Tab currentTab = tabLayout.getTabAt(position);
                    TabLayout.Tab nextTab = tabLayout.getTabAt(position + 1);

                    if (currentTab != null && currentTab.getCustomView() != null) {
                        currentTab.getCustomView().setScaleX(1 - positionOffset * 0.1f);
                        currentTab.getCustomView().setScaleY(1 - positionOffset * 0.1f);
                    }

                    if (nextTab != null && nextTab.getCustomView() != null) {
                        nextTab.getCustomView().setScaleX(0.9f + positionOffset * 0.1f);
                        nextTab.getCustomView().setScaleY(0.9f + positionOffset * 0.1f);
                    }
                }
            }

            @Override
            public void onPageSelected(int position) {
                if (tabLayout == null) return;

                // Store the last selected position
                lastSelectedPosition = position;

                // Clear previous animations
                for (int i = 0; i < tabLayout.getTabCount(); i++) {
                    TabLayout.Tab tab = tabLayout.getTabAt(i);
                    if (tab != null && tab.getCustomView() != null) {
                        tab.getCustomView().clearAnimation();
                    }
                }

                // Apply pulse animation to selected tab
                TabLayout.Tab selectedTab = tabLayout.getTabAt(position);
                if (selectedTab != null && selectedTab.getCustomView() != null) {
                    selectedTab.getCustomView().startAnimation(tabPulseAnimation);
                }

                // Handle fragment content
                if (viewPager != null && viewPager.getAdapter() != null) {
                    Fragment currentFragment = ((ViewPagerAdapter) viewPager.getAdapter()).getItem(position);
                    if (currentFragment instanceof CommonFrag) {
                        CommonFrag commonFrag = (CommonFrag) currentFragment;
                        if (commonFrag.imageList != null) {
                            int itemCount = commonFrag.imageList.size();
                            CommonMethods commonMethods = CommonMethods.getInstance();
                            if (commonMethods != null) {
                                commonMethods.setPaginationCount(String.valueOf(itemCount));
                                Log.d("APICHECK", "Current tab item count: " + itemCount);
                            }
                        }
                    }
                }

                if (categoryArrylist != null && categoryArrylist.size() > position) {
                    CommonMethods commonMethods = CommonMethods.getInstance();
                    if (commonMethods != null) {
                        commonMethods.setNewTabSel(categoryArrylist.get(position));
                        Log.d("FaceSwapDebug", "onPageSelected: " + categoryArrylist.get(position));
                    }
                }

                // Handle HomeActivity category selection
                if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.getCatList() != null
                        && !HomeActivity.homeActivity.getCatList().isEmpty()) {
                    List<String> catList = HomeActivity.homeActivity.getCatList();
                    if (catList != null && position >= 0 && position < catList.size()) {
                        int adjustedPosition = position;
                        RemoteValues remoteValues = RemoteValues.getRemoteValues();
                        CommonMethods commonMethods = CommonMethods.getInstance();

                        if (remoteValues != null && commonMethods != null && !commonMethods.isPremiumUser()) {
                            boolean isSaveClicked = commonMethods.isUserClickedSaveSeeAllCategory();
                            if (remoteValues.enableNativeHomeAdapter() || remoteValues.enableAppPromotionalBannerInHome()) {
                                adjustedPosition = isSaveClicked ? position : position + 2;
                            }
                        }

                        if (adjustedPosition >= 0 && adjustedPosition < catList.size()) {
                            String selectedTabName = "";
                            if (commonMethods != null && commonMethods.isPremiumUser()) {
                                selectedTabName = catList.get(adjustedPosition + 1);
                            } else {
                                if (remoteValues != null && remoteValues.enableNativeHomeAdapter()) {
                                    selectedTabName = catList.get(adjustedPosition);
                                } else {
                                    selectedTabName = catList.get(adjustedPosition + 1);
                                }
                            }

                            Log.e("newISSUEVIAJAY", "Selected Tab: " + selectedTabName);

                            if (commonMethods != null) {
                                commonMethods.setSelectedFragmentNameAsCategory(selectedTabName);
                                commonMethods.setCategoryNameInInnerAdapter(selectedTabName);
                            }
                        }
                    }
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {
                // Handle fast scrolling cases
                if (state == ViewPager.SCROLL_STATE_IDLE) {
                    if (tabLayout != null && viewPager != null) {
                        int currentItem = viewPager.getCurrentItem();
                        if (currentItem != lastSelectedPosition) {
                            viewPager.setCurrentItem(currentItem, false);
                        }
                    }
                }
            }
        });
    }

    private void setupTabSelectionAnalytics() {
        if (tabLayout == null) return;

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                View tabView = tab.getCustomView();
                if (tabView != null) {
                    tabView.animate()
                            .scaleX(1.1f)
                            .scaleY(1.1f)
                            .setDuration(100)
                            .withEndAction(() -> tabView.animate()
                                    .scaleX(1f)
                                    .scaleY(1f)
                                    .setDuration(100)
                                    .start())
                            .start();
                }

                int tabPosition = tab.getPosition();
                lastSelectedPosition = tabPosition;

                if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.getCatList() != null
                        && !HomeActivity.homeActivity.getCatList().isEmpty()) {
                    List<String> catList = HomeActivity.homeActivity.getCatList();
                    if (catList != null && tabPosition >= 0 && tabPosition < catList.size()
                            && categoryArrylist != null && categoryArrylist.size() > tabPosition) {
                        CommonMethods commonMethods = CommonMethods.getInstance();
                        if (commonMethods != null) {
                            commonMethods.setNewTabSel(categoryArrylist.get(tabPosition));
                            Log.d("FaceSwapDebug", "onTabSelected: " + categoryArrylist.get(tabPosition));
                        }
                    }
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                View tabView = tab.getCustomView();
                if (tabView != null) {
                    tabView.clearAnimation();
                    tabView.setScaleX(0.95f);
                    tabView.setScaleY(0.95f);
                }
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                View tabView = tab.getCustomView();
                if (tabView != null) {
                    tabView.animate()
                            .scaleX(1.2f)
                            .scaleY(1.2f)
                            .setDuration(100)
                            .withEndAction(() -> tabView.animate()
                                    .scaleX(1f)
                                    .scaleY(1f)
                                    .setDuration(100)
                                    .start())
                            .start();
                }
            }
        });
    }

    private void setupViewPager(ViewPager viewPager, ArrayList<String> categoriesList) {
        if (viewPager == null || categoriesList == null || categoriesList.isEmpty()) return;

        try {
            ViewPagerAdapter adapter = new ViewPagerAdapter(getChildFragmentManager());
            for (int i = 0; i < categoriesList.size(); i++) {
                if (i < categoryNamesArrylist.size()) {
                    adapter.addFragment(new CommonFrag(categoriesList.get(i)), categoryNamesArrylist.get(i));
                }
            }
            viewPager.setAdapter(adapter);

            // Set initial position after adapter is set
            if (tabposition >= 0 && tabposition < categoriesList.size()) {
                viewPager.setCurrentItem(tabposition, false);
            }
        } catch (Exception e) {
            Log.e("FaceSwap", "Error setting up view pager", e);
        }
    }

   /* private ArrayList<String> loadTabIconUrls() {
        ArrayList<String> tabIconUrls = new ArrayList<>();
        String jsonData = null;

        try {
            CommonMethods commonMethods = CommonMethods.getInstance();
            if (commonMethods != null && commonMethods.getSelectedCatNameForImage() != null) {
                switch (commonMethods.getSelectedCatNameForImage()) {
                    case "men":
                        jsonData = commonMethods.getMenFrames();
                        break;
                    case "women":
                        jsonData = commonMethods.getWomenFrames();
                        break;
                    case "girl":
                        jsonData = commonMethods.getGirlsFrames();
                        break;
                    case "boy":
                        jsonData = commonMethods.getBoyFrames();
                        break;
                    case "couple":
                        jsonData = commonMethods.getCoupleJson();
                        break;
                    case "all":
                    default:
                        jsonData = commonMethods.getAllFrames();
                        break;
                }
            }

            if (jsonData != null && !jsonData.isEmpty()) {
                JSONObject jsonDataObject = new JSONObject(jsonData);
                Iterator<String> keys = jsonDataObject.keys();
                while (keys.hasNext()) {
                    String category = keys.next();
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    Iterator<String> categoryDataKeys = categoryData.keys();
                    while (categoryDataKeys.hasNext()) {
                        String key = categoryDataKeys.next();
                        if (!(categoryData.get(key) instanceof JSONObject)) {
                            tabIconUrls.add(categoryData.getString(key));
                        }
                    }
                }
            }
        } catch (JSONException e) {
            Log.e("FaceSwap", "Error parsing JSON", e);
        } catch (Exception e) {
            Log.e("FaceSwap", "Error loading tab icons", e);
        }

        return tabIconUrls;
    }*/

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Handle configuration changes if needed
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (uiHandler != null) {
            uiHandler.removeCallbacksAndMessages(null);
        }

        // Clear animations to prevent memory leaks
        if (tabLayout != null) {
            for (int i = 0; i < tabLayout.getTabCount(); i++) {
                TabLayout.Tab tab = tabLayout.getTabAt(i);
                if (tab != null && tab.getCustomView() != null) {
                    tab.getCustomView().clearAnimation();
                }
            }
        }
    }

    public static class ViewPagerAdapter extends FragmentPagerAdapter {
        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();

        public ViewPagerAdapter(FragmentManager fragment) {
            super(fragment, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        }

        @NonNull
        @Override
        public Fragment getItem(int position) {
            return mFragmentList.get(position);
        }

        @Override
        public int getCount() {
            return mFragmentList.size();
        }

        public void addFragment(Fragment fragment, String title) {
            mFragmentList.add(fragment);
            mFragmentTitleList.add(title);
        }

        @Nullable
        @Override
        public CharSequence getPageTitle(int position) {
            return mFragmentTitleList.get(position);
        }
    }

    private static class ZoomOutPageTransformer implements ViewPager.PageTransformer {
        private static final float MIN_SCALE = 0.85f;
        private static final float MIN_ALPHA = 0.5f;
        private static final float SCALE_FACTOR = 0.14f;
        private static final float ALPHA_FACTOR = 0.5f;

        private final Interpolator interpolator = new DecelerateInterpolator(1.5f);

        public void transformPage(View view, float position) {
            if (view == null) return;

            int pageWidth = view.getWidth();
            int pageHeight = view.getHeight();

            if (position < -1) {
                view.setAlpha(0f);
            } else if (position <= 1) {
                float interpolatedPos = interpolator.getInterpolation(Math.abs(position));

                float scaleFactor = Math.max(MIN_SCALE, 1 - interpolatedPos * SCALE_FACTOR);

                float vertMargin = pageHeight * (1 - scaleFactor) / 2;
                float horzMargin = pageWidth * (1 - scaleFactor) / 2;

                view.setPivotY(pageHeight / 2f);
                view.setPivotX(pageWidth / 2f);

                if (position < 0) {
                    view.setTranslationX(horzMargin - vertMargin / 2);
                } else {
                    view.setTranslationX(-horzMargin + vertMargin / 2);
                }

                view.setScaleX(scaleFactor);
                view.setScaleY(scaleFactor);

                float alphaFactor = Math.max(MIN_ALPHA, 1 - interpolatedPos * ALPHA_FACTOR);
                view.setAlpha(alphaFactor);

                view.setRotationY(position * -8f);

            } else {
                view.setAlpha(0f);
            }
        }
    }
}


