package com.hangoverstudios.faceswap.ai.art.avatar.generator.newzoom;

import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.net.Uri;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

public class ResizableStickerView extends RelativeLayout implements MultiTouchListener.TouchCallbackListener {
    public static final String TAG = "ResizableStickerView";
    public double angle = Math.cos(Math.toRadians(45));
    public int baseh;
    public int basew;
    public int basex;
    public int basey;
    public double centerX;
    public double centerY;
    public double dAngle = Math.cos(Math.toRadians(45));
    public float f150cX = 0.0f;
    public float f151cY = 0.0f;
    public int f152he;
    public int f153wi;
    public int f22s;
    public int f22ss;
    public String field_two = "0,0";
    public boolean isMultiTouchEnabled = true;
    public int leftMargin = 0;
    public TouchEventListener listener = null;
    public ImageView main_iv;
    public int margl;
    public int margt;
    public Animation scale;
    public double scale_orgHeight = -1.0d;
    public double scale_orgWidth = -1.0d;
    public float scale_orgX = -1.0f;
    public float scale_orgY = -1.0f;
    public double tAngle = Math.cos(Math.toRadians(45));
    public float this_orgX = -1.0f;
    public float this_orgY = -1.0f;
    public int topMargin = 0;
    public double vAngle = Math.cos(Math.toRadians(45));
    public Animation zoomInScale;
    public Animation zoomOutScale;
    private final int alphaProg = 0;
    private ImageView border_iv;
    private final Bitmap btmp = null;
    private final String colorType = "colored";
    private Context context;
    private ImageView delete_iv;
    private final String field_four = "";
    private final int field_one = 0;
    private String field_three = "";
    private ImageView flip_iv;
    private final int hueProg = 1;
    private final int imgAlpha = 100;
    private int imgColor = 0;
    private boolean isBorderVisible = false;
    private final boolean isColorFilterEnable = false;
    private final boolean isSticker = true;
    private final boolean isStrickerEditEnable = false;
    private final OnTouchListener mTouchListener = new mTouchListener111();
    private final OnTouchListener mTouchListener1 = new ckick1111();
    private final OnTouchListener rTouchListener = new ckick2222();
    private final Uri resUri = null;
    private ImageView rotate_iv;
    private float rotation;
    private final int scaleRotateProg = 0;
    private ImageView scale_iv;
    private final int xRotateProg = 0;
    private final int yRotateProg = 0;
    private float yRotation;
    private final int zRotateProg = 0;

    public ResizableStickerView(Context context2) {
        super(context2);
        init(context2);
    }

    public ResizableStickerView(Context context2, AttributeSet attributeSet) {
        super(context2, attributeSet);
        init(context2);
    }

    public ResizableStickerView(Context context2, AttributeSet attributeSet, int i) {
        super(context2, attributeSet, i);
        init(context2);
    }

    public double getLength(double d, double d2, double d3, double d4) {
        return Math.sqrt(Math.pow(d3 - d, 2.0d) + Math.pow(d4 - d2, 2.0d));
    }


    public int dpToPx(Context context2, int i) {
        context2.getResources();
        return (int) (Resources.getSystem().getDisplayMetrics().density * ((float) i));
    }

    public boolean getBorderVisbilty() {
        return this.isBorderVisible;
    }

    public int getColor() {
        return this.imgColor;
    }

    public void setColor(int i) {
        try {
            this.main_iv.setColorFilter(i);
            this.imgColor = i;
        } catch (Exception unused) {
        }
    }


    public void init(Context context2) {
        this.context = context2;
        this.main_iv = new ImageView(this.context);
        this.scale_iv = new ImageView(this.context);
        this.border_iv = new ImageView(this.context);
        this.flip_iv = new ImageView(this.context);
        this.rotate_iv = new ImageView(this.context);
        this.delete_iv = new ImageView(this.context);
        this.f22s = dpToPx(this.context, 30);
        this.f22ss = dpToPx(this.context, 20);
        this.f153wi = dpToPx(this.context, 200);
        this.f152he = dpToPx(this.context, 200);
        this.scale_iv.setImageResource(R.drawable.ic_full_text);
        this.border_iv.setImageResource(R.drawable.textlib_border_gray);
        this.flip_iv.setImageResource(R.drawable.ic_sticker_flip);
        this.rotate_iv.setImageResource(R.drawable.ic_rotat_text);
        this.delete_iv.setImageResource(R.drawable.ic_delete_text);
        LayoutParams layoutParams = new LayoutParams(this.f153wi, this.f152he);
        LayoutParams layoutParams2 = new LayoutParams(-1, -1);
        layoutParams2.setMargins(0, 0, 0, 0);
        layoutParams2.addRule(RelativeLayout.CENTER_IN_PARENT);
        int viewsControll = dpToPx(this.context, 30);
        int i = viewsControll;
        LayoutParams layoutParams3 = new LayoutParams(i, i);
        layoutParams3.addRule(12);
        layoutParams3.addRule(11);
        layoutParams3.setMargins(5, 5, 5, 5);
        int i2 = viewsControll;
        LayoutParams layoutParams4 = new LayoutParams(i2, i2);
        layoutParams4.addRule(10);
        layoutParams4.addRule(11);
        layoutParams4.setMargins(5, 5, 5, 5);
        int i3 = viewsControll;
        LayoutParams layoutParams5 = new LayoutParams(i3, i3);
        layoutParams5.addRule(12);
        layoutParams5.addRule(9);
        layoutParams5.setMargins(5, 5, 5, 5);
        int i4 = viewsControll;
        LayoutParams layoutParams6 = new LayoutParams(i4, i4);
        layoutParams6.addRule(10);
        layoutParams6.addRule(9);
        layoutParams6.setMargins(5, 5, 5, 5);
        LayoutParams layoutParams7 = new LayoutParams(-1, -1);
//        layoutParams7.setMargins(5, 5, 5, 5);
        setLayoutParams(layoutParams);
        addView(this.border_iv);
        this.border_iv.setLayoutParams(layoutParams7);
        this.border_iv.setScaleType(ImageView.ScaleType.FIT_XY);
        this.border_iv.setTag("border_iv");
        addView(this.main_iv);
        this.main_iv.setLayoutParams(layoutParams2);
        this.main_iv.setTag("main_iv");
        addView(this.flip_iv);
        this.flip_iv.setLayoutParams(layoutParams4);
        this.flip_iv.setOnClickListener(new flip_iv_click());
        addView(this.rotate_iv);
        this.rotate_iv.setLayoutParams(layoutParams5);
        this.rotate_iv.setOnTouchListener(this.rTouchListener);
        addView(this.delete_iv);
        this.delete_iv.setLayoutParams(layoutParams6);
        this.delete_iv.setOnClickListener(new delete_iv_click());
        addView(this.scale_iv);
        this.scale_iv.setLayoutParams(layoutParams3);
        this.scale_iv.setOnTouchListener(this.mTouchListener1);
        this.scale_iv.setTag("scale_iv");
        this.rotation = getRotation();
        this.scale = AnimationUtils.loadAnimation(getContext(), R.anim.sticker_scale_anim);
        this.zoomOutScale = AnimationUtils.loadAnimation(getContext(), R.anim.sticker_scale_zoom_out);
        this.zoomInScale = AnimationUtils.loadAnimation(getContext(), R.anim.sticker_scale_zoom_in);
        this.isMultiTouchEnabled = setDefaultTouchListener(true);
    }

    public void onTouchCallback(View view) {
        TouchEventListener touchEventListener = this.listener;
        if (touchEventListener != null) {
            touchEventListener.onTouchDown(view);
        }
    }

    public void onTouchMoveCallback(View view) {
        TouchEventListener touchEventListener = this.listener;
        if (touchEventListener != null) {
            touchEventListener.onTouchMove(view);
        }
    }

    public void onTouchUpCallback(View view) {
        TouchEventListener touchEventListener = this.listener;
        if (touchEventListener != null) {
            touchEventListener.onTouchUp(view);
        }
    }


    public void setBorderVisibility(boolean z) {
        this.isBorderVisible = z;
        if (!z) {
            this.border_iv.setVisibility(View.GONE);
            this.scale_iv.setVisibility(View.GONE);
            this.flip_iv.setVisibility(View.GONE);
            this.rotate_iv.setVisibility(View.GONE);
            this.delete_iv.setVisibility(View.GONE);
            setBackgroundResource(0);
            if (this.isColorFilterEnable) {
                this.main_iv.setColorFilter(Color.parseColor("#303828"));
            }
        } else if (this.border_iv.getVisibility() != View.VISIBLE) {
            this.border_iv.setVisibility(View.VISIBLE);
            this.scale_iv.setVisibility(View.VISIBLE);
            this.flip_iv.setVisibility(View.VISIBLE);
            this.rotate_iv.setVisibility(View.VISIBLE);
            this.delete_iv.setVisibility(View.VISIBLE);
            setBackgroundResource(R.drawable.textlib_border_gray);
            this.main_iv.startAnimation(this.scale);
        }
    }

    public boolean setDefaultTouchListener(boolean z) {
        if (z) {
            this.field_three = "UNLOCKED";
            setOnTouchListener(new MultiTouchListener().enableRotation(true).setOnTouchCallbackListener(this));
            return true;
        }
        this.field_three = "LOCKED";
        setOnTouchListener(null);
        return false;
    }


    public ResizableStickerView setOnTouchCallbackListener(TouchEventListener touchEventListener) {
        this.listener = touchEventListener;
        return this;
    }

    public interface TouchEventListener {
        void onDelete();

        void onEdit(View view, Uri uri);

        void onRotateDown(View view);

        void onRotateMove(View view);

        void onRotateUp(View view);

        void onScaleDown(View view);

        void onScaleMove(View view);

        void onScaleUp(View view);

        void onTouchDown(View view);

        void onTouchMove(View view);

        void onTouchUp(View view);
    }

    public class ckick1111 implements OnTouchListener {
        public ckick1111() {
        }

        public boolean onTouch(View view, MotionEvent motionEvent) {
            int rawX = (int) motionEvent.getRawX();
            int rawY = (int) motionEvent.getRawY();
            LayoutParams layoutParams = (LayoutParams) ResizableStickerView.this.getLayoutParams();
            int action = motionEvent.getAction();
            if (action == 0) {
                if (ResizableStickerView.this.listener != null) {
                    ResizableStickerView.this.listener.onScaleDown(view);
                }
                ResizableStickerView.this.invalidate();
                ResizableStickerView resizableStickerView = ResizableStickerView.this;
                resizableStickerView.basex = rawX;

                resizableStickerView.basey = rawY;
                resizableStickerView.basew = resizableStickerView.getWidth();
                ResizableStickerView resizableStickerView2 = ResizableStickerView.this;
                resizableStickerView2.baseh = resizableStickerView2.getHeight();
                ResizableStickerView.this.getLocationOnScreen(new int[2]);
                ResizableStickerView resizableStickerView3 = ResizableStickerView.this;
                resizableStickerView3.margl = layoutParams.leftMargin;
                resizableStickerView3.margt = layoutParams.topMargin;
            } else if (action == 1) {
                ResizableStickerView resizableStickerView4 = ResizableStickerView.this;
                int unused = resizableStickerView4.f153wi = resizableStickerView4.getLayoutParams().width;
                ResizableStickerView resizableStickerView5 = ResizableStickerView.this;
                int unused2 = resizableStickerView5.f152he = resizableStickerView5.getLayoutParams().height;
                ResizableStickerView resizableStickerView6 = ResizableStickerView.this;
                int unused3 = resizableStickerView6.leftMargin = ((LayoutParams) resizableStickerView6.getLayoutParams()).leftMargin;
                ResizableStickerView resizableStickerView7 = ResizableStickerView.this;
                int unused4 = resizableStickerView7.topMargin = ((LayoutParams) resizableStickerView7.getLayoutParams()).topMargin;
                ResizableStickerView resizableStickerView8 = ResizableStickerView.this;
                String unused5 = resizableStickerView8.field_two = ResizableStickerView.this.leftMargin + "," + ResizableStickerView.this.topMargin;
                if (ResizableStickerView.this.listener != null) {
                    ResizableStickerView.this.listener.onScaleUp(view);
                }
            } else if (action == 2) {
                if (ResizableStickerView.this.listener != null) {
                    ResizableStickerView.this.listener.onScaleMove(view);
                }
                ResizableStickerView resizableStickerView9 = ResizableStickerView.this;
                float degrees = (float) Math.toDegrees(Math.atan2(rawY - resizableStickerView9.basey, rawX - resizableStickerView9.basex));
                if (degrees < 0.0f) {
                    degrees += 360.0f;
                }
                ResizableStickerView resizableStickerView10 = ResizableStickerView.this;
                int i = rawX - resizableStickerView10.basex;
                int i2 = rawY - resizableStickerView10.basey;
                int i3 = i2 * i2;
                int cos = (int) (Math.cos(Math.toRadians(degrees - ResizableStickerView.this.getRotation())) * Math.sqrt((i * i) + i3));
                int sin = (int) (Math.sin(Math.toRadians(degrees - ResizableStickerView.this.getRotation())) * Math.sqrt((cos * cos) + i3));
                ResizableStickerView resizableStickerView11 = ResizableStickerView.this;
                int i4 = (cos * 2) + resizableStickerView11.basew;
                int i5 = (sin * 2) + resizableStickerView11.baseh;
                if (i4 > resizableStickerView11.f22ss) {
                    layoutParams.width = i4;
                    layoutParams.leftMargin = ResizableStickerView.this.margl - cos;
                }
                if (i5 > ResizableStickerView.this.f22ss) {
                    layoutParams.height = i5;
                    layoutParams.topMargin = ResizableStickerView.this.margt - sin;
                }
                ResizableStickerView.this.setLayoutParams(layoutParams);
                ResizableStickerView.this.performLongClick();
            }
            return true;
        }
    }

    public class ckick2222 implements OnTouchListener {
        public ckick2222() {
        }

        public boolean onTouch(View view, MotionEvent motionEvent) {
            int action = motionEvent.getAction();
            if (action == 0) {
                if (ResizableStickerView.this.listener != null) {
                    ResizableStickerView.this.listener.onRotateDown(view);
                }
                Rect rect = new Rect();
                ((View) view.getParent()).getGlobalVisibleRect(rect);
                ResizableStickerView.this.f150cX = rect.exactCenterX();
                ResizableStickerView.this.f151cY = rect.exactCenterY();
                ResizableStickerView.this.vAngle = ((View) view.getParent()).getRotation();
                ResizableStickerView resizableStickerView = ResizableStickerView.this;
                resizableStickerView.tAngle = (Math.atan2(resizableStickerView.f151cY - motionEvent.getRawY(), ResizableStickerView.this.f150cX - motionEvent.getRawX()) * 180.0d) / 3.141592653589793d;
                ResizableStickerView resizableStickerView2 = ResizableStickerView.this;
                resizableStickerView2.dAngle = resizableStickerView2.vAngle - resizableStickerView2.tAngle;
            } else if (action != 1) {
                if (action == 2) {
                    if (ResizableStickerView.this.listener != null) {
                        ResizableStickerView.this.listener.onRotateMove(view);
                    }
                    ResizableStickerView resizableStickerView3 = ResizableStickerView.this;
                    resizableStickerView3.angle = (Math.atan2(resizableStickerView3.f151cY - motionEvent.getRawY(), ResizableStickerView.this.f150cX - motionEvent.getRawX()) * 180.0d) / 3.141592653589793d;
                    ResizableStickerView resizableStickerView4 = ResizableStickerView.this;
                    ((View) view.getParent()).setRotation((float) (resizableStickerView4.angle + resizableStickerView4.dAngle));
                    ((View) view.getParent()).invalidate();
                    ((View) view.getParent()).requestLayout();
                }
            } else if (ResizableStickerView.this.listener != null) {
                ResizableStickerView.this.listener.onRotateUp(view);
            }
            return true;
        }
    }

    public class ckick3333 implements DialogInterface.OnDismissListener {
        public ckick3333() {
        }

        public void onDismiss(DialogInterface dialogInterface) {
        }
    }

    public class delete_iv_click implements OnClickListener {
        public delete_iv_click() {
        }

        public void onClick(View view) {
            final ViewGroup viewGroup = (ViewGroup) ResizableStickerView.this.getParent();
            ResizableStickerView.this.zoomInScale.setAnimationListener(new Animation.AnimationListener() {
                public void onAnimationEnd(Animation animation) {
                    viewGroup.removeView(ResizableStickerView.this);
                }

                public void onAnimationRepeat(Animation animation) {
                }

                public void onAnimationStart(Animation animation) {
                }
            });
            ResizableStickerView resizableStickerView = ResizableStickerView.this;
            resizableStickerView.main_iv.startAnimation(resizableStickerView.zoomInScale);
            ResizableStickerView.this.setBorderVisibility(false);
            if (ResizableStickerView.this.listener != null) {
                ResizableStickerView.this.listener.onDelete();
            }
        }
    }

    public class flip_iv_click implements OnClickListener {
        public flip_iv_click() {
        }

        public void onClick(View view) {


            ImageView imageView = ResizableStickerView.this.main_iv;
            float f = -180.0f;
            if (imageView.getRotationY() == -180.0f) {
                f = 0.0f;
            }
            imageView.setRotationY(f);
            ResizableStickerView.this.main_iv.invalidate();
            ResizableStickerView.this.requestLayout();
        }
    }

    public class mTouchListener111 implements OnTouchListener {
        public mTouchListener111() {
        }

        public boolean onTouch(View view, MotionEvent motionEvent) {
            int i;
            int action = motionEvent.getAction();
            if (action == 0) {
                ResizableStickerView resizableStickerView = ResizableStickerView.this;
                float unused = resizableStickerView.this_orgX = resizableStickerView.getX();
                ResizableStickerView resizableStickerView2 = ResizableStickerView.this;
                float unused2 = resizableStickerView2.this_orgY = resizableStickerView2.getY();
                float unused3 = ResizableStickerView.this.scale_orgX = motionEvent.getRawX();
                float unused4 = ResizableStickerView.this.scale_orgY = motionEvent.getRawY();
                ResizableStickerView resizableStickerView3 = ResizableStickerView.this;
                double unused5 = resizableStickerView3.scale_orgWidth = resizableStickerView3.getLayoutParams().width;
                ResizableStickerView resizableStickerView4 = ResizableStickerView.this;
                double unused6 = resizableStickerView4.scale_orgHeight = resizableStickerView4.getLayoutParams().height;
                ResizableStickerView resizableStickerView5 = ResizableStickerView.this;
                double unused7 = resizableStickerView5.centerX = (((float) ResizableStickerView.this.getWidth()) / 2.0f) + ResizableStickerView.this.getX() + ((View) resizableStickerView5.getParent()).getX();
                int i2 = 0;
                int identifier = ResizableStickerView.this.getResources().getIdentifier("status_bar_height", "dimen", "android");
                if (identifier > 0) {
                    i2 = ResizableStickerView.this.getResources().getDimensionPixelSize(identifier);
                }
                ResizableStickerView resizableStickerView6 = ResizableStickerView.this;
                double y = ResizableStickerView.this.getY() + ((View) resizableStickerView6.getParent()).getY();
                double d = i2;
                Double.isNaN(y);
                Double.isNaN(d);
                double height = ((float) ResizableStickerView.this.getHeight()) / 2.0f;
                Double.isNaN(height);
                double unused8 = resizableStickerView6.centerY = y + d + height;
                return true;
            } else if (action == 1) {
                ResizableStickerView resizableStickerView7 = ResizableStickerView.this;
                int unused9 = resizableStickerView7.f153wi = resizableStickerView7.getLayoutParams().width;
                ResizableStickerView resizableStickerView8 = ResizableStickerView.this;
                int unused10 = resizableStickerView8.f152he = resizableStickerView8.getLayoutParams().height;
                return true;
            } else if (action != 2) {
                return true;
            } else {
                double atan2 = Math.atan2(motionEvent.getRawY() - ResizableStickerView.this.scale_orgY, motionEvent.getRawX() - ResizableStickerView.this.scale_orgX);
                double access$400 = ResizableStickerView.this.scale_orgY;
                double access$800 = ResizableStickerView.this.centerY;
                Double.isNaN(access$400);
                double d2 = access$400 - access$800;
                double access$300 = ResizableStickerView.this.scale_orgX;
                double access$700 = ResizableStickerView.this.centerX;
                Double.isNaN(access$300);
                double abs = (Math.abs(atan2 - Math.atan2(d2, access$300 - access$700)) * 180.0d) / 3.141592653589793d;
                ResizableStickerView resizableStickerView9 = ResizableStickerView.this;
                double access$1100 = resizableStickerView9.getLength(resizableStickerView9.centerX, ResizableStickerView.this.centerY, ResizableStickerView.this.scale_orgX, ResizableStickerView.this.scale_orgY);
                ResizableStickerView resizableStickerView10 = ResizableStickerView.this;
                double access$11002 = resizableStickerView10.getLength(resizableStickerView10.centerX, ResizableStickerView.this.centerY, motionEvent.getRawX(), motionEvent.getRawY());
                ResizableStickerView resizableStickerView11 = ResizableStickerView.this;
                int dpToPx = resizableStickerView11.dpToPx(resizableStickerView11.getContext(), 30);
                if (access$11002 > access$1100 && (abs < 25.0d || Math.abs(abs - 180.0d) < 25.0d)) {
                    double round = (double) Math.round(Math.max(Math.abs(motionEvent.getRawX() - ResizableStickerView.this.scale_orgX), (double) Math.abs(motionEvent.getRawY() - ResizableStickerView.this.scale_orgY)));
                    LayoutParams layoutParams = (LayoutParams) ResizableStickerView.this.getLayoutParams();
                    double d3 = layoutParams.width;
                    Double.isNaN(d3);
                    Double.isNaN(round);
                    layoutParams.width = (int) (d3 + round);
                    LayoutParams layoutParams2 = (LayoutParams) ResizableStickerView.this.getLayoutParams();
                    double d4 = layoutParams2.height;
                    Double.isNaN(d4);
                    Double.isNaN(round);
                    layoutParams2.height = (int) (d4 + round);
                } else if (access$11002 < access$1100 && ((abs < 25.0d || Math.abs(abs - 180.0d) < 25.0d) && ResizableStickerView.this.getLayoutParams().width > (i = dpToPx / 2) && ResizableStickerView.this.getLayoutParams().height > i)) {
                    double round2 = (double) Math.round(Math.max(Math.abs(motionEvent.getRawX() - ResizableStickerView.this.scale_orgX), (double) Math.abs(motionEvent.getRawY() - ResizableStickerView.this.scale_orgY)));
                    LayoutParams layoutParams3 = (LayoutParams) ResizableStickerView.this.getLayoutParams();
                    double d5 = layoutParams3.width;
                    Double.isNaN(d5);
                    Double.isNaN(round2);
                    layoutParams3.width = (int) (d5 - round2);
                    LayoutParams layoutParams4 = (LayoutParams) ResizableStickerView.this.getLayoutParams();
                    double d6 = layoutParams4.height;
                    Double.isNaN(d6);
                    Double.isNaN(round2);
                    layoutParams4.height = (int) (d6 - round2);
                }
                float unused11 = ResizableStickerView.this.scale_orgX = motionEvent.getRawX();
                float unused12 = ResizableStickerView.this.scale_orgY = motionEvent.getRawY();
                ResizableStickerView.this.postInvalidate();
                ResizableStickerView.this.requestLayout();
                return true;
            }
        }
    }


}

