package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.IAP.BillingSubscription;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.IAP.ProductPrice;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.AnalyticsConstants;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.LocaleHelper;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import java.text.DecimalFormat;
import java.util.Objects;

public class PremiumScreen extends AppCompatActivity {
    private final String PRODUCT_ID_WEEKLY = "weekly_subscription";
    private final String PRODUCT_ID_YEARLY = "yearly_subscription";
    private final String PRODUCT_ID_MONTHLY = "monthly_subscription";
    private final Bundle premiumScreenAnlyticsBundle = new Bundle();
    public FirebaseAnalytics mFirebaseAnaytics;


    private String produtID;
    private BillingSubscription billingSubscription;
    private TextView week, year, month, yearPrice, perweekPrice, perMonthPrice;
    private String planChoosen;
    private TextView Continue, Restore;
    private SharedPreferences sharedPrefer;
    private Dialog restore;
    private TextView fea1, fea2, fea3, fea4;
    private ImageView close;
    private RelativeLayout weekly, yearly, monthly, monthlyLay;
    private TextView ppolicy, terms;
    private ImageView generatedImage;
    private TextView yearLyText, weekTxt, monthlytext;


    private String proFromAction;


    private RadioButton weekRB, monthRB, yearRB;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_premium_screen);
        Window window = getWindow();
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        getWindow().setStatusBarColor(Color.TRANSPARENT);

        TextView fsmName = findViewById(R.id.fsmName);

        fsmName.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                fsmName.getViewTreeObserver().removeOnPreDrawListener(this);
                int colorStart = Color.parseColor("#FDE968");
                int colorEnd = Color.parseColor("#FBAA13");
                LinearGradient gradient = new LinearGradient(0, 0, fsmName.getWidth(), 0,
                        new int[]{colorStart, colorEnd}, null, Shader.TileMode.CLAMP);
                fsmName.getPaint().setShader(gradient);
                return true;
            }
        });


        weekRB = findViewById(R.id.weekRB);
        monthRB = findViewById(R.id.monthRB);
        yearRB = findViewById(R.id.yearRB);
        yearLyText = findViewById(R.id.yearLy);
        weekTxt = findViewById(R.id.weekTxt);
        perMonthPrice = findViewById(R.id.perMonthPrice);
        monthlytext = findViewById(R.id.monthlytext);

        yearPrice = findViewById(R.id.yearPrice);

        billingSubscription = new BillingSubscription(PremiumScreen.this, PremiumScreen.this);
        mFirebaseAnaytics = FirebaseAnalytics.getInstance(this);


        premiumScreenAnlyticsBundle.putString("Activity", "PremiumScreen");
        proFromAction = getIntent().getStringExtra("enablePremiumFlowAndChooseAction");

        // Get current count
        SharedPreferences prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        int viewCount = prefs.getInt("iap_screen_count", 0);

        // Increment count
        viewCount++;
        prefs.edit().putInt("iap_screen_count", viewCount).apply();


        if (proFromAction != null) {
            if (!proFromAction.equals("")) {
                Bundle params = new Bundle();
                params.putString("source", proFromAction);
                params.putInt("convert_number", viewCount);
                mFirebaseAnaytics.logEvent(AnalyticsConstants.iap_view, params);
            } else {
                Bundle params = new Bundle();
                params.putInt("convert_number", viewCount);
                mFirebaseAnaytics.logEvent(AnalyticsConstants.iap_view, params);
            }
        }

        close = findViewById(R.id.close);
        monthlyLay = findViewById(R.id.monthlyLay);
        weekly = findViewById(R.id.premium_weekly_sel_lay);
        monthly = findViewById(R.id.premium_month_sel_lay);
        yearly = findViewById(R.id.premium_yearly_sel_lay);
        Continue = findViewById(R.id.continue_subcription);
        fea1 = findViewById(R.id.fea1);
        fea2 = findViewById(R.id.fea2);
        fea3 = findViewById(R.id.fea3);
        fea4 = findViewById(R.id.fea4);
        generatedImage = findViewById(R.id.generatedImage);
        week = findViewById(R.id.perWeek);
        perweekPrice = findViewById(R.id.perweekPrice);
        month = findViewById(R.id.perMonth);
        year = findViewById(R.id.perYear);
        ppolicy = findViewById(R.id.ppolicy);
        terms = findViewById(R.id.terms);
        Restore = findViewById(R.id.pro_restore);


        week.setSelected(true);
        year.setSelected(true);
        Continue.setSelected(true);
        Restore.setSelected(true);
        fea1.setSelected(true);
        fea2.setSelected(true);
        fea3.setSelected(true);
        fea4.setSelected(true);
        ppolicy.setSelected(true);
        terms.setSelected(true);

        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().isEnableMothlySubscription()) {
                monthlyLay.setVisibility(View.VISIBLE);
                weekly.setVisibility(View.GONE);
                planChoosen = "MONTHLY";
                produtID = PRODUCT_ID_MONTHLY;
                monthRB.setChecked(true);
                yearRB.setChecked(false);
                weekRB.setChecked(false);
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Monthly");
                monthly.setBackgroundResource(R.drawable.premium_new_gradient);
                weekly.setBackgroundResource(R.drawable.premium_gradient_month);
                yearly.setBackgroundResource(R.drawable.premium_gradient_month);


            } else {
                planChoosen = "WEEKLY";
                monthRB.setChecked(false);
                yearRB.setChecked(false);
                weekRB.setChecked(true);
                produtID = PRODUCT_ID_WEEKLY;
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Weekly");
                weekly.setBackgroundResource(R.drawable.premium_new_gradient);
                yearly.setBackgroundResource(R.drawable.premium_gradient_month);
                monthly.setBackgroundResource(R.drawable.premium_gradient_month);
                weekly.setVisibility(View.VISIBLE);
                monthlyLay.setVisibility(View.GONE);


            }
        }


        Intent intent = getIntent();
        String value = intent != null ? intent.getStringExtra("from") : null;
        if ("CommonShimmerLay".equals(value)) {
            // Do nothing or log info
            Log.d("PremiumScreen", "No animation required for CommonShimmerLay source.");
        } else {
            // Safe to proceed with animation
            setSlideInAnimation(generatedImage);
        }


        ppolicy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ppolicy.setSelected(true);
                showWebView("PRIVACY_POLICY");
            }
        });

        terms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                terms.setSelected(true);
                showWebView("T&C");
            }
        });

        if (ProductPrice.productPrice != null) {
            if (ProductPrice.productPrice.getYearprice() != null) {
                year.setText(ProductPrice.productPrice.getYearprice());
                String yearPriceString = ProductPrice.productPrice.getYearprice();
                yearPriceString = convertToAsciiDigits(yearPriceString);
                String currencySymbol = yearPriceString.replaceAll("[\\d.,]", "").trim();
                String priceWithoutSymbol = yearPriceString.replaceAll("[^\\d.]", "");
                try {
                    float yearPriceFloat = Float.parseFloat(priceWithoutSymbol);
                    float dividedWeekPrice = yearPriceFloat / 52;
//                    float dividedWeekPrice = yearPriceFloat / 12;
                    DecimalFormat decimalFormat = new DecimalFormat("#.##");
                    String formattedPrice = decimalFormat.format(dividedWeekPrice);
                    String yearPriceText = currencySymbol + formattedPrice + " per week";
                    yearPrice.setText(yearPriceText);
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }

        if (ProductPrice.productPrice != null) {
            if (ProductPrice.productPrice.getMontlyprice() != null) {
                month.setText(ProductPrice.productPrice.getMontlyprice());
                perMonthPrice.setText(ProductPrice.productPrice.getMontlyprice() + getString(R.string.per_month));
            }
        }

        if (ProductPrice.productPrice != null) {
            if (ProductPrice.productPrice.getWeekprice() != null) {
                week.setText(ProductPrice.productPrice.getWeekprice());
                perweekPrice.setText(ProductPrice.productPrice.getWeekprice() + getString(R.string.per_week));
            }
        }

        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().isWeeklyHighlight()) {
                weekly.setSelected(true);
                planChoosen = "WEEKLY";
                monthRB.setChecked(false);
                yearRB.setChecked(false);
                weekRB.setChecked(true);
                produtID = PRODUCT_ID_WEEKLY;
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Weekly");
                weekly.setBackgroundResource(R.drawable.premium_new_gradient);
                yearly.setBackgroundResource(R.drawable.premium_gradient_month);
                monthly.setBackgroundResource(R.drawable.premium_gradient_month);

                perMonthPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                monthlytext.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                month.setTextColor(getColor(R.color.new_premium_dehilight_cloro));


            } else {
                yearly.setSelected(true);
                planChoosen = "YEARLY";
                produtID = PRODUCT_ID_YEARLY;
                monthRB.setChecked(false);
                yearRB.setChecked(true);
                weekRB.setChecked(false);
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Yearly");
                yearly.setBackgroundResource(R.drawable.premium_new_gradient);
                weekly.setBackgroundResource(R.drawable.premium_gradient_month);
                monthly.setBackgroundResource(R.drawable.premium_gradient_month);

                weekTxt.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                perweekPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                week.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

                perMonthPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                monthlytext.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                month.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
            }
        }

        weekRB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                weekly.setSelected(true);
                planChoosen = "WEEKLY";
                monthRB.setChecked(false);
                yearRB.setChecked(false);
                weekRB.setChecked(true);
                produtID = PRODUCT_ID_WEEKLY;
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Weekly");
                weekly.setBackgroundResource(R.drawable.premium_new_gradient);
                yearly.setBackgroundResource(R.drawable.premium_gradient_month);
                monthly.setBackgroundResource(R.drawable.premium_gradient_month);

                weekTxt.setTextColor(getColor(R.color.white));
                perweekPrice.setTextColor(getColor(R.color.white));
                week.setTextColor(getColor(R.color.white));

                yearLyText.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                year.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                yearPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

                perMonthPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                monthlytext.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                month.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

            }
        });

        weekly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                weekly.setSelected(true);
                planChoosen = "WEEKLY";
                monthRB.setChecked(false);
                yearRB.setChecked(false);
                weekRB.setChecked(true);
                produtID = PRODUCT_ID_WEEKLY;
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Weekly");
                weekly.setBackgroundResource(R.drawable.premium_new_gradient);
                yearly.setBackgroundResource(R.drawable.premium_gradient_month);
                monthly.setBackgroundResource(R.drawable.premium_gradient_month);

                weekTxt.setTextColor(getColor(R.color.white));
                perweekPrice.setTextColor(getColor(R.color.white));
                week.setTextColor(getColor(R.color.white));

                yearLyText.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                year.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                yearPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

                perMonthPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                monthlytext.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                month.setTextColor(getColor(R.color.new_premium_dehilight_cloro));


            }
        });

        yearRB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                yearly.setSelected(true);
                planChoosen = "YEARLY";
                produtID = PRODUCT_ID_YEARLY;
                monthRB.setChecked(false);
                yearRB.setChecked(true);
                weekRB.setChecked(false);
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Yearly");
                yearly.setBackgroundResource(R.drawable.premium_new_gradient);
                weekly.setBackgroundResource(R.drawable.premium_gradient_month);
                monthly.setBackgroundResource(R.drawable.premium_gradient_month);

                weekTxt.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                perweekPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                week.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

                yearLyText.setTextColor(getColor(R.color.white));
                year.setTextColor(getColor(R.color.white));
                yearPrice.setTextColor(getColor(R.color.white));

                perMonthPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                monthlytext.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                month.setTextColor(getColor(R.color.new_premium_dehilight_cloro));


            }
        });

        yearly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                yearly.setSelected(true);
                planChoosen = "YEARLY";
                produtID = PRODUCT_ID_YEARLY;
                monthRB.setChecked(false);
                yearRB.setChecked(true);
                weekRB.setChecked(false);
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Yearly");
                yearly.setBackgroundResource(R.drawable.premium_new_gradient);
                weekly.setBackgroundResource(R.drawable.premium_gradient_month);
                monthly.setBackgroundResource(R.drawable.premium_gradient_month);

                weekTxt.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                perweekPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                week.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

                yearLyText.setTextColor(getColor(R.color.white));
                year.setTextColor(getColor(R.color.white));
                yearPrice.setTextColor(getColor(R.color.white));

                perMonthPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                monthlytext.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                month.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

            }
        });

        monthRB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                yearly.setSelected(true);
                planChoosen = "MONTHLY";
                monthRB.setChecked(true);
                yearRB.setChecked(false);
                weekRB.setChecked(false);
                produtID = PRODUCT_ID_MONTHLY;
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Monthly");
                monthly.setBackgroundResource(R.drawable.premium_new_gradient);
                weekly.setBackgroundResource(R.drawable.premium_gradient_month);
                yearly.setBackgroundResource(R.drawable.premium_gradient_month);

                weekTxt.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                perweekPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                week.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

                yearLyText.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                year.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                yearPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

                perMonthPrice.setTextColor(getColor(R.color.white));
                monthlytext.setTextColor(getColor(R.color.white));
                month.setTextColor(getColor(R.color.white));

            }
        });

        monthly.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                yearly.setSelected(true);
                planChoosen = "MONTHLY";
                monthRB.setChecked(true);
                yearRB.setChecked(false);
                weekRB.setChecked(false);
                produtID = PRODUCT_ID_MONTHLY;
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Monthly");
                monthly.setBackgroundResource(R.drawable.premium_new_gradient);
                weekly.setBackgroundResource(R.drawable.premium_gradient_month);
                yearly.setBackgroundResource(R.drawable.premium_gradient_month);

                weekTxt.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                perweekPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                week.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

                yearLyText.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                year.setTextColor(getColor(R.color.new_premium_dehilight_cloro));
                yearPrice.setTextColor(getColor(R.color.new_premium_dehilight_cloro));

                perMonthPrice.setTextColor(getColor(R.color.white));
                monthlytext.setTextColor(getColor(R.color.white));
                month.setTextColor(getColor(R.color.white));

            }
        });

        Restore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Restore.setSelected(true);
                if (billingSubscription != null)
                    billingSubscription.restorePurchases(PremiumScreen.this);
                premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, "Restore");
                boolean isPremium = false;
                sharedPrefer = getSharedPreferences("FaceSwapMagic_Pref", MODE_PRIVATE);
                isPremium = sharedPrefer.getBoolean("GO_PREMIUM", false);
                if (isPremium) {
                    Toast.makeText(PremiumScreen.this, R.string.successfully_restored, Toast.LENGTH_SHORT).show();
                } else {
                    restoreDialog();
                }
            }
        });

        Continue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.setEnabled(false);
                if (produtID != null) {

                    // Get current count
                    SharedPreferences prefsCl = getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
                    int viewCountClick = prefsCl.getInt("iap_button_click_count", 0);

                    // Increment count
                    viewCountClick++;
                    prefsCl.edit().putInt("iap_button_click_count", viewCountClick).apply();


                    if (proFromAction != null) {
                        if (!proFromAction.isEmpty()) {
                            Bundle params = new Bundle();
                            params.putString("source", proFromAction);
                            params.putInt("convert_number", viewCountClick);
                            mFirebaseAnaytics.logEvent(AnalyticsConstants.iap_btn_click, params);
                        } else {
                            Bundle params = new Bundle();
                            params.putInt("convert_number", viewCountClick);
                            mFirebaseAnaytics.logEvent(AnalyticsConstants.iap_btn_click, params);
                        }
                    }

                    initiateBilling(produtID);
                    premiumScreenAnlyticsBundle.putString(FirebaseAnalytics.Param.CONTENT_TYPE, planChoosen + "Clicked");
                } else {
                    Toast.makeText(PremiumScreen.this, R.string.select_any_one_of_the_plan, Toast.LENGTH_SHORT).show();
                }
                v.postDelayed(() -> v.setEnabled(true), 1000); // 1000ms delay
            }
        });

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                close.setSelected(true);
                Intent intent = getIntent();
                String fromTutorialTo = intent.getStringExtra("from");
                if (fromTutorialTo != null) {
                    String resultImageId = intent.getStringExtra("resultImageId");
                    if (fromTutorialTo.equals("MyfirebaseClass")) {
                        Intent intent1 = new Intent(PremiumScreen.this, Result.class);
                        if (resultImageId != null) {
                            intent1.putExtra("resultImageId", resultImageId);
                        } else {
                            intent1.putExtra("resultImageId", "resultImageId");
                        }
                        intent.putExtra("resultImageId", intent.getStringExtra("resultImageId"));
                        startActivity(intent1);
                        finish();
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                    } else if (fromTutorialTo != null && fromTutorialTo.equals("CommonShimmerLay")) {
                        finish();
                        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                    } else {
                        Log.d("PremiumScreen", "Value from Tutorial: " + fromTutorialTo);
                        Intent goHome = new Intent(PremiumScreen.this, HomeActivity.class);
                        goHome.putExtra("from", "Splash");
                        startActivity(goHome);
                        finish();
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }
                } else {
                    onBackPressed();
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                }
            }
        });

    }


    private String convertToAsciiDigits(String input) {
        StringBuilder output = new StringBuilder();
        for (char ch : input.toCharArray()) {
            if (ch >= '۰' && ch <= '۹') {
                output.append((char) (ch - '۰' + '0'));
            } else {
                output.append(ch);
            }
        }
        return output.toString();
    }


    private void showWebView(String url) {
        Intent intent = new Intent(this, PrivacyPolicy.class);
        intent.putExtra("FROM", url);
        startActivity(intent);
    }

    private void restoreDialog() {
        if (isFinishing()) {
            return;
        } else {
            restore = new Dialog(this);
            restore.requestWindowFeature(Window.FEATURE_NO_TITLE);
            restore.setContentView(R.layout.restore_dialog);
            Objects.requireNonNull(restore.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            restore.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            restore.getWindow().setGravity(Gravity.CENTER);
            restore.setCancelable(false);
            final TextView cancel_dialog1 = restore.findViewById(R.id.ok);
            cancel_dialog1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (restore != null && restore.isShowing()) {
                        restore.dismiss();
                    }
                }
            });
        }
        restore.show();
    }

    private void initiateBilling(String sub_Product_Id) {
        if (billingSubscription != null || proFromAction == null) {
            if (billingSubscription != null) {
                billingSubscription.getBillingConnection(PremiumScreen.this, sub_Product_Id, proFromAction);
            }
        }
    }

    private void setSlideInAnimation(View view) {
        Animation animation = new TranslateAnimation(
                Animation.RELATIVE_TO_PARENT, -0.6f, // Start point (from left)
                Animation.RELATIVE_TO_PARENT, 0.0f,  // End point (to original position)
                Animation.RELATIVE_TO_PARENT, 0.0f,  // No vertical translation
                Animation.RELATIVE_TO_PARENT, 0.0f
        );
        animation.setDuration(500); // Animation duration in milliseconds
        view.startAnimation(animation);
    }


    @Override
    protected void onResume() {
        if (billingSubscription != null) {
            billingSubscription.onResume();
            Log.d("billingSubscriptionABC", "onResume: 1");
        }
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


    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.onAttach(base));
    }

    @Override
    public void onBackPressed() {

        Intent intent = getIntent();
        String value = intent.getStringExtra("from");
        String resultImageId = intent.getStringExtra("resultImageId");
        Log.d("PremiumScreenValue", "surendra: " + value);
        if (value != null) {
            if (value.equals("MyfirebaseClass")) {
                Log.d("surendraVAlues", "4");
                Intent intent1 = new Intent(this, Result.class);
                if (resultImageId != null) {
                    intent1.putExtra("resultImageId", resultImageId);
                } else {
                    intent1.putExtra("resultImageId", "resultImageId");
                }
                startActivity(intent1);
                finish();
                Log.d("onCalls", "onBackPressed: 1");
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            } else if (value != null && value.equals("CommonShimmerLay")) {
                finish();
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            }
        } else if (CommonMethods.getInstance() != null && CommonMethods.getInstance().defaultLanguageClicked()) {
            Intent goHome = new Intent(PremiumScreen.this, HomeActivity.class);
            startActivity(goHome);
            Log.d("surendraVAlues", "a");
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        } else {
            String fromTutorialTo = intent.getStringExtra("fromTutorialTo");
            if (fromTutorialTo != null) {
                Log.d("surendraVAlues", "c");
                Intent goHome = new Intent(PremiumScreen.this, HomeActivity.class);
                goHome.putExtra("from", "Splash");
                startActivity(goHome);
                finish();

            } else {
                Log.d("surendraVAlues", "d");
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }

        }
    }



    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

}