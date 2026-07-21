package com.mercusuar.alvinbasari.custom;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.mercusuar.alvinbasari.R;

public class CurvedBottomNavigationView extends FrameLayout {

    private Path mPath;
    private Paint mPaint;
    private int mCurveRadius = 100; // Wider curve radius for smoother appearance
    private int mCircleRadius = 128 / 2; // Original proportional circle

    private PointF mFirstCurveStartPoint = new PointF();
    private PointF mFirstCurveEndPoint = new PointF();
    private PointF mFirstCurveControlPoint1 = new PointF();
    private PointF mFirstCurveControlPoint2 = new PointF();

    private PointF mSecondCurveStartPoint = new PointF();
    private PointF mSecondCurveEndPoint = new PointF();
    private PointF mSecondCurveControlPoint1 = new PointF();
    private PointF mSecondCurveControlPoint2 = new PointF();

    public int mNavigationBarWidth;
    public int mNavigationBarHeight;

    private int mSelectedItemIndex = 1; // Default Home (1)
    private int mCount = 3; // Total items

    private ImageView circleView;
    private LinearLayout iconsContainer;
    
    // Hardcoded titles for simplicity matching the icons
    private String[] mTitles = {"Contact", "Home", "Profile"}; 

    private OnItemSelectedListener listener;

    public CurvedBottomNavigationView(@NonNull Context context) {
        super(context);
        init();
    }

    public CurvedBottomNavigationView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CurvedBottomNavigationView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        mPath = new Path();
        mPaint = new Paint();
        mPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        mPaint.setColor(ContextCompat.getColor(getContext(), R.color.colorPrimary)); // Primary color background
        setBackgroundColor(Color.TRANSPARENT);
        
        // Disable clipping to allow circle to poke out
        setClipChildren(false);
        setClipToPadding(false);

        // Setup Floating Circle (icon only)
        circleView = new ImageView(getContext());
        LayoutParams circleParams = new LayoutParams(mCircleRadius * 2, mCircleRadius * 2);
        circleParams.gravity = Gravity.TOP; 
        circleView.setLayoutParams(circleParams);
        circleView.setBackgroundResource(R.drawable.circle_background_blue);
        circleView.setPadding(20, 20, 20, 20);
        circleView.setImageResource(R.drawable.ic_home_nav);
        circleView.setColorFilter(Color.WHITE);
        circleView.setElevation(10);
        addView(circleView);

        // Setup Icons Container (for non-selected items)
        iconsContainer = new LinearLayout(getContext());
        LayoutParams iconsContainerParams = new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        iconsContainerParams.topMargin = mCurveRadius / 2; 
        iconsContainer.setLayoutParams(iconsContainerParams);
        iconsContainer.setOrientation(LinearLayout.HORIZONTAL);
        iconsContainer.setClipChildren(false);
        addView(iconsContainer);
    }
    
    public void addItems(int[] icons, String[] titles) {
        iconsContainer.removeAllViews();
        mCount = icons.length;
        mTitles = titles;
        
        for (int i = 0; i < mCount; i++) {
            int finalI = i;
            
            LinearLayout itemLayout = new LinearLayout(getContext());
            itemLayout.setOrientation(LinearLayout.VERTICAL);
            itemLayout.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
            itemLayout.setLayoutParams(params);

            ImageView icon = new ImageView(getContext());
            int iconSize = (int) (24 * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(iconSize, iconSize);
            icon.setLayoutParams(iconParams);
            icon.setImageResource(icons[i]);
            icon.setColorFilter(Color.WHITE); // White icons for dark background
            
            TextView text = new TextView(getContext());
            text.setText(titles[i]);
            text.setTextSize(12);
            text.setTextColor(Color.WHITE); // White text for dark background
            text.setGravity(Gravity.CENTER);
            
            itemLayout.addView(icon);
            itemLayout.addView(text);

            if (i == mSelectedItemIndex) {
                 // If selected, hide icon (it's in circle) but keep text visible with white color
                 icon.setVisibility(INVISIBLE);
                 text.setTextColor(Color.WHITE);
            }

            itemLayout.setOnClickListener(v -> {
                if (listener != null) listener.onItemSelected(finalI);
                selectItem(finalI);
            });
            iconsContainer.addView(itemLayout);
        }
    }
    
    public void setSelectedItem(int index) {
        selectItem(index);
    }

    private void selectItem(int index) {
        if (index == mSelectedItemIndex) return;

        int oldIndex = mSelectedItemIndex;
        mSelectedItemIndex = index;

        // Restore old item (Show icon, reset text color)
        LinearLayout oldItem = (LinearLayout) iconsContainer.getChildAt(oldIndex);
        oldItem.getChildAt(0).setVisibility(VISIBLE); // Icon
        ((TextView) oldItem.getChildAt(1)).setTextColor(Color.WHITE); // Text

        // Update new item (Hide icon, keep text white)
        LinearLayout newItem = (LinearLayout) iconsContainer.getChildAt(mSelectedItemIndex);
        newItem.getChildAt(0).setVisibility(INVISIBLE); // Icon
        ((TextView) newItem.getChildAt(1)).setTextColor(Color.WHITE); // Text
        
        // Update circle icon
        int[] icons = {R.drawable.ic_contact, R.drawable.ic_home_nav, R.drawable.ic_account}; 
        if (index < icons.length) {
            circleView.setImageResource(icons[index]);
        }
        
        invalidate(); // Redraw curve
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        mNavigationBarWidth = w;
        mNavigationBarHeight = h;
        
        // Trigger initial layout of circle
        // Just invalidate to ensure draw happens with correct width
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        if (mCount == 0 || mNavigationBarWidth == 0) return;

        mPath.reset();
        mPath.moveTo(0, 0);

        // Calculate curve position
        int itemWidth = mNavigationBarWidth / mCount;
        int centerX = (itemWidth * mSelectedItemIndex) + (itemWidth / 2);

        // Construct the curve
        // Start point
        mFirstCurveStartPoint.set((mNavigationBarWidth * mSelectedItemIndex) / mCount, 0);
        mFirstCurveEndPoint.set(centerX, mCurveRadius + (mCurveRadius / 4)); // Shallower curve for more text space
        mSecondCurveStartPoint = mFirstCurveEndPoint;
        mSecondCurveEndPoint.set((mNavigationBarWidth * (mSelectedItemIndex + 1)) / mCount, 0);

        // Smoother control points for more elegant curve
        mFirstCurveControlPoint1.set(mFirstCurveStartPoint.x + (mCurveRadius), mFirstCurveStartPoint.y);
        mFirstCurveControlPoint2.set(mFirstCurveEndPoint.x - (mCurveRadius), mFirstCurveEndPoint.y);

        mSecondCurveControlPoint1.set(mSecondCurveStartPoint.x + (mCurveRadius), mSecondCurveStartPoint.y);
        mSecondCurveControlPoint2.set(mSecondCurveEndPoint.x - (mCurveRadius), mSecondCurveEndPoint.y);

        // Draw rest of path
        mPath.lineTo(mFirstCurveStartPoint.x, mFirstCurveStartPoint.y);
        mPath.cubicTo(mFirstCurveControlPoint1.x, mFirstCurveControlPoint1.y,
                mFirstCurveControlPoint2.x, mFirstCurveControlPoint2.y,
                mFirstCurveEndPoint.x, mFirstCurveEndPoint.y);

        mPath.cubicTo(mSecondCurveControlPoint1.x, mSecondCurveControlPoint1.y,
                mSecondCurveControlPoint2.x, mSecondCurveControlPoint2.y,
                mSecondCurveEndPoint.x, mSecondCurveEndPoint.y);

        mPath.lineTo(mNavigationBarWidth, 0);
        mPath.lineTo(mNavigationBarWidth, mNavigationBarHeight);
        mPath.lineTo(0, mNavigationBarHeight);
        mPath.close();

        canvas.drawPath(mPath, mPaint);
        
        // Position circle
        float circleX = centerX - mCircleRadius;
        float circleY = -mCircleRadius / 2;
        circleView.setX(circleX);
        circleView.setY(circleY);
    }

    public interface OnItemSelectedListener {
        void onItemSelected(int index);
    }

    public void setOnItemSelectedListener(OnItemSelectedListener listener) {
        this.listener = listener;
    }
}
