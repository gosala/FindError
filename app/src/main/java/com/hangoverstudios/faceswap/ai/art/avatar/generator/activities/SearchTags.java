package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.serach.SearchTagAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.serach.SearchTagOfflineAdapter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SearchTags extends AppCompatActivity implements SearchTagAdapter.OnTagClickListener, SearchTagOfflineAdapter.OnTagClickListener {

    public static SearchTags searchTags;
    public RelativeLayout categoryNotFoundLayout;
    List<String> entags = Arrays.asList("#Car", "#Wall", "#Nature", "#Animals", "#Art", "#Abstract", "#Cities", "#Technology");
    List<String> englishTags = Arrays.asList("#Car", "#Wall", "#Nature", "#Animals", "#Art", "#Abstract", "#Cities", "#Technology");
    AppCompatEditText searchBar;
    SearchTagAdapter serachTagAdapter = null;
    SearchTagOfflineAdapter searchTagOfflineAdapter;
    RecyclerView hastagRecyclerview;
    LinearLayout searchLay;
    ImageView backSearch;
    TextView tvCategoryNotFound;
    String nonExstingTag = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_tags);
        searchTags = this;
        searchBar = findViewById(R.id.search_bar);
        categoryNotFoundLayout = findViewById(R.id.categoryNotFoundLayout);
        tvCategoryNotFound = findViewById(R.id.tvCategoryNotFound);


        hastagRecyclerview = findViewById(R.id.hastagRecyclerview);
        searchLay = findViewById(R.id.searchLay);
        backSearch = findViewById(R.id.backSearch);

        if (CommonMethods.getInstance() != null) {

            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                if (CommonMethods.getInstance().getEnglishTags() != null) {
                    englishTags = CommonMethods.getInstance().getEnglishTags();
                }
                if (CommonMethods.getInstance().getEntags() != null) {
                    entags = CommonMethods.getInstance().getEntags();
                }
            } else {
                if (HomeActivity.homeActivity != null) {
                    if (HomeActivity.homeActivity.getCatList() != null && !HomeActivity.homeActivity.getCatList().isEmpty()
                            && !HomeActivity.homeActivity.loadLocalisedCatNameString(SearchTags.this).isEmpty()) {

                        if (HomeActivity.homeActivity != null
                                && HomeActivity.homeActivity.getCatList() != null
                                && !HomeActivity.homeActivity.getCatList().isEmpty()
                                && HomeActivity.homeActivity.loadLocalisedCatNameString(SearchTags.this) != null
                                && !HomeActivity.homeActivity.loadLocalisedCatNameString(SearchTags.this).isEmpty()) {
                            List<String> localizedTags = HomeActivity.homeActivity.loadLocalisedCatNameString(SearchTags.this);
                            if (localizedTags != null && localizedTags.size() > 2) {
                                List<String> filteredLocalizedTags = localizedTags.subList(2, localizedTags.size());
                                entags = new ArrayList<>(filteredLocalizedTags);
                                englishTags = new ArrayList<>(filteredLocalizedTags);

                                List<String> english = HomeActivity.homeActivity.getCatList();
                                if (english != null && english.size() > 2) {
                                    List<String> filteredEnglishTags = english.subList(2, english.size());
                                    englishTags = new ArrayList<>(filteredEnglishTags);
                                    entags = new ArrayList<>(filteredLocalizedTags);
                                }
                            }

                        }
                    }
                } else {
                    entags = Arrays.asList("#Car", "#Wall", "#Nature", "#Animals", "#Art", "#Abstract", "#Cities", "#Technology");
                    englishTags = entags;
                }
            }
        }
        backSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }
        });


        if (hastagRecyclerview == null) return; // Safety check

        LinearLayoutManager layoutManager = new LinearLayoutManager(SearchTags.this, LinearLayoutManager.VERTICAL, false);
        layoutManager.setSmoothScrollbarEnabled(true);
        hastagRecyclerview.setLayoutManager(layoutManager);
        hastagRecyclerview.setItemViewCacheSize(10);
        hastagRecyclerview.setNestedScrollingEnabled(false);

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
            if (CommonMethods.getInstance() != null) {
                serachTagAdapter = new SearchTagAdapter(
                        SearchTags.this,
                        CommonMethods.getInstance().getTagItemForHashtags(),
                        SearchTags.this
                );
                hastagRecyclerview.setAdapter(serachTagAdapter);
            }
        } else {
            if (CommonMethods.getInstance() != null) {
                searchTagOfflineAdapter = new SearchTagOfflineAdapter(
                        SearchTags.this,
                        entags != null ? entags : new ArrayList<>(),
                        englishTags != null ? englishTags : new ArrayList<>(),
                        SearchTags.this
                );
                hastagRecyclerview.setAdapter(searchTagOfflineAdapter);
            }
        }


        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                    serachTagAdapter.filter(charSequence.toString());
                    nonExstingTag = charSequence.toString();
                    tvCategoryNotFound.setText(charSequence.toString() + " Category Not Found");
                } else {
                    searchTagOfflineAdapter.filter(charSequence.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                // Handle after text change
            }
        });


        findViewById(R.id.btnYesRequest).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (nonExstingTag != null && !nonExstingTag.isEmpty()) {
                    if (CommonMethods.getInstance()!=null){
                        CommonMethods.getInstance().setUserSelectedTabEnglishName(nonExstingTag);
                    }
                    Intent intent = new Intent(SearchTags.this, HashtagResultScreen.class);
                    Log.d("TagPassedToAct", "onTagClick: " + nonExstingTag);
                    intent.putExtra("selected_tag", nonExstingTag);
                    intent.putExtra("non_exsting_cat", "yes");
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                }
            }
        });


        setStatusBarBackground();


    }


    @Override
    protected void onResume() {
        super.onResume();
        if (searchBar != null) {
            searchBar.setText("");
        }
    }

    private void setStatusBarBackground() {
        Window window = getWindow();
        Drawable background = ContextCompat.getDrawable(this, R.drawable.status_bar_gradient);
        window.setStatusBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS);
            }
        }

        if (background != null) {
            window.getDecorView().setBackground(background);
        }
    }


    @Override
    public void onTagClick(String tag) {

        Intent intent = new Intent(SearchTags.this, HashtagResultScreen.class);
        Log.d("TagPassedToAct", "onTagClick: " + tag);
        intent.putExtra("selected_tag", tag); // passing the tag
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();

        finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}