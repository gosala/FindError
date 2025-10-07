package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackfragment;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackadapter.FacePackHomeAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackmodel.FacePackDataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.language.Localize;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.LoadingDataDialog;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.RemoteValues;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class FacePackHomeFragment extends Fragment {

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private RecyclerView facePackRecyclerview;
    private FacePackHomeAdapter adapter;

    public FacePackHomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_face_pack_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        if (CommonMethods.getInstance() != null) {
            CommonMethods.getInstance().setVideoSwap(false);
        }

        facePackRecyclerview = view.findViewById(R.id.facePackRecyclerview);
        GridLayoutManager layoutManager = new GridLayoutManager(requireActivity(), 2);
        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                if (adapter.getItemViewType(position) == FacePackHomeAdapter.VIEW_TYPE_SPECIAL) {
                    return 2;
                } else {
                    return 1;
                }
            }
        });
        facePackRecyclerview.setLayoutManager(layoutManager);

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().isEnableTempleteFromAPI()) {
            fetchPacks();

        } else {
            List<FacePackDataModel> facePackDataList = fetchData();
            // Check if data list is not null and has items
            if (facePackDataList != null && !facePackDataList.isEmpty()) {
                adapter = new FacePackHomeAdapter(requireContext(), facePackDataList);
                facePackRecyclerview.setAdapter(adapter);
            } else {
                // Handle empty or null data scenario
                // For example, show a message or a placeholder view
            }
        }
    }

    private void fetchPacks() {

        LoadingDataDialog.getInstance().showDialog(getActivity(), getActivity());



        executorService.submit(() -> {
            String url = "http://216.48.181.186:3102/templates/getpacksformobile/:country";
            OkHttpClient client = new OkHttpClient();

            Request request = new Request.Builder().url(url).get().addHeader("app_id", RemoteValues.getRemoteValues().getTempAPIAppId()).addHeader("x-firebase-appcheck", CommonMethods.getInstance().getTokenGenerated()).addHeader("Content-Type", "application/json").build();

            try (Response response = client.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    if (CommonMethods.getInstance() != null) {
                        if (CommonMethods.getInstance().getPaginationCount() != null) {
                            CommonMethods.getInstance().setPaginationCount(String.valueOf(Integer.parseInt(CommonMethods.getInstance().getPaginationCount()) + 20));
                        }
                    }
                    handleSuccess(response.body().string());
                } else {

                    LoadingDataDialog.getInstance().dismissDialog();

                    customToast();
                }
            } catch (IOException e) {
                LoadingDataDialog.getInstance().dismissDialog();

            }
        });

    }


   /* private void handleSuccess(Context context, String response) {

        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                JSONObject result = new JSONObject(response);
                if (result.has("success")) {
                    if (result.getString("success").equals("true")) {
                        updateData(result);
                    } else {
                        LoadingDataDialog.getInstance().dismissDialog();
                        customToast();
                    }
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        });
    }*/

    private void handleSuccess(String response) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (!isAdded() || getActivity() == null) return; // Prevent crash if detached

            try {
                JSONObject result = new JSONObject(response);
                if (result.has("success") && result.getString("success").equals("true")) {
                    updateData(result);
                } else {
                    LoadingDataDialog.getInstance().dismissDialog();
                    customToast();
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        });
    }


   /* private void updateData(JSONObject result) {
        List<FacePackDataModel> facePackDataList = new ArrayList<>();

        if (result != null) {

            try {
                JSONObject packsObject = result.getJSONObject("data");

                Iterator<String> keys = packsObject.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    JSONObject packObject = packsObject.getJSONObject(key);

                    String localizedLangugageCode = Localize.getLanguage(requireActivity());
                    String categoryNameEn = packObject.getJSONObject("packNameLoc").getString(localizedLangugageCode);
                    String packDesc = packObject.getJSONObject("packDesc").getString(localizedLangugageCode);
                    String thumbImage = packObject.getJSONObject("packAssets").getString("thumbImage");
                    String packInfoImage = packObject.getJSONObject("packAssets").getString("packInfoImage");
                    String dialogPurchaseImage = packObject.getJSONObject("packAssets").getString("dialogPurchaseImage");
                    String freePackUpto = packObject.getJSONObject("otherDetails").getString("freePackUpto");
                    String totalItemCount = packObject.getJSONObject("otherDetails").getString("totalItemCount");
                    String subscriptionKey = packObject.getJSONObject("otherDetails").getString("subscriptionKey");
                    facePackDataList.add(new FacePackDataModel(categoryNameEn, packDesc, thumbImage, dialogPurchaseImage, packInfoImage, freePackUpto, totalItemCount, subscriptionKey));
                }
                if (facePackDataList != null && !facePackDataList.isEmpty()) {
                    adapter = new FacePackHomeAdapter(requireContext(), facePackDataList);
                    facePackRecyclerview.setAdapter(adapter);
                    LoadingDataDialog.getInstance().dismissDialog();
                }

            } catch (JSONException e) {
                Log.d("whileFechingIssue", "fetchData: " + e.getMessage());
                e.printStackTrace();

            }
        }
    }*/


    private void updateData(JSONObject result) {
        if (!isAdded() || getContext() == null) return; // Ensure fragment is attached

        List<FacePackDataModel> facePackDataList = new ArrayList<>();

        if (result != null) {
            try {
                JSONObject packsObject = result.getJSONObject("data");
                Iterator<String> keys = packsObject.keys();

                while (keys.hasNext()) {
                    String key = keys.next();
                    JSONObject packObject = packsObject.getJSONObject(key);

                    String localizedLangugageCode = Localize.getLanguage(requireActivity());
                    String categoryNameEn = packObject.getJSONObject("packNameLoc").getString(localizedLangugageCode);
                    String packDesc = packObject.getJSONObject("packDesc").getString(localizedLangugageCode);
                    String thumbImage = packObject.getJSONObject("packAssets").getString("thumbImage");
                    String packInfoImage = packObject.getJSONObject("packAssets").getString("packInfoImage");
                    String dialogPurchaseImage = packObject.getJSONObject("packAssets").getString("dialogPurchaseImage");
                    String freePackUpto = packObject.getJSONObject("otherDetails").getString("freePackUpto");
                    String totalItemCount = packObject.getJSONObject("otherDetails").getString("totalItemCount");
                    String subscriptionKey = packObject.getJSONObject("otherDetails").getString("subscriptionKey");

                    facePackDataList.add(new FacePackDataModel(categoryNameEn, packDesc, thumbImage, dialogPurchaseImage, packInfoImage, freePackUpto, totalItemCount, subscriptionKey));
                }

                if (!facePackDataList.isEmpty()) {
                    adapter = new FacePackHomeAdapter(requireContext(), facePackDataList);
                    facePackRecyclerview.setAdapter(adapter);
                    LoadingDataDialog.getInstance().dismissDialog();
                }

            } catch (JSONException e) {
                Log.d("whileFechingIssue", "fetchData: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }


    private void customToast() {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.custom_toast, null);
        TextView text = layout.findViewById(R.id.toast_text);
        text.setText("No Data Found");
        // Create and show the Toast
        Toast toast = new Toast(getContext());
        toast.setDuration(Toast.LENGTH_LONG); // or Toast.LENGTH_SHORT
        toast.setView(layout); // Set the custom layout to the Toast
        toast.show();

    }

    private List<FacePackDataModel> fetchData() {
        List<FacePackDataModel> facePackDataList = new ArrayList<>();

        if (RemoteValues.getRemoteValues() != null && RemoteValues.getRemoteValues().getFacePackJson() != null) {
            String jsonString = RemoteValues.getRemoteValues().getFacePackJson();

            try {
                JSONObject jsonObject = new JSONObject(jsonString);
                JSONObject packsObject = jsonObject.getJSONObject("packs");

                Iterator<String> keys = packsObject.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    JSONObject packObject = packsObject.getJSONObject(key);

                    String localizedLangugageCode = Localize.getLanguage(requireActivity());
                    String categoryNameEn = packObject.getJSONObject("packNameLoc").getString(localizedLangugageCode);
                    String packDesc = packObject.getJSONObject("packDesc").getString(localizedLangugageCode);
                    String thumbImage = packObject.getJSONObject("packAssestes").getString("thumbImage");
                    String packInfoImage = packObject.getJSONObject("packAssestes").getString("packInfoImage");
                    String dialogPurchaseImage = packObject.getJSONObject("packAssestes").getString("dialogPurchaseImage");
                    String freePackUpto = packObject.getJSONObject("otherDetails").getString("freePackUpto");
                    String totalItemCount = packObject.getJSONObject("otherDetails").getString("totalItemCount");
                    String subscriptionKey = packObject.getJSONObject("otherDetails").getString("subscriptionKey");

                    System.out.println("dialogImageUrlPurchase   :::: " + dialogPurchaseImage);
                    facePackDataList.add(new FacePackDataModel(categoryNameEn, packDesc, thumbImage, dialogPurchaseImage, packInfoImage, freePackUpto, totalItemCount, subscriptionKey));
                }

            } catch (JSONException e) {
                Log.d("whileFechingIssue", "fetchData: " + e.getMessage());
                e.printStackTrace();

            }
        }
        return facePackDataList;
    }

    @Override
    public void onStart() {
        super.onStart();
        // This method is called once the fragment is visible.
        // Perform operations that should start when the fragment is visible.
    }

    @Override
    public void onResume() {
        super.onResume();

        // Resume any ongoing operations or refresh data here.
    }

    @Override
    public void onPause() {
        super.onPause();
        // Pause operations that can be safely paused when the fragment loses focus.
    }

    @Override
    public void onStop() {
        super.onStop();
        // Stop operations that should not continue when the fragment is not visible.
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up resources related to the view hierarchy.
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Clean up any resources when the fragment is being destroyed.
    }

    @Override
    public void onDetach() {
        super.onDetach();
        // This method is called when the fragment is no longer attached to its activity.
    }
}
