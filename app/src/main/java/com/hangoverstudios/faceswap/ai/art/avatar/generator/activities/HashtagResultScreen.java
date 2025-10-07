package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import static android.content.ContentValues.TAG;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.DataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.Localize;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.LoadingDataDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.serach.SearchAdapter;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class HashtagResultScreen extends AppCompatActivity {


    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private String BASE_URL;
    private RecyclerView recycler_view;
    private TextView headCsm;
    String non_exsting_cat = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hashtag_result_screen);

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getTemplateAPI() != null) {
            BASE_URL = RemoteValues.getRemoteValues().getTemplateAPI();
        }

        recycler_view = findViewById(R.id.recycler_view);
        headCsm = findViewById(R.id.headCsm);

        findViewById(R.id.backSearch).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        Intent intent = getIntent();
        String selectedTag = null;

        if (intent != null && intent.hasExtra("selected_tag")) {
            selectedTag = intent.getStringExtra("selected_tag");
        }

        if (intent != null && intent.hasExtra("non_exsting_cat")) {
            non_exsting_cat = intent.getStringExtra("non_exsting_cat");
        }

        if (selectedTag != null && !selectedTag.trim().isEmpty()) {
            if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
                fetchImagesByTag(selectedTag);
            } else {
                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getUserSelectedTabEnglishName() != null) {
                    updateWithoutAPI(CommonMethods.getInstance().getUserSelectedTabEnglishName());
                }
            }
            headCsm.setText("#" + selectedTag);
            Log.d("HashtagResult", "Received tag: " + selectedTag);
        } else {
            Log.e("HashtagResult", "No valid tag received.");
            Toast.makeText(this, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();
            finish();
        }

        setStatusBarBackground();

    }


    private void fetchImagesByTag(String tag) {
        if (BASE_URL != null) {
            if (non_exsting_cat!=null && !non_exsting_cat.isEmpty() && non_exsting_cat.equals("yes")) {
                Log.d("TagPassedToAct", "dialog: " );
            }else{
                LoadingDataDialog.getInstance().showDialog(HashtagResultScreen.this, HashtagResultScreen.this);
            }
            String countryCode = "";
            String skinTone = "";
            String langCode = "";

            String localizedLangugageCode = Localize.getLanguage(HashtagResultScreen.this);

            if (localizedLangugageCode != null) {
                if (!localizedLangugageCode.equals("")) {
                    langCode = localizedLangugageCode;
                } else {
                    langCode = "en";
                }
            } else {
                langCode = "";
            }
            if (RemoteValues.getRemoteValues() != null) {
                if (RemoteValues.getRemoteValues().getUserCountry() != null) {
                    countryCode = RemoteValues.getRemoteValues().getUserCountry();
                }
                if (RemoteValues.getRemoteValues().getSkintone() != null) {
                    skinTone = RemoteValues.getRemoteValues().getSkintone();
                }
            } else {
                return;
            }

            String finalCountryCode = countryCode;
            String finalSkinTone = skinTone;
            String finalLangCode = langCode;
            executorService.submit(() -> {
                String newCat = CommonMethods.getInstance().getSelectedCatNameForImage();
                if (newCat.equals("all")) {
                    newCat = "All";
                }
                OkHttpClient client = new OkHttpClient();

                JSONObject postData = new JSONObject();
                try {
                    postData.put("app_id", RemoteValues.getRemoteValues().getTempAPIAppId());
                    postData.put("category", newCat);
                    postData.put("tag", "");
                    postData.put("country", finalCountryCode);
                    if (finalCountryCode.equals("default")) {
                        postData.put("skintone", finalSkinTone);
                    } else {
                        postData.put("skintone", "");
                    }
                    postData.put("pagesizestart", 0);
                    postData.put("pagesizeend", 2000);
                    if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getUserSelectedTabEnglishName() != null) {
                        postData.put("searchItem", CommonMethods.getInstance().getUserSelectedTabEnglishName().replace("#", ""));
                    } else {
                        postData.put("searchItem", tag.replace("#", ""));
                    }
                    postData.put("language", finalLangCode);
                } catch (JSONException e) {
                    e.printStackTrace();
                    return;
                }


                RequestBody requestBody = RequestBody.create(postData.toString(), MediaType.get("application/json; charset=utf-8"));


                if (CommonMethods.getInstance() != null && RemoteValues.getRemoteValues() != null) {
                    if (RemoteValues.getRemoteValues().getTempAPIAppId() != null && CommonMethods.getInstance().getTokenGenerated() != null) {
                        Request request = new Request.Builder().url(BASE_URL).post(requestBody).addHeader("app_id", RemoteValues.getRemoteValues().getTempAPIAppId()).addHeader("x-firebase-appcheck", CommonMethods.getInstance().getTokenGenerated()).addHeader("Content-Type", "application/json").build();


                        try {
                            StringBuilder httpRequest = new StringBuilder();

                            // Request line
                            httpRequest.append(request.method()).append(" ").append(request.url()).append(" HTTP/1.1\n");

                            // Headers
                            Headers headers = request.headers();
                            for (int i = 0; i < headers.size(); i++) {
                                httpRequest.append(headers.name(i)).append(": ").append(headers.value(i)).append("\n");
                            }

                            // Body
                            if (request.body() != null) {
                                okio.Buffer buffer = new okio.Buffer();
                                request.body().writeTo(buffer);
                                String bodyContent = buffer.readUtf8();
                                httpRequest.append("\n").append(bodyContent);
                            }

                            Log.d("HastagAPICHECK", "HTTP Request:\n" + httpRequest.toString());
                            Log.d("hastagValues", "HTTP Request:\n" + CommonMethods.getInstance().getUserSelectedTabEnglishName());
                        } catch (IOException e) {
                            Log.e(TAG, "Error printing request", e);
                        }




                        Log.d("request", "fetchImagesByTag: " + request.toString());
                        try (Response response = client.newCall(request).execute()) {
                            if (response.isSuccessful() && response.body() != null) {
                                handleSuccess(HashtagResultScreen.this, response.body().string());
                            } else {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    if (non_exsting_cat!=null && !non_exsting_cat.isEmpty() && non_exsting_cat.equals("yes")){
                                        Toast.makeText(HashtagResultScreen.this,
                                                "Thanks! The " +tag+ " will be added soon.", Toast.LENGTH_SHORT).show();
                                    }else{
                                        Toast.makeText(HashtagResultScreen.this, "No Data Found...", Toast.LENGTH_SHORT).show();
                                    }
                                    LoadingDataDialog.getInstance().dismissDialog();

                                    finish();
                                    overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                                });

                            }
                        } catch (IOException e) {
                            new Handler(Looper.getMainLooper()).post(() -> {
                                Log.d("TagPassedToAct", "errorrrr: ");
                                LoadingDataDialog.getInstance().dismissDialog();
                                System.out.println(e + "");
                            });

                        }
                    } else {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            LoadingDataDialog.getInstance().dismissDialog();
                        });
                    }
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        LoadingDataDialog.getInstance().dismissDialog();
                    });
                }
            });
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

    /*private void handleSuccess(Context context, String response) {

        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                JSONObject result = new JSONObject(response);
                if (result.has("success")) {
                    if (result.getString("success").equals("true")) {
                        JSONArray arrayResult = result.getJSONArray("result");
                        JSONObject menObject = arrayResult.getJSONObject(0);
                        updateData(menObject);
                    } else {
                        new Handler(Looper.getMainLooper()).post(() -> {
                            LoadingDataDialog.getInstance().dismissDialog();
                        });
//                        customToast();
                    }
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        });
    }*/


    private void handleSuccess(Context context, String response) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            try {
                JSONObject result = new JSONObject(response);
                if (result.has("success")) {
                    if (result.getString("success").equals("true")) {
                        JSONArray arrayResult = result.getJSONArray("result");
                        JSONObject menObject = arrayResult.getJSONObject(0);
                        updateData(menObject);
                    } else {
                        LoadingDataDialog.getInstance().dismissDialog();
                    }
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private void updateData(JSONObject menObject) {
        if (menObject != null) {
            if (CommonMethods.getInstance() != null) {
                GridLayoutManager gridLayout = new GridLayoutManager(HashtagResultScreen.this, 2);
                recycler_view.setLayoutManager(gridLayout);
                ArrayList<DataModel> imageList = new ArrayList<>();
                String dataValue = menObject.toString();
                if (!CommonMethods.getInstance().getAllCategoriesData(dataValue).isEmpty()) {
                    imageList.addAll(CommonMethods.getInstance().getAllCategoriesData(dataValue));
                    if (imageList != null && !imageList.isEmpty()) {
                        recycler_view.setNestedScrollingEnabled(true);
                        SearchAdapter adapter = new SearchAdapter(HashtagResultScreen.this, imageList);
                        recycler_view.setAdapter(adapter);
                        LoadingDataDialog.getInstance().dismissDialog();
                    } else {
                        Log.d("Debug", "imageList is null or empty after API call");
                    }
                }
            }

        }
    }

    private void updateWithoutAPI(String catObj) {
        if (catObj != null) {
            if (CommonMethods.getInstance() != null) {
                String jsonData = "";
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

                GridLayoutManager gridLayout = new GridLayoutManager(HashtagResultScreen.this, 2);
                recycler_view.setLayoutManager(gridLayout);
                if (jsonData!=null && catObj!=null  &&  CommonMethods.getInstance().getTheDataViaCategoryWise(jsonData, catObj)!=null){
                ArrayList<DataModel> imageList = new ArrayList<>(CommonMethods.getInstance().getTheDataViaCategoryWise(jsonData, catObj));
                if (imageList != null && !imageList.isEmpty()) {
                    recycler_view.setNestedScrollingEnabled(true);
                    CommonMethods.getInstance().setSearchDataModels(imageList);
                    SearchAdapter adapter = new SearchAdapter(HashtagResultScreen.this, imageList);
                    recycler_view.setAdapter(adapter);
                    LoadingDataDialog.getInstance().dismissDialog();
                } else {
                    Log.d("Debug", "imageList is null or empty after API call");
                }
                }
            }

        }
    }

}