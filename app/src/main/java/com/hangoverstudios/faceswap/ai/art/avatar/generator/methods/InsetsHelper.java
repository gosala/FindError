package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class InsetsHelper {

    /** Apply system bar (status + nav) insets as padding to the given view */
    public static void applySystemBarsInsets(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            // ✅ getInsets() returns an Insets object in Java
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return insets; // must return the WindowInsetsCompat
        });
    }
}