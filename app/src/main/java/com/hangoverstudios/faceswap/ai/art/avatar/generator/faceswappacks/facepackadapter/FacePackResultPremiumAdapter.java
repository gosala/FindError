package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackadapter;

import android.app.Activity;
import android.app.ActivityOptions;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.transition.Transition;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswappacks.facepackactivity.FacePackIndividualResultImage;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;


public class FacePackResultPremiumAdapter extends RecyclerView.Adapter<FacePackResultPremiumAdapter.FacePackResultViewHolder> {

    private final Context context;
    Activity activity;
    private ArrayList<String> imageList = new ArrayList<>();


    public FacePackResultPremiumAdapter(Context context) {
        this.context = context;


    }

    public FacePackResultPremiumAdapter(Activity activity, Context context, ArrayList<String> imageList) {
        this.context = context;
        this.imageList = imageList;
        this.activity = activity;
    }

    @NonNull
    @Override
    public FacePackResultPremiumAdapter.FacePackResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.face_pack_result_rec_item, parent, false);
        return new FacePackResultPremiumAdapter.FacePackResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FacePackResultPremiumAdapter.FacePackResultViewHolder holder, int position) {
        if (position < 0 || position >= imageList.size()) {
            Log.e("FacePackResultAdapter", "Invalid position: " + position);
            return;
        }


        String imageUrl = imageList.get(position);

        Log.d("imageList", "in Adapter" + imageList);

        Glide.with(context).load(imageUrl).into(holder.thumb_image_view_result_rc);
        holder.bottomRewardAdLay.setVisibility(View.GONE);
        holder.purchasePackContetn.setVisibility(View.GONE);
        holder.not_gen_images_pro.setVisibility(View.GONE);
        holder.bottomRewardAdLay.setVisibility(View.GONE);


        holder.facePackCardLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ActivityOptions options = ActivityOptions.makeCustomAnimation(context, R.anim.slide_in_right, R.anim.slide_out_left);
                Intent goPackIndividualAct = new Intent(context, FacePackIndividualResultImage.class);
                goPackIndividualAct.putStringArrayListExtra("imageList", new ArrayList<>(imageList));
                if (imageUrl != null) {
                    goPackIndividualAct.putExtra("selectItemUrl", imageUrl);
                }
                context.startActivity(goPackIndividualAct, options.toBundle());

                if (CommonMethods.getInstance() != null && CommonMethods.getInstance().watchedRewardAdInIndivusalActivity()) {
                    CommonMethods.getInstance().setWatchedRewardAdInIndivusalActivity(true);
                }
            }
        });
    }

    public void saveImages() {

        if (context != null && context instanceof Activity) {
            if (CommonMethods.getInstance()!=null && CommonMethods.getInstance().getFinalArrylistForSavingImage() != null && !CommonMethods.getInstance().getFinalArrylistForSavingImage().isEmpty()) {
                for (String imageUrl : CommonMethods.getInstance().getFinalArrylistForSavingImage()) {
                    saveImage(imageUrl);
                }
                Toast.makeText(context, R.string.pack_saved_successfully, Toast.LENGTH_SHORT).show();
            } else {
                Log.d("savingError", "FacePackResultArrayList is null or empty");
            }
        } else {
            // Log error if context is null or not an Activity instance
            Log.e("saveImagesError", "Context is null or not an instance of Activity");
        }
    }


    @Override
    public int getItemCount() {
        return imageList.size();
    }


    private void saveImage(String imageUrl) {
        Glide.with(context).asBitmap().load(imageUrl).into(new CustomTarget<Bitmap>() {
            @Override
            public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                try {
                    File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "FacePack");
                    if (!directory.exists()) {
                        directory.mkdirs();
                    }

                    String fileName = "IMG_" + System.currentTimeMillis() + ".jpg";
                    File file = new File(directory, fileName);
                    FileOutputStream out = new FileOutputStream(file);
                    resource.compress(Bitmap.CompressFormat.JPEG, 80, out);
                    out.flush();
                    out.close();

                    // Notify the system that a new image has been saved
                    MediaScannerConnection.scanFile(context, new String[]{file.getAbsolutePath()}, null, (path, uri) -> {
                        Log.d("ImageSaved", "Image is saved and gallery refreshed: " + path);
                    });
                } catch (IOException e) {
                    Log.d("whileSavingGotAnIssue", "onResourceReady: " + e.getMessage());
                    e.printStackTrace();
                }
            }

            @Override
            public void onLoadCleared(@Nullable Drawable placeholder) {
            }
        });
    }


    public class FacePackResultViewHolder extends RecyclerView.ViewHolder {
        private final ImageView thumb_image_view_result_rc;
        private final ImageView not_gen_images_pro;
        private final TextView purchasePackContetn;
        private final LinearLayout bottomRewardAdLay;
        private final CardView facePackCardLay;

        public FacePackResultViewHolder(@NonNull View itemView) {
            super(itemView);
            thumb_image_view_result_rc = itemView.findViewById(R.id.thumb_image_view_result_rc);
            not_gen_images_pro = itemView.findViewById(R.id.not_gen_images_pro);
            facePackCardLay = itemView.findViewById(R.id.facePackCardLay);
            purchasePackContetn = itemView.findViewById(R.id.purchasePackContetn);
            bottomRewardAdLay = itemView.findViewById(R.id.bottomRewardAdLay);
        }
    }
}