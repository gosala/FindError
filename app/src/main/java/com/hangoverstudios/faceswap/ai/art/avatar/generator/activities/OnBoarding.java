package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.MyFirebaseLogEvents;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.Localize;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.SliderItem;

import java.util.ArrayList;
import java.util.List;

public class OnBoarding extends AppCompatActivity {
    private LinearLayout dotsLayout;
    private ViewPager2 viewPager;
    private SliderAdapter sliderAdapter;
    private List<SliderItem> sliderItems;
    private ImageView next;
    public FirebaseAnalytics mFirebaseAnaytics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_on_boarding);


        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);

        dotsLayout = findViewById(R.id.dotsLayout);
        viewPager = findViewById(R.id.viewPagerTut);
        next = findViewById(R.id.next_from_tut);

        Intent intent1 = getIntent();
        if (intent1.hasExtra("lang")) {
            String fromValue = intent1.getStringExtra("lang");
            chooseLang(fromValue);
            Log.d("Lang", "onCreate: "+fromValue);
        }

        getWindow().setStatusBarColor(Color.TRANSPARENT);

        sliderItems = new ArrayList<>();
        sliderItems.add(new SliderItem(R.drawable.img_on_board_a, getString(R.string.tutHead1), getString(R.string.tutSub1)));
        sliderItems.add(new SliderItem(R.drawable.img_on_board_b, getString(R.string.tutHead2), getString(R.string.tutSub2)));
        sliderItems.add(new SliderItem(R.drawable.img_on_board_c, getString(R.string.tutHead3), getString(R.string.tutSub3)));

        sliderAdapter = new SliderAdapter(OnBoarding.this, sliderItems);
        viewPager.setAdapter(sliderAdapter);

        viewPager.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                viewPager.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                int initialPage = viewPager.getCurrentItem();
                addDotsIndicator(initialPage);
            }
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                addDotsIndicator(position);
            }
        });

        viewPager.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            if (currentItem < sliderItems.size() - 1) {
                viewPager.setCurrentItem(currentItem + 1, true);
            }
        });

        next.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            if (currentItem < sliderItems.size() - 1) {
                MyFirebaseLogEvents.logCustomEvent(next.getContext(), "onBoarding_next_clicked");
                viewPager.setCurrentItem(currentItem + 1, true);
            } else if (currentItem == sliderItems.size() - 1) {

                MyFirebaseLogEvents.logCustomEvent(next.getContext(), "onBoarding_completed_started_home");

                Intent intent = new Intent(OnBoarding.this, HomeActivity.class);
                ActivityOptions options = ActivityOptions.makeCustomAnimation(OnBoarding.this, R.anim.slide_in_right, R.anim.slide_out_left);
                intent.putExtra("from", "Splash");
                startActivity(intent, options.toBundle());
                finish();
            }
        });

    }


    @Override
    protected void onResume() {
        super.onResume();
        logScreenView(this, "Processing");
    }

    public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }

    private void chooseLang(String language) {
        Localize.setLocale(OnBoarding.this, language);
//        this.recreate();
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void addDotsIndicator(int position) {
        dotsLayout.removeAllViews();
        ImageView[] dots = new ImageView[sliderItems.size()];
        for (int i = 0; i < dots.length; i++) {
            dots[i] = new ImageView(this);
            dots[i].setImageDrawable(getResources().getDrawable(
                    i == position ? R.drawable.dot_selected : R.drawable.dot_unselected
            ));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );

            params.setMargins(8, 0, 8, 0);
            dotsLayout.addView(dots[i], params);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        // refresh your views here
        super.onConfigurationChanged(newConfig);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    public class SliderAdapter extends RecyclerView.Adapter<SliderAdapter.SliderViewHolder> {

        private List<SliderItem> sliderItems;
        Context context;

        public SliderAdapter(Context context, List<SliderItem> sliderItems) {
            this.sliderItems = sliderItems;
            this.context = context;
        }

        @NonNull
        @Override
        public SliderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.on_board_a, parent, false);
            return new SliderViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull SliderViewHolder holder, int position) {
            SliderItem currentItem = sliderItems.get(position);
            holder.imageView.setImageResource(currentItem.getImageResourceId());
            holder.textHead.setText(currentItem.getTitle());
            holder.textSub.setText(currentItem.getSubtitle());
            Glide.with(context)
                    .asGif()
                    .load(R.drawable.loading_ad)
                    .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                    .into(holder.loadingAdTut);
            String adUnitId;
            switch (position) {
                case 0:
                    adUnitId = context.getString(R.string.admob_native_tut1);
                    break;
                case 1:
                    adUnitId = context.getString(R.string.admob_native_tut2);
                    break;
                case 2:
                    adUnitId = context.getString(R.string.admob_native_tut3);
                    break;
                default:
                    adUnitId = context.getString(R.string.admob_native);
                    break;
            }
            CommonMethods.getInstance().loadNativeAdOnBoard(context, holder.nativeAdTut, adUnitId, holder.loadingAdTut);
        }

        @Override
        public int getItemCount() {
            return sliderItems.size();
        }

        class SliderViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView, loadingAdTut;
            TextView textHead, textSub;
            FrameLayout nativeAdTut;

            public SliderViewHolder(@NonNull View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.image_main);
                textHead = itemView.findViewById(R.id.slider_title1);
                textSub = itemView.findViewById(R.id.slider_title2);
                nativeAdTut = itemView.findViewById(R.id.nativeAdTut);
                loadingAdTut = itemView.findViewById(R.id.loadingAdTut);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

}