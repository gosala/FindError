package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import static android.content.Context.MODE_PRIVATE;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.app.ActionBar;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.HomeActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.activity.MainActivity;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.interfaces.NavigationCustomHomeDialogListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Objects;

public class UserLauchCountManager {

    private static final String PREF_NAME = "UserLaunch";
    private static final String KEY_SHARE_PREF = "UserLaunchCount";
    private static final int MAX_LAUNCH_COUNT = 5;
    public static NavigationCustomHomeDialogListener navigationListener;
    private static JSONObject catNameImageJSON;

    public static void setNavigationListener(NavigationCustomHomeDialogListener listener) {
        navigationListener = listener;
    }

    public static void saveUserLaunchCountPreference(Context context, int value) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREF_NAME, MODE_PRIVATE).edit();
        editor.putInt(KEY_SHARE_PREF, value);
        editor.apply();
    }

    public static int getUserLaunchCountPreference(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        return prefs.getInt(KEY_SHARE_PREF, 0);
    }

    public static void incrementLaunchCount(Context context, Activity activity, String jsonString) {

        int launchCount = getUserLaunchCountPreference(context);
        if (launchCount < MAX_LAUNCH_COUNT) {
            launchCount++;
            saveUserLaunchCountPreference(context, launchCount);
            loadCatNameImageJSON(jsonString);
            showDialog(activity, context, launchCount);
        }
    }

    private static void loadCatNameImageJSON(String jsonString) {
        try {
            catNameImageJSON = new JSONObject(jsonString);
        } catch (JSONException e) {
            e.printStackTrace();
            catNameImageJSON = null;
        }
    }

    private static String getCategoryNameFromJSON(int launchCount) {
        if (catNameImageJSON == null) {
            return null;
        }
        try {
            JSONArray categories = catNameImageJSON.getJSONArray("categories");
            if (launchCount >= 0 && launchCount < categories.length()) {
                JSONObject category = categories.getJSONObject(launchCount);
                return category.getString("catName");
            } else {
                return "Retro";
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    private static void showDialog(Activity activity, Context context, int launchCount) {
        if (context == null || activity == null) {
            return;
        }
        Dialog styleDialog = new Dialog(activity);
        styleDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        styleDialog.setContentView(R.layout.dialog_app_cat_features);
        Objects.requireNonNull(styleDialog.getWindow()).setGravity(Gravity.CENTER);
        Window window = styleDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT);
            window.setWindowAnimations(R.style.RatingDialogAnimation);
        }
        styleDialog.setCancelable(false);
        ImageView close_this = styleDialog.findViewById(R.id.close_this);

        ImageView imagesLauchImage = styleDialog.findViewById(R.id.imagesLauchImage);
        LinearLayout filterTryNowButton = styleDialog.findViewById(R.id.filterTryNowButton);
        TextView quoteText = styleDialog.findViewById(R.id.quoteText);
        quoteText.setSelected(true);

        String catName = getCategoryNameFromJSON(launchCount);
        Log.d("catNamecatName ", "catName:  1  " + launchCount);


        startZoomAnimation(filterTryNowButton);

        if (catName != null) {
            Log.d("catNamecatName ", "catName:  2   " + catName);
            String imageName = getImageNameFromJSON(catName);
            if (imageName != null) {
                Glide.with(context.getApplicationContext())
                        .load(imageName)
                        .into(imagesLauchImage);
            }

            String localizedQuote = getLocalizedQuote(catName, context);
            quoteText.setText(localizedQuote);

            String finalCatName = catName;
            filterTryNowButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setRestictFilterDialogHome(false);
                    }

                    if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.getCatList() != null && !HomeActivity.homeActivity.getCatList().isEmpty()) {
                        ArrayList<String> catNames = HomeActivity.homeActivity.getCatList();
                        int position = catNames.indexOf(finalCatName);
                        if (position != -1) {
                            if (position >= 1) {
                                Intent intent = new Intent(context, MainActivity.class);
                                intent.putExtra("tabposition", position - 1);
                                context.startActivity(intent);
                                if (styleDialog != null && styleDialog.isShowing()) {
                                    styleDialog.dismiss();
                                }

                            }
                        } else {
                            Log.d("catNamecatName ", "catName:  3   " + catName + "      finalCatName :" + finalCatName);
                        }
                    }

                }
            });


            if (HomeActivity.homeActivity != null && HomeActivity.homeActivity.getCatList() != null && !HomeActivity.homeActivity.getCatList().isEmpty()) {
                ArrayList<String> catNames = HomeActivity.homeActivity.getCatList();
                int position = catNames.indexOf(finalCatName);
                if (position != -1) {
                    styleDialog.show();
                }
            }


        } else {

        }

        close_this.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (CommonMethods.getInstance() != null) {
                    CommonMethods.getInstance().setRestictFilterDialogHome(false);
                }
                if (styleDialog != null && styleDialog.isShowing()) {
                    styleDialog.dismiss();
                }
            }
        });

    }

    private static void startZoomAnimation(View view) {
        ObjectAnimator zoomInX = ObjectAnimator.ofFloat(view, "scaleX", 0.9f, 1.0f);
        ObjectAnimator zoomInY = ObjectAnimator.ofFloat(view, "scaleY", 0.9f, 1.0f);
        zoomInX.setDuration(1000);
        zoomInY.setDuration(1000);
        ObjectAnimator zoomOutX = ObjectAnimator.ofFloat(view, "scaleX", 1.0f, 0.9f);
        ObjectAnimator zoomOutY = ObjectAnimator.ofFloat(view, "scaleY", 1.0f, 0.9f);
        zoomOutX.setDuration(1000);
        zoomOutY.setDuration(1000);
        AnimatorSet zoomInSet = new AnimatorSet();
        zoomInSet.playTogether(zoomInX, zoomInY);
        AnimatorSet zoomOutSet = new AnimatorSet();
        zoomOutSet.playTogether(zoomOutX, zoomOutY);
        AnimatorSet zoomAnimatorSet = new AnimatorSet();
        zoomAnimatorSet.playSequentially(zoomInSet, zoomOutSet);

        zoomAnimatorSet.addListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                // Do nothing
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                zoomAnimatorSet.start(); // Loop the animation
            }

            @Override
            public void onAnimationCancel(Animator animation) {
            }

            @Override
            public void onAnimationRepeat(Animator animation) {
            }
        });
        zoomAnimatorSet.start();
    }

    private static String getLocalizedQuote(String catName, Context context) {
        if (catNameImageJSON == null) {
            return null;
        }
        try {
            JSONArray categories = catNameImageJSON.getJSONArray("categories");
            for (int i = 0; i < categories.length(); i++) {
                JSONObject category = categories.getJSONObject(i);
                if (category.getString("catName").equals(catName)) {
                    Log.d("catNamecatName ", "catName:  5   " + category.getString("catName").equals(catName));
                    JSONObject catquote_converted = category.getJSONObject("catquote_converted");
                    SharedPreferences sharedPreferences = context.getSharedPreferences("my_shared_pref", MODE_PRIVATE);
                    String storedLanguage = sharedPreferences.getString("chosen_language", "en");
                    String quote = catquote_converted.optString(storedLanguage, catquote_converted.optString("en"));
                    return quote;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    private static String getImageNameFromJSON(String catName) {
        if (catNameImageJSON == null) {
            return null;
        }
        try {
            JSONArray categories = catNameImageJSON.getJSONArray("categories");
            for (int i = 0; i < categories.length(); i++) {
                JSONObject category = categories.getJSONObject(i);
                if (category.getString("catName").equals(catName)) {
                    return category.getString("imageUrl");
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static int getLaunchCountOnly(Context context) {
        return getUserLaunchCountPreference(context);
    }
}