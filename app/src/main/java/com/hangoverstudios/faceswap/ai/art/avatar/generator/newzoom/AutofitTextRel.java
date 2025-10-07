package com.hangoverstudios.faceswap.ai.art.avatar.generator.newzoom;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.net.Uri;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.hangoverstudios.faceswap.ai.art.avatar.generator.R;

public class AutofitTextRel extends RelativeLayout implements MultiTouchListener.TouchCallbackListener {
    public double angle = 45;
    public ImageView background_iv;
    public int baseh;
    public int basew;
    public int basex;
    public int basey;
    public String textAlignment;
    /* access modifiers changed from: private */
    public String bgDrawable = "0";
    public double dAngle = 45;
    public ImageView delete_iv;
    public float f154cX = 1.0f;
    public float f155cY = 1.0f;
    /* access modifiers changed from: private */
    public int f157he;
    public int f158wi;
    public int f23s;
    public String field_two = "0,0";
    public boolean isMultiTouchEnabled = true;
    /* access modifiers changed from: private */
    public int leftMargin = 0;
    /* access modifiers changed from: private */
    public TouchEventListener listener = null;
    public int margl;
    public int margt;
    public Animation scale;
    public double tAngle = 45;
    public AutoResizeTextView text_iv;
    public int topMargin = 0;
    public double vAngle = 45;
    public Animation zoomInScale;
    public Animation zoomOutScale;
    private int bgAlpha = 255;
    private int bgColor = 0;
    private ImageView border_iv;
    private Context context;
    private GestureDetector f156gd = null;
    private final String field_four = "";
    private final int field_one = 0;
    private String field_three = "";
    private final String fontName = "";
    private boolean isBorderVisible = false;
    private final OnTouchListener mTouchListener1 = new mTouchListener11();
    private final int progress = 0;
    private final OnTouchListener rTouchListener = new rTouchListener1();
    private ImageView rotate_iv;
    private float rotation;
    private ImageView scale_iv;
    private final int shadowColor = 0;
    private final int shadowProg = 0;
    private final int tAlpha = 100;
    private int tColor = -16777216;
    private String text = "";
    private final int xRotateProg = 0;
    private final int yRotateProg = 0;
    private final int zRotateProg = 0;


    public AutofitTextRel(Context context2) {
        super(context2);
        init(context2);
    }

    public AutofitTextRel(Context context2, AttributeSet attributeSet) {
        super(context2, attributeSet);
        init(context2);
    }

    public AutofitTextRel(Context context2, AttributeSet attributeSet, int i) {
        super(context2, attributeSet, i);
        init(context2);
    }

    private Bitmap getTiledBitmap(Context context2, int i, int i2, int i3) {
        Rect rect = new Rect(0, 0, i2, i3);
        Paint paint = new Paint();
        Bitmap decodeResource = BitmapFactory.decodeResource(context2.getResources(), i, new BitmapFactory.Options());
        Shader.TileMode tileMode = Shader.TileMode.REPEAT;
        paint.setShader(new BitmapShader(decodeResource, tileMode, tileMode));
        Bitmap createBitmap = Bitmap.createBitmap(i2, i3, Bitmap.Config.ARGB_8888);
        new Canvas(createBitmap).drawRect(rect, paint);
        return createBitmap;
    }

    private void initGD() {
        this.f156gd = new GestureDetector(this.context, new initGD_click());
    }

    public int dpToPx(Context context2, int i) {
        context2.getResources();
        return (int) (Resources.getSystem().getDisplayMetrics().density * ((float) i));
    }

    public int getBgColor() {
        return this.bgColor;
    }

    public void setBgColor(int i) {
        this.bgDrawable = "0";
        this.bgColor = i;
        this.background_iv.setImageBitmap(null);
        this.background_iv.setBackgroundColor(i);
    }

    public String getText() {
        return this.text_iv.getText().toString();
    }

    public void setText(String str) {
        this.text_iv.setText(str);
        this.text = str;
        this.text_iv.startAnimation(this.zoomOutScale);
    }

    public int getTextColor() {
        return this.tColor;
    }

    public void setTextColor(int i) {
        this.text_iv.setTextColor(i);
        this.tColor = i;
    }

    public void init(Context context2) {
        this.context = context2;
        this.text_iv = new AutoResizeTextView(this.context);
        this.scale_iv = new ImageView(this.context);
        this.border_iv = new ImageView(this.context);
        this.background_iv = new ImageView(this.context);
        this.delete_iv = new ImageView(this.context);
        this.rotate_iv = new ImageView(this.context);
        this.f23s = dpToPx(this.context, 30);
        this.f158wi = dpToPx(this.context, 200);
        this.f157he = dpToPx(this.context, 200);
        this.scale_iv.setImageResource(R.drawable.ic_full_text);
        this.background_iv.setImageResource(0);
        this.rotate_iv.setImageResource(R.drawable.ic_rotat_text);
        this.delete_iv.setImageResource(R.drawable.ic_delete_text);
        LayoutParams layoutParams = new LayoutParams(this.f158wi, this.f157he);
        int i = this.f23s;
        LayoutParams layoutParams2 = new LayoutParams(i, i);
        layoutParams2.addRule(12);
        layoutParams2.addRule(11);
        layoutParams2.setMargins(5, 5, 5, 5);
        int i2 = this.f23s;
        LayoutParams layoutParams3 = new LayoutParams(i2, i2);
        layoutParams3.addRule(12);
        layoutParams3.addRule(9);
        layoutParams3.setMargins(5, 5, 5, 5);
        LayoutParams layoutParams4 = new LayoutParams(-1, -1);
        layoutParams4.setMargins(5, 5, 5, 5);
        layoutParams4.addRule(17);
        int i3 = this.f23s;
        LayoutParams layoutParams5 = new LayoutParams(i3, i3);
        layoutParams5.addRule(10);
        layoutParams5.addRule(9);
        layoutParams5.setMargins(5, 5, 5, 5);
        LayoutParams layoutParams6 = new LayoutParams(-1, -1);
        LayoutParams layoutParams7 = new LayoutParams(-1, -1);
        setLayoutParams(layoutParams);
        setBackgroundResource(R.drawable.textlib_border_gray);
        addView(this.background_iv);
        this.background_iv.setLayoutParams(layoutParams7);
        this.background_iv.setScaleType(ImageView.ScaleType.FIT_XY);
        addView(this.border_iv);
        this.border_iv.setLayoutParams(layoutParams6);
        this.border_iv.setTag("border_iv");
        addView(this.text_iv);
        this.text_iv.setText(this.text);
        this.text_iv.setTextColor(this.tColor);
        this.text_iv.setTextSize(400.0f);
        this.text_iv.setLayoutParams(layoutParams4);
        this.text_iv.setGravity(Gravity.CENTER);
        this.text_iv.setMinTextSize(0.0f);
        addView(this.delete_iv);
        this.delete_iv.setLayoutParams(layoutParams5);
        this.delete_iv.setOnClickListener(new delete_iv_click());
        addView(this.rotate_iv);
        this.rotate_iv.setLayoutParams(layoutParams3);
        this.rotate_iv.setOnTouchListener(this.rTouchListener);
        addView(this.scale_iv);
        this.scale_iv.setLayoutParams(layoutParams2);
        this.scale_iv.setTag("scale_iv");
        this.scale_iv.setOnTouchListener(this.mTouchListener1);
        this.rotation = getRotation();
        this.scale = AnimationUtils.loadAnimation(getContext(), R.anim.textlib_scale_anim);
        this.zoomOutScale = AnimationUtils.loadAnimation(getContext(), R.anim.textlib_scale_zoom_out);
        this.zoomInScale = AnimationUtils.loadAnimation(getContext(), R.anim.textlib_scale_zoom_in);
        initGD();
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

    public void optimize(float f, float f2) {
        setX(getX() * f);
        setY(getY() * f2);
        getLayoutParams().width = (int) (((float) this.f158wi) * f);
        getLayoutParams().height = (int) (((float) this.f157he) * f2);
    }


    public void setBgAlpha(int i) {
        this.background_iv.setAlpha(((float) i) / 255.0f);
        this.bgAlpha = i;
    }

    public void setBgDrawable(String str) {
        this.bgDrawable = str;
        this.bgColor = 0;
        this.background_iv.setImageBitmap(getTiledBitmap(this.context, getResources().getIdentifier(str, "drawable", this.context.getPackageName()), this.f158wi, this.f157he));
        this.background_iv.setBackgroundColor(this.bgColor);
    }

    public void setBorderVisibility(boolean z) {
        this.isBorderVisible = z;
        if (!z) {
            this.border_iv.setVisibility(View.GONE);
            this.scale_iv.setVisibility(View.GONE);
            this.delete_iv.setVisibility(View.GONE);
            this.rotate_iv.setVisibility(View.GONE);
            setBackgroundResource(0);
        } else if (this.border_iv.getVisibility() != View.VISIBLE) {
            this.border_iv.setVisibility(View.VISIBLE);
            this.scale_iv.setVisibility(View.VISIBLE);
            this.delete_iv.setVisibility(View.VISIBLE);
            this.rotate_iv.setVisibility(View.VISIBLE);
            setBackgroundResource(R.drawable.textlib_border_gray);
            this.text_iv.startAnimation(this.scale);
        }
    }

    public boolean setDefaultTouchListener(boolean z) {
        if (z) {
            this.field_three = "UNLOCKED";
            setOnTouchListener(new MultiTouchListener().enableRotation(true).setOnTouchCallbackListener(this).setGestureListener(this.f156gd));
            return true;
        }
        this.field_three = "LOCKED";
        setOnTouchListener(null);
        return false;
    }

    public AutofitTextRel setOnTouchCallbackListener(TouchEventListener touchEventListener) {
        this.listener = touchEventListener;
        return this;
    }

    public interface TouchEventListener {
        void onDelete();

        void onDoubleTap();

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

    public class delete_iv_click implements OnClickListener {
        public delete_iv_click() {
        }

        public void onClick(View view) {
            final ViewGroup viewGroup = (ViewGroup) AutofitTextRel.this.getParent();


            AutofitTextRel.this.zoomInScale.setAnimationListener(new Animation.AnimationListener() {
                public void onAnimationEnd(Animation animation) {
                    viewGroup.removeView(AutofitTextRel.this);
                }

                public void onAnimationRepeat(Animation animation) {
                }

                public void onAnimationStart(Animation animation) {
                }
            });
            AutofitTextRel.this.text_iv.startAnimation(AutofitTextRel.this.zoomInScale);
            AutofitTextRel.this.background_iv.startAnimation(AutofitTextRel.this.zoomInScale);
            AutofitTextRel.this.setBorderVisibility(false);
            if (AutofitTextRel.this.listener != null) {
                AutofitTextRel.this.listener.onDelete();
            }
        }
    }

    public class initGD_click extends GestureDetector.SimpleOnGestureListener {
        public initGD_click() {
        }

        public boolean onDoubleTap(MotionEvent motionEvent) {
            if (AutofitTextRel.this.listener == null) {
                return true;
            }
            AutofitTextRel.this.listener.onDoubleTap();
            return true;
        }

        public boolean onDoubleTapEvent(MotionEvent motionEvent) {
            return true;
        }

        public boolean onDown(MotionEvent motionEvent) {
            return true;
        }

        public void onLongPress(MotionEvent motionEvent) {
            super.onLongPress(motionEvent);
        }
    }

    public class mTouchListener11 implements OnTouchListener {
        public mTouchListener11() {
        }

        public boolean onTouch(View view, MotionEvent motionEvent) {
            int rawX = (int) motionEvent.getRawX();
            int rawY = (int) motionEvent.getRawY();
            LayoutParams layoutParams = (LayoutParams) AutofitTextRel.this.getLayoutParams();
            int action = motionEvent.getAction();
            if (action == 0) {
                if (AutofitTextRel.this.listener != null) {
                    AutofitTextRel.this.listener.onScaleDown(view);
                }
                AutofitTextRel.this.invalidate();
                AutofitTextRel autofitTextRel = AutofitTextRel.this;
                autofitTextRel.basex = rawX;
                autofitTextRel.basey = rawY;
                autofitTextRel.basew = autofitTextRel.getWidth();
                AutofitTextRel autofitTextRel2 = AutofitTextRel.this;
                autofitTextRel2.baseh = autofitTextRel2.getHeight();
                AutofitTextRel.this.getLocationOnScreen(new int[2]);
                AutofitTextRel autofitTextRel3 = AutofitTextRel.this;
                autofitTextRel3.margl = layoutParams.leftMargin;
                autofitTextRel3.margt = layoutParams.topMargin;
            } else if (action == 1) {
                AutofitTextRel autofitTextRel4 = AutofitTextRel.this;
                int unused = autofitTextRel4.f158wi = autofitTextRel4.getLayoutParams().width;
                AutofitTextRel autofitTextRel5 = AutofitTextRel.this;
                int unused2 = autofitTextRel5.f157he = autofitTextRel5.getLayoutParams().height;
                AutofitTextRel autofitTextRel6 = AutofitTextRel.this;
                int unused3 = autofitTextRel6.leftMargin = ((LayoutParams) autofitTextRel6.getLayoutParams()).leftMargin;
                AutofitTextRel autofitTextRel7 = AutofitTextRel.this;
                int unused4 = autofitTextRel7.topMargin = ((LayoutParams) autofitTextRel7.getLayoutParams()).topMargin;
                AutofitTextRel autofitTextRel8 = AutofitTextRel.this;
                String unused5 = autofitTextRel8.field_two = AutofitTextRel.this.leftMargin + "," + AutofitTextRel.this.topMargin;
                if (AutofitTextRel.this.listener != null) {
                    AutofitTextRel.this.listener.onScaleUp(view);
                }
            } else if (action == 2) {
                if (AutofitTextRel.this.listener != null) {
                    AutofitTextRel.this.listener.onScaleMove(view);
                }
                AutofitTextRel autofitTextRel9 = AutofitTextRel.this;
                float degrees = (float) Math.toDegrees(Math.atan2(rawY - autofitTextRel9.basey, rawX - autofitTextRel9.basex));
                if (degrees < 1.0f) {
                    degrees += 360.0f;
                }
                AutofitTextRel autofitTextRel10 = AutofitTextRel.this;
                int i = rawX - autofitTextRel10.basex;
                int i2 = rawY - autofitTextRel10.basey;
                int i3 = i2 * i2;
                int cos = (int) (Math.cos(Math.toRadians(degrees - AutofitTextRel.this.getRotation())) * Math.sqrt((i * i) + i3));
                int sin = (int) (Math.sin(Math.toRadians(degrees - AutofitTextRel.this.getRotation())) * Math.sqrt((cos * cos) + i3));
                AutofitTextRel autofitTextRel11 = AutofitTextRel.this;
                int i4 = (cos * 2) + autofitTextRel11.basew;
                int i5 = (sin * 2) + autofitTextRel11.baseh;
                if (i4 > autofitTextRel11.f23s) {
                    layoutParams.width = i4;
                    layoutParams.leftMargin = AutofitTextRel.this.margl - cos;
                }
                if (i5 > AutofitTextRel.this.f23s) {
                    layoutParams.height = i5;
                    layoutParams.topMargin = AutofitTextRel.this.margt - sin;
                }
                AutofitTextRel.this.setLayoutParams(layoutParams);
                if (!AutofitTextRel.this.bgDrawable.equals("0")) {
                    AutofitTextRel autofitTextRel12 = AutofitTextRel.this;
                    int unused6 = autofitTextRel12.f158wi = autofitTextRel12.getLayoutParams().width;
                    AutofitTextRel autofitTextRel13 = AutofitTextRel.this;
                    int unused7 = autofitTextRel13.f157he = autofitTextRel13.getLayoutParams().height;
                    AutofitTextRel autofitTextRel14 = AutofitTextRel.this;
                    autofitTextRel14.setBgDrawable(autofitTextRel14.bgDrawable);
                }
            }
            return true;
        }
    }

    public class rTouchListener1 implements OnTouchListener {
        public rTouchListener1() {
        }

        public boolean onTouch(View view, MotionEvent motionEvent) {
            int action = motionEvent.getAction();
            if (action == 0) {
                if (AutofitTextRel.this.listener != null) {
                    AutofitTextRel.this.listener.onRotateDown(view);
                }
                Rect rect = new Rect();
                ((View) view.getParent()).getGlobalVisibleRect(rect);
                AutofitTextRel.this.f154cX = rect.exactCenterX();
                AutofitTextRel.this.f155cY = rect.exactCenterY();
                AutofitTextRel.this.vAngle = ((View) view.getParent()).getRotation();
                AutofitTextRel autofitTextRel = AutofitTextRel.this;
                autofitTextRel.tAngle = (Math.atan2(autofitTextRel.f155cY - motionEvent.getRawY(), AutofitTextRel.this.f154cX - motionEvent.getRawX()) * 180.0d) / 3.141592653589793d;
                AutofitTextRel autofitTextRel2 = AutofitTextRel.this;
                autofitTextRel2.dAngle = autofitTextRel2.vAngle - autofitTextRel2.tAngle;
            } else if (action != 1) {
                if (action == 2) {
                    if (AutofitTextRel.this.listener != null) {
                        AutofitTextRel.this.listener.onRotateMove(view);
                    }
                    AutofitTextRel autofitTextRel3 = AutofitTextRel.this;
                    autofitTextRel3.angle = (Math.atan2(autofitTextRel3.f155cY - motionEvent.getRawY(), AutofitTextRel.this.f154cX - motionEvent.getRawX()) * 180.0d) / 3.141592653589793d;
                    AutofitTextRel autofitTextRel4 = AutofitTextRel.this;
                    ((View) view.getParent()).setRotation((float) (autofitTextRel4.angle + autofitTextRel4.dAngle));
                    ((View) view.getParent()).invalidate();
                    ((View) view.getParent()).requestLayout();
                }
            } else if (AutofitTextRel.this.listener != null) {
                AutofitTextRel.this.listener.onRotateUp(view);
            }
            return true;
        }
    }

}

