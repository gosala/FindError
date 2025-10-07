package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.RecyclerView;

public class BottomImageBehavior extends CoordinatorLayout.Behavior<View> {

    public BottomImageBehavior() {
        super();
    }

    public BottomImageBehavior(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public boolean layoutDependsOn(@NonNull CoordinatorLayout parent, @NonNull View child, @NonNull View dependency) {
        return dependency instanceof RecyclerView;
    }

    @Override
    public boolean onDependentViewChanged(@NonNull CoordinatorLayout parent, @NonNull View child, @NonNull View dependency) {
        if (dependency instanceof RecyclerView) {
            RecyclerView recyclerView = (RecyclerView) dependency;
            RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();

            if (layoutManager instanceof RecyclerView.LayoutManager) {
                int lastVisibleItem = ((RecyclerView.LayoutManager) layoutManager).getChildCount();

                if (lastVisibleItem == layoutManager.getItemCount() - 1) {
                    child.setVisibility(View.VISIBLE);
                } else {
                    child.setVisibility(View.GONE);
                }
            }
        }
        return true;
    }
}
