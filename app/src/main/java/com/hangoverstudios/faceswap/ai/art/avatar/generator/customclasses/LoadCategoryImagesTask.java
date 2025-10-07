package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Save;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.data.DataModel;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters.InnerAdapter;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Created by Rohith on 2025-04-09.
 * <p>
 * <p>
 * Why we have changed:
 * - Improved performance by removing unnecessary AsyncTask.
 * - Ensured smooth UI updates with background threading.
 * - Minimized code complexity using ExecutorService.
 * <p>
 * What we have changed:
 * - Replaced AsyncTask with ExecutorService for better thread management.
 * - Optimized RecyclerView setup for efficient image loading.
 * - Ensured null checks and ANR safety.
 * <p>
 * Optimized category image loader using ExecutorService.
 * This class handles the loading and displaying of category images in a RecyclerView.
 * It uses background threading for heavy operations and ensures UI updates are safe.
 */

public class LoadCategoryImagesTask {
    private static final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final WeakReference<Context> contextRef;
    private RecyclerView innerRec;
    private List<String> categoryList, localName;
    private int position;

    private LoadCategoryImagesTask(Context context) {
        this.contextRef = new WeakReference<>(context);
    }

    public static LoadCategoryImagesTask getInstance(Context context) {
        return new LoadCategoryImagesTask(context);
    }

    public void setParameters(List<String> categoryList, List<String> localName, RecyclerView innerRec, int position) {
        this.categoryList = categoryList;
        this.localName = localName;
        this.innerRec = innerRec;
        this.position = position;
    }

    public void execute() {
        if (categoryList == null || localName == null || position < 0 || position >= categoryList.size()) {
            Log.e("LoadCategoryImagesTask", "Invalid input parameters.");
            return;
        }

        executorService.execute(() -> {
            ArrayList<DataModel> categoryImages = loadCategoryImages(categoryList.get(position));

            new Handler(Looper.getMainLooper()).post(() -> updateRecyclerView(categoryImages));
        });
    }

    public ArrayList<DataModel> loadCategoryImages(String category) {
        CommonMethods commonMethods = CommonMethods.getInstance();
        if (commonMethods == null) return new ArrayList<>();
        return switch (commonMethods.getSelectedCatNameForImage()) {
            case "men" -> commonMethods.getFrameDataModels(commonMethods.getMenFrames(), category);
            case "women" -> commonMethods.getFrameDataModels(commonMethods.getWomenFrames(), category);
            case "girl" -> commonMethods.getFrameDataModels(commonMethods.getGirlsFrames(), category);
            case "boy" -> commonMethods.getFrameDataModels(commonMethods.getBoyFrames(), category);
            case "couple" -> commonMethods.getFrameDataModels(commonMethods.getCoupleJson(), category);
            default -> commonMethods.getFrameDataModels(commonMethods.getAllFrames(), category);
        };
    }

    private void updateRecyclerView(ArrayList<DataModel> categoryImages) {
        Context context = contextRef.get();
        if (context == null || innerRec == null || categoryImages.isEmpty()) return;

        innerRec.setItemViewCacheSize(15);
        innerRec.setDrawingCacheEnabled(true);
        innerRec.setDrawingCacheQuality(RecyclerView.DRAWING_CACHE_QUALITY_HIGH);
        innerRec.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false));
        try {
            InnerAdapter innerAdapter = new InnerAdapter(context, categoryImages, categoryList.get(position), localName.get(position));
            innerRec.setAdapter(innerAdapter);
        } catch (Exception e) {
            Log.e("LoadCategoryImagesTask", "Error updating RecyclerView: ", e);
        }
    }
}

