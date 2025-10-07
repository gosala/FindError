package com.hangoverstudios.faceswap.ai.art.avatar.generator.methods;

import android.util.Log;

import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

public class WrapContentStaggeredGridLayoutManager extends StaggeredGridLayoutManager {

    public WrapContentStaggeredGridLayoutManager(int spanCount, int orientation) {
        super(spanCount, orientation);
    }

    @Override
    public boolean supportsPredictiveItemAnimations() {
        return false;
    }

    @Override
    public void onLayoutChildren(RecyclerView.Recycler recycler, RecyclerView.State state) {
        try {
            if (state.isPreLayout()) return;
            super.onLayoutChildren(recycler, state);
        } catch (IndexOutOfBoundsException e) {
            Log.e("RecyclerView", "IndexOutOfBoundsException: " + e.getMessage());
        } catch (IllegalStateException e) {
            Log.e("RecyclerView", "IllegalStateException: " + e.getMessage());
        } catch (Exception e) {
            Log.e("RecyclerView", "Unexpected Exception: " + e.getMessage());
        }
    }

    @Override
    public void onItemsRemoved(RecyclerView recyclerView, int positionStart, int itemCount) {
        try {
            super.onItemsRemoved(recyclerView, positionStart, itemCount);
            requestLayout();
        } catch (Exception e) {
            Log.e("RecyclerView", "Exception during onItemsRemoved: " + e.getMessage());
        }
    }
}
