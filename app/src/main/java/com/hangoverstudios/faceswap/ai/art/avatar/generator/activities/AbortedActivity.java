package com.hangoverstudios.faceswap.ai.art.avatar.generator.activities;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

import java.util.Objects;

public class AbortedActivity extends AppCompatActivity {
    private Dialog faceIssue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_aborted);


        aborted();
    }

    public void aborted() {
        if (!isFinishing()) {
            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().setResultscreenOpen(false);
            }
            faceIssue = new Dialog(this);
            faceIssue.requestWindowFeature(Window.FEATURE_NO_TITLE);
            faceIssue.setContentView(R.layout.dialog_face_issue);
            Objects.requireNonNull(faceIssue.getWindow()).setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            faceIssue.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            faceIssue.getWindow().setGravity(Gravity.CENTER);
            faceIssue.setCancelable(false);

            if (faceIssue != null && !faceIssue.isShowing()) {
                faceIssue.show();
            }

            if (CommonMethods.getInstance() != null) {
                CommonMethods.getInstance().hideSystemUIForDialog(faceIssue);
            }

            assert faceIssue != null;
            final TextView cancel_dialog = faceIssue.findViewById(R.id.ok_no_faces_issue);
            cancel_dialog.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (faceIssue != null && faceIssue.isShowing()) {
                        faceIssue.dismiss();
                    }
                    if (CommonMethods.getInstance() != null) {
                        CommonMethods.getInstance().setFCMcome(false);
                        CommonMethods.getInstance().setFCMnotCome(false);
                        Intent intent = new Intent(AbortedActivity.this, HomeActivity.class);
                        intent.putExtra("fromSave", "true");
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                        startActivity(intent);
                        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                        finish();
                    }
                }
            });
        }
    }
}