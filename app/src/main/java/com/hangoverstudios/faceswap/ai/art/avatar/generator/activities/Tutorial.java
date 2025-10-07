package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;
import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.VideoView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.FlipTextView;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.Localize;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.SliderItem;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.UserLaunchCountToShowPremiumManager;
import java.util.ArrayList;
import java.util.List;

public class Tutorial extends AppCompatActivity {
    public FirebaseAnalytics mFirebaseAnaytics;
    VideoView videoView;
    String videoPath;
    private LinearLayout dotsLayout, skipTuto, tryThis;
    private ViewPager2 viewPager;
    private SliderAdapter sliderAdapter;
    private List<SliderItem> sliderItems;
    private ImageView next;
    private TextView continueTextTuto, htuText;
    private RelativeLayout videoTutorialLayout;
    private FlipTextView flipTextViewStepsToUse;


    private List<String> getFlipTextData() {
        List<String> flipTexts = new ArrayList<>();
        flipTexts.add(getString(R.string.select_avatar_to_swap));
        flipTexts.add(getString(R.string.upload_photo_from_camera_or_gallery));
        flipTexts.add(getString(R.string.select_photo_from_gallery));
        flipTexts.add(getString(R.string.click_on_generate_button));
        flipTexts.add(getString(R.string.wait_1));
        flipTexts.add(getString(R.string.you_will_get_result));

        return flipTexts;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_tutorial);
        Window window = getWindow();
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(Color.TRANSPARENT);


        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);
        flipTextViewStepsToUse = findViewById(R.id.flipTextViewStepsToUse);
        videoTutorialLayout = findViewById(R.id.videoTutorialLayout);
        htuText = findViewById(R.id.htuText);
        continueTextTuto = findViewById(R.id.continueTextTuto);
        tryThis = findViewById(R.id.tryThis);

        continueTextTuto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                skipTutorial();
            }
        });

        flipTextViewStepsToUse.addFlipDataLogic(getFlipTextData(), Tutorial.this);
        flipTextViewStepsToUse.addFlipDataLogic(getFlipTextData(), Tutorial.this);
        flipTextViewStepsToUse.startFlipping();
        dotsLayout = findViewById(R.id.dotsLayout);
        viewPager = findViewById(R.id.viewPagerTut);
        next = findViewById(R.id.next_from_tut);
        skipTuto = findViewById(R.id.skipTuto);

        Intent intent1 = getIntent();
        if (intent1.hasExtra("lang")) {
            String fromValue = intent1.getStringExtra("lang");
            chooseLang(fromValue);
            Log.d("Lang", "onCreate: " + fromValue);
        }


        if (getIntent() != null && getIntent().getStringExtra("fromHome") != null) {
            String fromSetting = getIntent().getStringExtra("fromHome");
            if ("toTuto".equals(fromSetting)) {
                continueTextTuto.setText(R.string.got_it);
            }
        }

        sliderItems = new ArrayList<>();
        sliderItems.add(new SliderItem(R.drawable.tut1, getString(R.string.tutHead1), getString(R.string.tutSub1)));
        sliderItems.add(new SliderItem(R.drawable.tut2, getString(R.string.tutHead2), getString(R.string.tutSub2)));
        sliderItems.add(new SliderItem(R.drawable.tut3, getString(R.string.tutHead3), getString(R.string.tutSub3)));

        sliderAdapter = new SliderAdapter(sliderItems);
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

        skipTuto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                skipTutorial();
            }
        });

        next.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            if (currentItem < sliderItems.size() - 1) {
                viewPager.setCurrentItem(currentItem + 1, true);
            } else if (currentItem == sliderItems.size() - 1) {
                if (getIntent() != null && getIntent().getStringExtra("fromSetting") != null) {
                    String fromSetting = getIntent().getStringExtra("fromSetting");
                    if ("toTutorial".equals(fromSetting)) {
                        Intent intent = new Intent(Tutorial.this, HomeActivity.class);
                        intent.putExtra("from", "Splash");
                        startActivity(intent);
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                        Log.d("TUTORIAL", "onCreate: 1");
                        finish();
                    } else {
                        Log.d("TUTORIAL", "onCreate: 2");
                    }
                } else {
                    Intent intent = new Intent(Tutorial.this, HomeActivity.class);
                    intent.putExtra("from", "Splash");
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    finish();
                    Log.d("TUTORIAL", "onCreate: 5");
                }
            }
        });

        this.playVideo();


        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableVideoInTutorialScreen()) {
            videoTutorialLayout.setVisibility(View.VISIBLE);
            htuText.setVisibility(View.VISIBLE);
            viewPager.setVisibility(View.GONE);
            dotsLayout.setVisibility(View.GONE);
            next.setVisibility(View.GONE);
            skipTuto.setVisibility(View.INVISIBLE);
        } else {
            next.setVisibility(View.VISIBLE);
            viewPager.setVisibility(View.VISIBLE);
            dotsLayout.setVisibility(View.VISIBLE);
            videoTutorialLayout.setVisibility(View.GONE);
            htuText.setVisibility(View.GONE);
            skipTuto.setVisibility(View.VISIBLE);
        }
        startZoomAnimation();
        startZoomAnimationn();

    }


    private void startZoomAnimation() {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(continueTextTuto, "scaleX", 0.9f, 1.0f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(continueTextTuto, "scaleY", 0.9f, 1.0f);
        zoomInX.setDuration(700);
        zoomInY.setDuration(700);
        ObjectAnimator zoomOutX = ObjectAnimator.ofFloat(continueTextTuto, "scaleX", 1.0f, 0.9f);
        ObjectAnimator zoomOutY = ObjectAnimator.ofFloat(continueTextTuto, "scaleY", 1.0f, 0.9f);
        zoomOutX.setDuration(700);
        zoomOutY.setDuration(700);
        AnimatorSet zoomInSet = new AnimatorSet();
        zoomInSet.playTogether(zoomInX, zoomInY);
        AnimatorSet zoomOutSet = new AnimatorSet();
        zoomOutSet.playTogether(zoomOutX, zoomOutY);
        AnimatorSet zoomAnimatorSet = new AnimatorSet();
        zoomAnimatorSet.playSequentially(zoomInSet, zoomOutSet);

        zoomAnimatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {
                // Do nothing
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                zoomAnimatorSet.start();
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {
            }
        });
        zoomAnimatorSet.start();
    }

    private void startZoomAnimationn() {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(tryThis, "scaleX", 0.95f, 1.0f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(tryThis, "scaleY", 0.95f, 1.0f);
        zoomInX.setDuration(800);
        zoomInY.setDuration(800);
        ObjectAnimator zoomOutX = ObjectAnimator.ofFloat(tryThis, "scaleX", 1.0f, 0.95f);
        ObjectAnimator zoomOutY = ObjectAnimator.ofFloat(tryThis, "scaleY", 1.0f, 0.95f);
        zoomOutX.setDuration(800);
        zoomOutY.setDuration(800);
        AnimatorSet zoomInSet = new AnimatorSet();
        zoomInSet.playTogether(zoomInX, zoomInY);
        AnimatorSet zoomOutSet = new AnimatorSet();
        zoomOutSet.playTogether(zoomOutX, zoomOutY);
        AnimatorSet zoomAnimatorSet = new AnimatorSet();
        zoomAnimatorSet.playSequentially(zoomInSet, zoomOutSet);

        zoomAnimatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {
                // Do nothing
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                zoomAnimatorSet.start();
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {
            }
        });
        zoomAnimatorSet.start();
    }

    private void skipTutorial() {
        if (getIntent() != null && getIntent().getStringExtra("fromSetting") != null) {
            String fromSetting = getIntent().getStringExtra("fromSetting");
            if ("toTutorial".equals(fromSetting)) {
                finish();
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            } else {

            }
        } else {
            if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
                if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().enablePremiumAfterTutorial()) {
                    if (RemoteValues.getRemoteValues().getGoPremiumCountFromTutorial() != -1 && RemoteValues.getRemoteValues().getGoPremiumCountFromTutorial() > 0) {
                        int lauchCount = UserLaunchCountToShowPremiumManager.getVisitCount(Tutorial.this);
                        if (lauchCount > 0) {
                            Intent intent = new Intent(Tutorial.this, PremiumScreen.class);
                            intent.putExtra("from", "Splash");
                            startActivity(intent);
                            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            finish();
                            Log.d("TUTORIAL", "onCreate: 3");
                        } else {
                            Intent intent = new Intent(Tutorial.this, HomeActivity.class);
                            intent.putExtra("from", "Splash");
                            startActivity(intent);
                            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                            finish();
                            Log.d("TUTORIAL", "onCreate: 5");
                        }
                    } else {
                        Log.d("TUTORIAL", "onCreate: 4");
                    }
                } else {
                    Intent intent = new Intent(Tutorial.this, HomeActivity.class);
                    intent.putExtra("from", "Splash");
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    finish();
                    Log.d("TUTORIAL", "onCreate: 5");
                }
            } else {
                Intent intent = new Intent(Tutorial.this, HomeActivity.class);
                intent.putExtra("from", "Splash");
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                finish();
                Log.d("TUTORIAL", "onCreate: 5");
            }
        }
    }

    public void playVideo() {

        videoView = findViewById(R.id.videoView);
        videoPath = "android.resource://" + getPackageName() + "/" + R.raw.tuto_video;
        if (videoPath != null) {
            videoView.setVideoURI(Uri.parse(videoPath));
            videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mediaPlayer) {
                    videoView.start();
                }
            });
        } else {
            Log.d("videoPathGet", "playVideo: path is null");
        }

        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mediaPlayer) {
                resetVideo();
            }
        });


        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mediaPlayer, int what, int extra) {
                return true;
            }
        });
    }

    private void resetVideo() {
        videoView.seekTo(0);
        videoView.start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().getMainUrl() == null) {
                Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
                if (intent != null) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }
            }
        } else {
            Intent intent = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        }
    }

    public void logScreenView(Activity activity, String screenName) {
        Bundle params = new Bundle();
        params.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName);
        params.putString(FirebaseAnalytics.Param.SCREEN_CLASS, activity.getClass().getSimpleName());
        mFirebaseAnaytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, params);
    }

    private void chooseLang(String language) {
        Localize.setLocale(Tutorial.this, language);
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
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        // refresh your views here
        super.onConfigurationChanged(newConfig);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();


    }

    public static class SliderAdapter extends RecyclerView.Adapter<SliderAdapter.SliderViewHolder> {

        private final List<SliderItem> sliderItems;

        public SliderAdapter(List<SliderItem> sliderItems) {
            this.sliderItems = sliderItems;
        }

        @NonNull
        @Override
        public SliderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.slider1, parent, false);
            return new SliderViewHolder(view);
        }

        @SuppressLint("SetTextI18n")
        @Override
        public void onBindViewHolder(@NonNull SliderViewHolder holder, int position) {
//            holder.imageView.setImageResource(sliderItems.get(position));
            if (position >= 0 && position < sliderItems.size()) {
                SliderItem currentItem = sliderItems.get(position);
                holder.imageView.setImageResource(currentItem.getImageResourceId());
                holder.textHead.setText(currentItem.getTitle());
                holder.textSub.setText(currentItem.getSubtitle());
            } else {
                // Handle the out-of-bounds scenario
                Log.e("SliderAdapter", "Invalid position: " + position);
                // You might want to set default values or hide the item in the UI
                holder.imageView.setImageResource(R.drawable.tut1);
                holder.textHead.setText(R.string.face_swap_magic_n);
                holder.textSub.setText(R.string.swap_your_face);
            }

        }

        @Override
        public int getItemCount() {
            return sliderItems.size();
        }

        static class SliderViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            TextView textHead, textSub;

            public SliderViewHolder(@NonNull View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.image_main);
                textHead = itemView.findViewById(R.id.slider_title1);
                textSub = itemView.findViewById(R.id.slider_title2);
            }
        }
    }

}