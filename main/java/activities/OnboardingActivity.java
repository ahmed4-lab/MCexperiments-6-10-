package com.instabusiness.app.activities;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.instabusiness.app.R;
import com.instabusiness.app.utils.AppPrefs;

public class OnboardingActivity extends AppCompatActivity {

    private int currentStep = 0;
    private String selectedBizType = "";
    private String selectedGoal = "";

    private LinearLayout[] stepPanels = new LinearLayout[4];
    private View[] dots = new View[4];
    private View progressFill;

    private EditText etBrandName, etBrandCity, etBrandBudget, etEmail, etPassword;
    private GridLayout gridBizTypes, gridGoals;

    private static final String[] BIZ_TYPES = {
        "🍕 Restaurant/F&B", "👗 Fashion Brand", "💻 SaaS/App",
        "🏋️ Fitness/Wellness", "🛒 E-commerce", "🎮 Gaming",
        "💄 Beauty/Skincare", "✈️ Travel/Hospitality"
    };

    private static final String[] GOALS = {
        "🚀 Product Launch", "📍 Store Visits",
        "📱 App Installs", "📣 Brand Awareness",
        "🎬 Content Creation", "💰 Sales & Revenue"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        // Bind panels
        stepPanels[0] = findViewById(R.id.stepPanel0);
        stepPanels[1] = findViewById(R.id.stepPanel1);
        stepPanels[2] = findViewById(R.id.stepPanel2);
        stepPanels[3] = findViewById(R.id.stepPanel3);

        // Bind dots
        dots[0] = findViewById(R.id.dot0);
        dots[1] = findViewById(R.id.dot1);
        dots[2] = findViewById(R.id.dot2);
        dots[3] = findViewById(R.id.dot3);

        progressFill = findViewById(R.id.progressFill);

        // Bind inputs
        etBrandName   = findViewById(R.id.etBrandName);
        etBrandCity   = findViewById(R.id.etBrandCity);
        etBrandBudget = findViewById(R.id.etBrandBudget);
        etEmail       = findViewById(R.id.etEmail);
        etPassword    = findViewById(R.id.etPassword);

        gridBizTypes = findViewById(R.id.gridBizTypes);
        gridGoals    = findViewById(R.id.gridGoals);

        // Build grids
        buildBizTypeGrid();
        buildGoalGrid();

        // Button listeners
        ((MaterialButton) findViewById(R.id.btnStep0Next)).setOnClickListener(v -> {
            if (TextUtils.isEmpty(selectedBizType)) {
                toast("Please select your business type");
                return;
            }
            gotoStep(1);
        });

        ((MaterialButton) findViewById(R.id.btnStep1Next)).setOnClickListener(v -> {
            if (TextUtils.isEmpty(etBrandName.getText())) {
                toast("Please enter your brand name");
                return;
            }
            gotoStep(2);
        });

        ((MaterialButton) findViewById(R.id.btnStep1Back)).setOnClickListener(v -> gotoStep(0));

        ((MaterialButton) findViewById(R.id.btnStep2Next)).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pw    = etPassword.getText().toString().trim();
            if (TextUtils.isEmpty(email) || !email.contains("@")) {
                toast("Please enter a valid email");
                return;
            }
            if (pw.length() < 6) {
                toast("Password must be at least 6 characters");
                return;
            }
            gotoStep(3);
        });

        ((MaterialButton) findViewById(R.id.btnStep2Back)).setOnClickListener(v -> gotoStep(1));

        ((MaterialButton) findViewById(R.id.btnStep3Finish)).setOnClickListener(v -> {
            if (TextUtils.isEmpty(selectedGoal)) {
                toast("Please select a campaign goal");
                return;
            }
            finishOnboarding();
        });

        ((MaterialButton) findViewById(R.id.btnStep3Back)).setOnClickListener(v -> gotoStep(2));

        updateProgress();
    }

    private void buildBizTypeGrid() {
        gridBizTypes.removeAllViews();
        for (String type : BIZ_TYPES) {
            TextView tv = makeCatButton(type);
            tv.setOnClickListener(v -> {
                selectedBizType = type;
                refreshBizGrid();
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width  = 0;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));
            tv.setLayoutParams(lp);
            gridBizTypes.addView(tv);
        }
    }

    private void refreshBizGrid() {
        for (int i = 0; i < gridBizTypes.getChildCount(); i++) {
            TextView tv = (TextView) gridBizTypes.getChildAt(i);
            boolean selected = tv.getText().toString().equals(selectedBizType);
            tv.setBackground(selected
                ? ContextCompat.getDrawable(this, R.drawable.bg_business_cat_selected)
                : ContextCompat.getDrawable(this, R.drawable.bg_business_cat));
            tv.setTextColor(selected ? 0xFFFFFFFF : 0x99AAAACC);
        }
    }

    private void buildGoalGrid() {
        gridGoals.removeAllViews();
        for (String goal : GOALS) {
            TextView tv = makeCatButton(goal);
            tv.setOnClickListener(v -> {
                selectedGoal = goal;
                refreshGoalGrid();
            });
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width  = 0;
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));
            tv.setLayoutParams(lp);
            gridGoals.addView(tv);
        }
    }

    private void refreshGoalGrid() {
        for (int i = 0; i < gridGoals.getChildCount(); i++) {
            TextView tv = (TextView) gridGoals.getChildAt(i);
            boolean selected = tv.getText().toString().equals(selectedGoal);
            tv.setBackground(selected
                ? ContextCompat.getDrawable(this, R.drawable.bg_business_cat_selected)
                : ContextCompat.getDrawable(this, R.drawable.bg_business_cat));
            tv.setTextColor(selected ? 0xFFFFFFFF : 0x99AAAACC);
        }
    }

    private TextView makeCatButton(String label) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(13f);
        tv.setTextColor(0x99AAAACC);
        tv.setPadding(dp(12), dp(10), dp(12), dp(10));
        tv.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_business_cat));
        tv.setGravity(android.view.Gravity.CENTER);
        tv.setLineSpacing(0, 1.2f);
        return tv;
    }

    private void gotoStep(int step) {
        // Hide all panels
        for (LinearLayout panel : stepPanels) panel.setVisibility(View.GONE);
        // Show target
        stepPanels[step].setVisibility(View.VISIBLE);
        currentStep = step;
        updateProgress();

        // Animate panel in
        stepPanels[step].setAlpha(0f);
        stepPanels[step].setTranslationX(30f * getResources().getDisplayMetrics().density);
        stepPanels[step].animate()
            .alpha(1f).translationX(0f)
            .setDuration(300)
            .setInterpolator(new android.view.animation.DecelerateInterpolator())
            .start();
    }

    private void updateProgress() {
        // Update dots
        for (int i = 0; i < dots.length; i++) {
            ViewGroup.LayoutParams lp = dots[i].getLayoutParams();
            if (i == currentStep) {
                lp.width = dp(24);
                dots[i].setBackgroundColor(0xFFFFFFFF);
            } else if (i < currentStep) {
                lp.width = dp(6);
                dots[i].setBackgroundColor(0x88FFFFFF);
            } else {
                lp.width = dp(6);
                dots[i].setBackgroundColor(0x44FFFFFF);
            }
            dots[i].setLayoutParams(lp);
        }

        // Update progress bar width
        float pct = (currentStep + 1) / 4f;
        progressFill.post(() -> {
            View track = findViewById(R.id.progressTrack);
            if (track != null) {
                ViewGroup.LayoutParams lp = progressFill.getLayoutParams();
                lp.width = (int) (track.getWidth() * pct);
                progressFill.setLayoutParams(lp);
            }
        });
    }

    private void finishOnboarding() {
        AppPrefs.setOnboarded(
            this,
            etBrandName.getText().toString().trim(),
            etBrandCity.getText().toString().trim(),
            selectedBizType,
            selectedGoal
        );

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    private int dp(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
