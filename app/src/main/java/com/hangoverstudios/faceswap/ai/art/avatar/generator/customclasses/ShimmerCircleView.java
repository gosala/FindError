package com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.AttributeSet;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import com.facebook.shimmer.ShimmerFrameLayout;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.activities.PremiumScreen;
import com.hangoverstudios.faceswap.ai.art.avatar.generator.methods.CommonMethods;

/**
 * =============================================================================
 * Custom View: ShimmerCircleView
 * -----------------------------------------------------------------------------
 * This class is a reusable custom view that wraps a circular shimmer effect.
 * It is designed to show a shimmering loading animation (e.g., for avatars or
 * circular image placeholders) while the actual content is being loaded.
 * <p>
 * Key Features:
 * - Built on top of Facebook's ShimmerFrameLayout.
 * - Inflates an XML layout containing the shimmer effect.
 * - Automatically starts shimmer animation on view initialization.
 * - Public methods to start/stop shimmer as needed.
 * <p>
 * Usage Example in XML:
 * <com.hangoverstudios.faceswap.ai.art.avatar.generator.customclasses.ShimmerCircleView
 * android:layout_width="100dp"
 * android:layout_height="100dp"/>
 * <p>
 * -----------------------------------------------------------------------------
 * Created by: Rohit
 * Date: 16-April-2025
 * =============================================================================
 */
public class ShimmerCircleView extends FrameLayout {

    /**
     * Member variable to hold reference to the ShimmerFrameLayout
     * which is used for displaying shimmer animation on the child view.
     */
    private ShimmerFrameLayout shimmerFrameLayout;

    /**
     * Constructor for inflating view programmatically.
     *
     * @param context - the current context
     */
    public ShimmerCircleView(Context context) {
        super(context);
        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            init(context); // Call to initialize the custom view
        }
    }

    /**
     * Constructor for inflating view via XML with attribute set.
     *
     * @param context - the current context
     * @param attrs   - the attribute set from XML
     */
    public ShimmerCircleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            init(context); // Call to initialize the custom view
        }
    }

    /**
     * Constructor for inflating view via XML with attribute set and default style.
     *
     * @param context      - the current context
     * @param attrs        - the attribute set from XML
     * @param defStyleAttr - default style attribute
     */
    public ShimmerCircleView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        if (CommonMethods.getInstance() != null && !CommonMethods.getInstance().isPremiumUser()) {
            init(context); // Call to initialize the custom view
        }
    }

    /**
     * Initializes the view by inflating the shimmer layout and starting the shimmer animation.
     *
     * @param context - the current context
     */
    private void init(Context context) {
        /*
         * Inflate the layout file 'view_shimmer_circle.xml' into this FrameLayout.
         * The layout contains a ShimmerFrameLayout with a circular placeholder view.
         */
        LayoutInflater.from(context).inflate(R.layout.view_shimmer_circle, this, true);

        /*
         * Find the ShimmerFrameLayout inside the inflated layout.
         * This will be used to control shimmer animation start/stop.
         */
        shimmerFrameLayout = findViewById(R.id.shimmerLay);

        /*
         * Start the shimmer animation as soon as the view is initialized.
         */
        shimmerFrameLayout.startShimmer();

        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Context context = getContext();
                if (context != null) {

                    Intent intent = new Intent(context, PremiumScreen.class);
                    String className = context.getClass().getSimpleName();

                    Log.d("BillingClass", "enablePremiumFlowAndChooseAction::::: " + className);

                    switch (className) {
                        case "MainActivity":
                        case "HomeActivity":
                        case "FacePacksHomeActivity":
                        case "SearchTags":
                            intent.putExtra("from", "MainScreenPurchase");
                            break;
                        default:
                            break;
                    }


                    intent.putExtra("from", "CommonShimmerLay");
                    context.startActivity(intent);
                    if (context instanceof Activity) {
                        ((Activity) context).overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    }
                }
            }
        });
    }

    /**
     * Public method to stop the shimmer animation.
     * Can be called after actual data is loaded and the placeholder is no longer needed.
     */
    public void stopShimmer() {
        shimmerFrameLayout.stopShimmer();
    }

    /**
     * Public method to manually start shimmer animation.
     * Can be used to resume shimmer after stopping it.
     */
    public void startShimmer() {
        shimmerFrameLayout.startShimmer();
    }
}
