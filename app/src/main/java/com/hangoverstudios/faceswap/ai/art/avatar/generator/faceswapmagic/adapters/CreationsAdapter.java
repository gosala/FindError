package com.hangoverstudios.faceswap.ai.art.avatar.generator.faceswapmagic.adapters;

import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.MyCreations;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.Save;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.io.File;
import java.util.List;

public class CreationsAdapter extends RecyclerView.Adapter<CreationsAdapter.ViewHolder> {
    private final List<String> mImages;
    private final Context mContext;
    private final String selectedTab;

    public CreationsAdapter(Context mContext, List<String> mImages, String value) {
        this.mImages = mImages;
        this.mContext = mContext;
        this.selectedTab = value;
        if (mImages != null && mImages.size() > 0) {
            if (MyCreations.imageNotThereLay != null) {
                MyCreations.imageNotThereLay.setVisibility(View.GONE);
            }
        } else {
            if (MyCreations.imageNotThereLay != null) {
                MyCreations.imageNotThereLay.setVisibility(View.VISIBLE);
            }
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.creation_item, parent, false);
        return new ViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (!mImages.isEmpty() && mImages.size() > position) {
            File file = new File(mImages.get(position));




            holder.imageView.setVisibility(View.VISIBLE);
            holder.videoView.setVisibility(View.GONE);

            if (file != null) {
                Glide.with(mContext)
                        .load(file)
                        .into(holder.imageView);
            }


            holder.imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent goSave = new Intent(mContext, Save.class);
                    goSave.putExtra("savedVideoPath", mImages.get(position));
                    goSave.putExtra("fromCreation", "toSave");
                    Log.d("savedVideoPath", "onClick: value " + mImages.get(position));
                    ActivityOptions options = ActivityOptions.makeCustomAnimation(mContext, R.anim.slide_in_right, R.anim.slide_out_left);
                    mContext.startActivity(goSave, options.toBundle());
                }
            });


            holder.delete_galleryImage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!((Activity) mContext).isFinishing()) {
                        Dialog dialog = new Dialog(mContext);
                        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialog.setContentView(R.layout.delete_image_custom_dialog);
                        Window window = dialog.getWindow();
                        if (window != null) {
                            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                            window.setLayout(ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT);
                            window.setWindowAnimations(R.style.RatingDialogAnimation);
                        }
                        dialog.getWindow().setGravity(Gravity.CENTER);
                        dialog.setCancelable(true);
                        if (CommonMethods.getInstance() != null) {
                            CommonMethods.getInstance().hideSystemUIForDialog(dialog);
                        }
                        CardView dialogOk = dialog.findViewById(R.id.dialog_ok);
                        CardView dialogCancel = dialog.findViewById(R.id.dialog_cancel);
                        dialogCancel.setVisibility(View.VISIBLE);

                        dialogCancel.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (dialog != null && dialog.isShowing()) {
                                    dialog.dismiss();
                                }

                            }
                        });

                        dialogOk.setOnClickListener(new View.OnClickListener() {
                            @SuppressLint("NotifyDataSetChanged")
                            @Override
                            public void onClick(View v) {
                                if (mImages.size() >= position) {
                                    File fdelete = new File(mImages.get(position));
                                    if (fdelete.exists()) {
                                        if (fdelete.delete()) {
                                            System.out.println("file Deleted :" + mImages.get(position));
                                        } else {
                                            System.out.println("file not Deleted :" + mImages.get(position));
                                        }
                                    }
                                    mImages.remove(position);
                                    notifyDataSetChanged();
                                    if (dialog != null && dialog.isShowing()) {
                                        dialog.dismiss();
                                    }
                                    if (mImages != null && mImages.size() > 0) {
                                        if (MyCreations.imageNotThereLay != null) {
                                            MyCreations.imageNotThereLay.setVisibility(View.GONE);
                                        }
                                    } else {
                                        if (MyCreations.imageNotThereLay != null) {
                                            MyCreations.imageNotThereLay.setVisibility(View.VISIBLE);
                                        }
                                    }
                                }
                            }
                        });
                        dialog.show();
                    }
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return mImages.size();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ImageView delete_galleryImage;

        CardView creationsCardView;
        VideoView videoView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.image_item);
            delete_galleryImage = itemView.findViewById(R.id.delete_galleryImage);
            creationsCardView = itemView.findViewById(R.id.creationsCardView);
            videoView = itemView.findViewById(R.id.video_item);
        }
    }

}