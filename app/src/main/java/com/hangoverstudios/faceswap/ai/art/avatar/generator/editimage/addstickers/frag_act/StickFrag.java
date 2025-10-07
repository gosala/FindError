package com.hangoverstudios.faceswap.ai.art.avatar.generator.editimage.addstickers.frag_act;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.tabs.TabLayout;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;


public class StickFrag extends BottomSheetDialogFragment {

    /**
     * written by rohith desai
     * Date:11/11/2025
     **/


    private final ArrayList<String> categoryNamesArrylist = new ArrayList<>();
    private final ArrayList<String> categoryArrylist = new ArrayList<>();
    private final ArrayList<Integer> tabicon = new ArrayList<>();
    private final ArrayList<String> tabiconUrls = new ArrayList<>();
    private ViewPager viewPager;
    private TabLayout tabLayout;
    private String jsonData;

    public StickFrag() {
        // Required empty public constructor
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
            }
        });
        return bottomSheetDialog;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NORMAL, R.style.TransparentBottomSheetDialog);
    }

    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_stick, container, false);


        viewPager = view.findViewById(R.id.viewPager_stickers);
        tabLayout = view.findViewById(R.id.tabLayout_stickers);
        categoryNamesArrylist.clear();
        categoryArrylist.clear();

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getStickerJson() != null) {
            jsonData = RemoteValues.getRemoteValues().getStickerJson();
        }

        view.findViewById(R.id.cancel_dialog).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {

            categoryArrylist.addAll(getCatList(jsonData));
            categoryNamesArrylist.addAll(loadLocalisedCatNameString(requireActivity(), jsonData));
            tabicon.clear();
            tabiconUrls.clear();
            tabiconUrls.addAll(loadTabIconUrls(jsonData));

            setupViewPager(viewPager, categoryArrylist);
            tabLayout.setupWithViewPager(viewPager);
        }


        if (tabiconUrls != null && categoryNamesArrylist != null) {
            for (int i = 0; i < categoryNamesArrylist.size(); i++) {
                RelativeLayout tabView = (RelativeLayout) LayoutInflater.from(getContext()).inflate(R.layout.custom_tab_layout, null);
                ImageView tabIcon = tabView.findViewById(R.id.tabIcon);
                TextView tabText = tabView.findViewById(R.id.tabText);
                tabView.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                int iconSizeInDp = 24;
                float scale = getResources().getDisplayMetrics().density;
                int iconSizeInPixels = (int) (iconSizeInDp * scale + 0.5f);
                tabText.setTextSize(14);
                ViewGroup.LayoutParams layoutParams = tabIcon.getLayoutParams();

                if (layoutParams instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) layoutParams;
                    marginLayoutParams.width = iconSizeInPixels;
                    marginLayoutParams.height = iconSizeInPixels;
                } else {
                    layoutParams = new ViewGroup.LayoutParams(iconSizeInPixels, iconSizeInPixels);


                }
                tabIcon.setLayoutParams(layoutParams);
                Glide.with(requireActivity()).load(tabiconUrls.get(i)).into(tabIcon);
                tabText.setText(categoryNamesArrylist.get(i));
                TabLayout.Tab tab = tabLayout.getTabAt(i);
                if (tab != null) {
                    tab.setCustomView(tabView);
                } else {
                    Log.d("setupTabIcons", "setupTabIcons: null ");
                }
            }

        }
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                highlightTab(tab, true);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                highlightTab(tab, false);
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        TabLayout.Tab firstTab = tabLayout.getTabAt(0);
        if (firstTab != null) {
            highlightTab(firstTab, true);
        }

        return view;
    }

    private void setupViewPager(ViewPager viewPager, ArrayList<String> categoriesList) {


        if (categoriesList != null && categoriesList.size() > 0) {
            ViewPagerAdapterSticker adapter = new ViewPagerAdapterSticker(getChildFragmentManager());
            for (int i = 0; i < categoriesList.size(); i++) {
                adapter.addFragment(new StickerFragment(this, categoriesList.get(i)), categoriesList.get(i));
            }
            viewPager.setAdapter(adapter);
        }


    }

    private void highlightTab(TabLayout.Tab tab, boolean isSelected) {
        View customTabView = tab.getCustomView();
        if (customTabView != null) {
            if (isSelected) {
                customTabView.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.tab_highlight_color));
            } else {
                customTabView.setBackground(null);
            }
        }
    }

    public ArrayList<String> loadTabIconUrls(String jsonData) {
        ArrayList<String> categoriesList = new ArrayList<>();
        ArrayList<String> tabIconUrls = new ArrayList<>();
        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {
            try {
                JSONObject jsonDataObject = new JSONObject(jsonData);
                Iterator<String> keys = jsonDataObject.keys();
                while (keys.hasNext()) {
                    String category = keys.next();
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);
                    String urlsKey = categoryData.keys().next();
                    categoriesList.add(category);
                    Iterator<String> categoryDataKeys = categoryData.keys();
                    while (categoryDataKeys.hasNext()) {
                        String key = categoryDataKeys.next();
                        if (!key.equals(urlsKey)) {
                            if (!(categoryData.get(key) instanceof JSONObject)) {
                                tabIconUrls.add(categoryData.getString(key));
                                System.out.println(key + ": " + categoryData.getString(key));
                            }
                        }
                    }

                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        return tabIconUrls;
    }

    public ArrayList<String> getCatList(String jsonInfo) {

        ArrayList<String> categoriesList = new ArrayList<>();
        if (jsonInfo != null && jsonInfo.length() > 0) {
            try {
                // Parse the JSON data
                JSONObject jsonDataObject = new JSONObject(jsonInfo);

                // Iterate through the JSON object
                Iterator<String> keys = jsonDataObject.keys();
                while (keys.hasNext()) {
                    String category = keys.next();
                    JSONObject categoryData = jsonDataObject.getJSONObject(category);

                    // Get the dynamic key for URLs from the JSON data
                    String urlsKey = categoryData.keys().next();

                    // Add category to the list
                    categoriesList.add(category);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
//            }
        }
        return categoriesList;
    }

    public ArrayList<String> loadLocalisedCatNameString(Context context, String jsonData) {
        String storedLanguage = "";

        ArrayList<String> localisedList = new ArrayList<>();
        ArrayList<String> localisedListFinal = new ArrayList<>();
        getContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences("my_shared_pref", Context.MODE_PRIVATE);
        storedLanguage = sharedPreferences.getString("chosen_language", "en");
        if (jsonData != null && jsonData.length() > 0 && !jsonData.isEmpty()) {


            try {
                JSONObject jsonDataObj = new JSONObject(jsonData);

                // Iterate through each category
                Iterator<String> categoryKeys = jsonDataObj.keys();
                while (categoryKeys.hasNext()) {
                    String categoryKey = categoryKeys.next();
                    JSONObject category = jsonDataObj.getJSONObject(categoryKey);

                    // Iterate through the keys of the current category
                    Iterator<String> categoryDataKeys = category.keys();
                    while (categoryDataKeys.hasNext()) {
                        String dataKey = categoryDataKeys.next();

                        if (category.get(dataKey) instanceof JSONObject) {
                            // Check if the value is an object (potentially cat_name_localised)
                            JSONObject dataObject = category.getJSONObject(dataKey);

                            // Iterate through the keys of the potential cat_name_localised
                            Iterator<String> catNameKeys = dataObject.keys();
                            while (catNameKeys.hasNext()) {
                                String catNameKey = catNameKeys.next();
                                String categoryName = dataObject.getString(catNameKey);

                                // Add the categoryName to your ArrayList or perform further actions
                                // You can use categoryName to get the corresponding value
                                localisedList.add(categoryName);
                                System.out.println(categoryName);
                                System.out.println(localisedList);


                                // Check if the key in cat_name_localised matches the stored language
                                if (category.has(dataKey)) {
                                    JSONObject catNameLocalised = category.getJSONObject(dataKey);

                                    if (catNameKey.equals(storedLanguage)) {
                                        String categoryNameL = catNameLocalised.getString(storedLanguage);
                                        // Add the categoryName to your ArrayList or perform further actions
                                        // You can use categoryName to get the corresponding value
                                        localisedListFinal.add(categoryNameL);
                                        System.out.println(categoryNameL);
                                        System.out.println(categoryNameL);
                                    }
                                }
                            }
                        }
                    }
                }
                System.out.println("Aapthi Tech " + localisedListFinal);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
//        }
        return localisedListFinal;
    }

    public static class ViewPagerAdapterSticker extends FragmentPagerAdapter {
        private final List<Fragment> mFragmentList = new ArrayList<>();
        private final List<String> mFragmentTitleList = new ArrayList<>();

        public ViewPagerAdapterSticker(FragmentManager fragment) {
            super(fragment);
        }

        public ViewPagerAdapterSticker(Fragment fragment) {
            super(fragment.getChildFragmentManager());
        }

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
//            mFragmentTitleList.add(title);
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return null;
        }
    }

}