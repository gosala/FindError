package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.util.Log;

import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Splash;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.Localize;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.serach.TagItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.Headers;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class TempApiRequestTask {

    private static final String TAG = "ApiRequestTask";
    private static String BASE_URL = null;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final FirebaseRemoteConfig firebaseRemoteConfig;

    private String category;

    public TempApiRequestTask() {
        firebaseRemoteConfig = FirebaseRemoteConfig.getInstance();
        FirebaseRemoteConfigSettings configSettings = new FirebaseRemoteConfigSettings.Builder().setMinimumFetchIntervalInSeconds(43200) // 12 hours
                .build();
        firebaseRemoteConfig.setConfigSettingsAsync(configSettings);
        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getTemplateAPI() != null) {
            BASE_URL = RemoteValues.getRemoteValues().getTemplateAPI();
        }
    }

    /**
     * Starts the API request with the given parameters.
     *
     * @param context  The application context.
     * @param appID    The application ID.
     * @param appCheck The Firebase App Check token.
     * @param cat      The category for the API request.
     * @param country  The country code for the API request.
     * @param callback The callback to handle success or error responses.
     * @param subCat   The sub-category for the API request (optional).
     */

    public void startApiRequest(Context context, String appID, String appCheck, String cat, String country, Callback callback, String subCat, int endPageCount) {

        if (callback == null) {
            Log.e(TAG, "Callback cannot be null");
            return;
        }

        if (RemoteValues.getRemoteValues() != null) {
            if (RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount() != -1 && RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount() > 0) {
                int startPage = 0;
                int endPage = endPageCount + RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount();
                if (CommonMethods.getInstance() != null) {
                    if (CommonMethods.getInstance().getPaginationCount() != null) {
                        startPage = Integer.parseInt(CommonMethods.getInstance().getPaginationCount()) + 1;
                        endPage = Integer.parseInt(CommonMethods.getInstance().getPaginationCount()) + RemoteValues.getRemoteValues().getOnLaunchAPITemplateCount();
                    }
                }

                String countryCode = country;
                String skinTone = "";
                String subCategory = "";
                String langCode = "";

                if (subCat != null && !subCat.isEmpty()) {
                    subCategory = subCat;
                }
                String localizedLangugageCode = Localize.getLanguage(context);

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
//                        countryCode = RemoteValues.getRemoteValues().getUserCountry();
                    }
                    if (RemoteValues.getRemoteValues().getSkintone() != null) {
                        skinTone = RemoteValues.getRemoteValues().getSkintone();
                    }
                }

                int finalStartPage = startPage;
                int finalEndPage = endPage;
                String finalCountryCode = countryCode;
                String finalSkinTone = skinTone;
                String finalSubCategory = subCategory;
                String finalLangCode = langCode;

                executorService.submit(() -> {
                    Log.d(TAG, "Starting API request...");
                    this.category = cat;
                    String newCat = this.category;
                    OkHttpClient client = new OkHttpClient();

                    JSONObject postData = new JSONObject();
                    try {
                        postData.put("app_id", appID);
                        postData.put("category", newCat);
                        postData.put("tag", finalSubCategory);
                        postData.put("country", finalCountryCode);
                        postData.put("pagesizestart", finalStartPage);
                        if (cat != null && cat.equals("all")) {
                            postData.put("pagesizeend", finalEndPage);
                        } else {
                            postData.put("pagesizeend", 4000);
                        }
                        if (finalCountryCode.equals("default")) {
                            postData.put("skintone", finalSkinTone);
                        } else {
                            postData.put("skintone", "");
                        }
                        postData.put("searchItem", "");
                        postData.put("language", finalLangCode);
                    } catch (JSONException e) {
                        e.printStackTrace();
                        callback.onAllError("JSON error: " + e.getMessage());
                        return;
                    }


                    // Convert JSON to RequestBody
                    RequestBody requestBody = RequestBody.create(postData.toString(),
                            MediaType.get("application/json; charset=utf-8"));

                    // Create the request
                    Request request = new Request.Builder()
                            .url(BASE_URL)
                            .post(requestBody)
                            .addHeader("app_id", appID)
                            .addHeader("x-firebase-appcheck", appCheck)
                            .addHeader("Content-Type", "application/json")
                            .build();

                    // Print the request in HTTP format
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

                        Log.d("APICHECK", "HTTP Request:\n" + httpRequest.toString());
                    } catch (IOException e) {
                        Log.e(TAG, "Error printing request", e);
                    }


                    if (cat != null) {
                    }

                    try (Response response = client.newCall(request).execute()) {
                        if (response.isSuccessful() && response.body() != null) {

                            handleSuccess(context, callback, response.body().string());

                            Log.d("APICHECK", "HTTP Response:\n" + response.body().string());


                            if (cat != null) {
                            }
                            Log.d(TAG, "Response successful" + response.body().string());

                        } else {


                            assert response.body() != null;
                            Log.d(TAG, "APIrequestcccc" + response.toString());


                            if (cat != null) {
                            }
                            Log.d("dataLoded", "handleError");
                            handleError("Unexpected response: " + response, callback, context);
                        }
                    } catch (IOException e) {
                        if (cat != null) {
                        }
                        Log.d("dataLoded", "handleError1");
                        handleError("Error: " + e.getMessage(), callback, context);

                    }
                });
            }
        }
    }

    /**
     * here we have to make change.
     * we have to have one api call and that will return all 5 cat as response.
     * bcz
     * if 40k user came to app and clicked again and again on same filter
     * <p>
     * if he click same filter 3 times then
     * <p>
     * 40x3=1,20,000 api calls. for a single filter category
     * <p>
     * for this we need one api call for all 5 category.
     * with this approach we will save api call and user attention also.
     */


    private void handleSuccess(Context context, Callback callback, String response) {

        try {
            JSONObject result = new JSONObject(response);
            JSONArray arrayResult = result.getJSONArray("result");
            JSONObject menObject = arrayResult.getJSONObject(0);


            if (result.has("tags")) {
                JSONArray tagResult = result.getJSONArray("tags");
                if (tagResult != null) {
                    if (tagResult.length() > 0) {
                        List<String> dynamicTags = new ArrayList<>();
                        for (int i = 0; i < tagResult.length(); i++) {
                            dynamicTags.add(tagResult.getString(i));
                        }
                        if (CommonMethods.getInstance() != null) {
                            CommonMethods.getInstance().setEntags(dynamicTags);
                        }

                    }
                }
            }


            if (result.has("enhashtags")) {
                JSONArray englishTags = result.getJSONArray("enhashtags");

                if (englishTags != null) {
                    if (englishTags.length() > 0) {
                        List<String> dynamicTags = new ArrayList<>();
                        for (int i = 0; i < englishTags.length(); i++) {
                            dynamicTags.add(englishTags.getString(i));
                        }
                        if (CommonMethods.getInstance() != null) {
                            CommonMethods.getInstance().setEnglishTags(dynamicTags);
                        }
                    }
                }
            }
            if (CommonMethods.getInstance() != null && CommonMethods.getInstance().getEnglishTags() != null && CommonMethods.getInstance().getEntags() != null) {
                List<String> englishTags = CommonMethods.getInstance().getEnglishTags();  // ["PopArt", "VibrantArt", ...]
                List<String> localizedTags = CommonMethods.getInstance().getEntags();      // ["पॉप आर्ट", "वाइब्रेंट आर्ट", ...]
                List<TagItem> tagItems = new ArrayList<>();
                int size = Math.min(englishTags.size(), localizedTags.size()); // avoid index crash
                for (int i = 0; i < size; i++) {
                    tagItems.add(new TagItem(localizedTags.get(i), englishTags.get(i)));
                }
                CommonMethods.getInstance().setTagItemForHashtags(tagItems);
            }


            if (category.equals("all")) {
                callback.onAllSuccess(menObject.toString());
            } else if (category.equals("men")) {
                callback.onMenSuccess(menObject.toString());
            } else if (category.equals("women")) {
                callback.onmWomenSuccess(menObject.toString());
            } else if (category.equals("girl")) {
                callback.onmGirlSuccess(menObject.toString());
            } else if (category.equals("boy")) {
                callback.onmBoySuccess(menObject.toString());
            } else if (category.equals("couple")) {
                callback.coupleSuccess(menObject.toString());
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private String readRawResource(Context context, int resourceId) {
        try (InputStream inputStream = context.getResources().openRawResource(resourceId)) {
            byte[] buffer = new byte[inputStream.available()];
            inputStream.read(buffer);
            return new String(buffer);
        } catch (IOException e) {
            Log.e(TAG, "Error reading raw resource", e);
            return "";
        }
    }

    private void handleError(String errorMsg, Callback callback, Context context) {
        fetchRemoteConfigValues(remoteConfigValues -> {
            if (remoteConfigValues != null) {
                callback.onAllError(remoteConfigValues.get("allvideojson"));
                callback.onMenError(remoteConfigValues.get("menjson"));
                callback.onWomenError(remoteConfigValues.get("womenjson"));
                callback.onBoyError(remoteConfigValues.get("boyjson"));
                callback.onGirlError(remoteConfigValues.get("girljson"));
                callback.onCoupleError(remoteConfigValues.get("couplejson"));
            } else {
                handleFetchFailure(errorMsg, callback);
            }
        });
    }

    private void fetchRemoteConfigValues(CallbackWithValues callback) {
        firebaseRemoteConfig.fetchAndActivate().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                callback.onSuccess(getRemoteConfigValues());

            } else {
                Log.e(TAG, "Failed to fetch remote config values.");
                callback.onSuccess(null);
            }
        });
    }

    private Map<String, String> getRemoteConfigValues() {
        Map<String, String> values = new HashMap<>();
        values.put("allvideojson", firebaseRemoteConfig.getString("allvideojson"));
        values.put("menjson", firebaseRemoteConfig.getString("menjson"));
        values.put("womenjson", firebaseRemoteConfig.getString("womenjson"));
        values.put("boyjson", firebaseRemoteConfig.getString("boyjson"));
        values.put("girljson", firebaseRemoteConfig.getString("girljson"));
        values.put("couplejson", firebaseRemoteConfig.getString("couplejson"));
        return values;
    }

    private void handleFetchFailure(String errorMsg, Callback callback) {
        callback.onAllError(errorMsg);
        callback.onMenError(errorMsg);
        callback.onWomenError(errorMsg);
        callback.onBoyError(errorMsg);
        callback.onGirlError(errorMsg);
    }

    @FunctionalInterface
    private interface CallbackMethod {
        void call(String data);
    }

    @FunctionalInterface
    private interface CallbackWithValues {
        void onSuccess(Map<String, String> values);
    }


    public interface Callback {
        void onAllSuccess(String result);

        void onMenSuccess(String result);

        void onmWomenSuccess(String result);

        void onmBoySuccess(String result);

        void onmGirlSuccess(String result);

        void coupleSuccess(String result);

        void onCoupleError(String errorMessage);

        void onAllError(String errorMessage);

        void onMenError(String errorMessage);

        void onWomenError(String errorMessage);

        void onBoyError(String errorMessage);

        void onGirlError(String errorMessage);
    }
}
