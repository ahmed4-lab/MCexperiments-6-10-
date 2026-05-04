package com.instabusiness.app.activities;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.instabusiness.app.R;
import com.instabusiness.app.data.InfluencerData;

public class MainActivity extends AppCompatActivity {

    private EditText etSearch;

    private static final String[][] CATEGORIES = {
        {"Food",    "🍔", "Food & Restaurants"},
        {"Fitness", "🏋️", "Fitness & Health"},
        {"Tech",    "💻", "Tech & Gadgets"},
        {"Fashion", "👗", "Fashion & Lifestyle"},
        {"Gaming",  "🎮", "Gaming"},
        {"Travel",  "✈️", "Travel"},
        {"Beauty",  "💄", "Beauty"},
        {"All",     "✨", "All Creators"},
    };

    private static final int[][] CAT_BG_COLORS = {
        {0xFFFFF8F0}, {0xFFF0FFF8}, {0xFFF0F4FF}, {0xFFFFF0F8},
        {0xFFF4F0FF}, {0xFFF0F9FF}, {0xFFFFF5F0}, {0xFFF7F7FB},
    };

    private static final String[][] VALUE_PROPS = {
        {"🎯", "Fit over follower count",
            "We surface creators whose audience matches your customer — not just anyone with big numbers."},
        {"⚡", "Real pricing, upfront",
            "No DM ping-pong. Every creator lists their rates so you can plan campaigns instantly."},
        {"🔍", "Deep discovery filters",
            "Filter by engagement rate, niche, location, and audience size. Go beyond vanity metrics."},
        {"💬", "Direct conversations",
            "Message creators, send briefs, and manage collabs — all inside InstaBusiness."},
    };

    private static final String[] QUICK_TAGS = {"food", "fitness", "tech", "fashion", "gaming", "travel", "beauty"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearch = findViewById(R.id.etSearch);

        // Search button
        ((MaterialButton) findViewById(R.id.btnSearch)).setOnClickListener(v -> launchSearch(""));

        // Search via keyboard
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                launchSearch(etSearch.getText().toString().trim());
                return true;
            }
            return false;
        });

        // Inbox button
        ((MaterialButton) findViewById(R.id.btnNavInbox)).setOnClickListener(v -> {
            startActivity(new Intent(this, InboxActivity.class));
        });

        // See all
        findViewById(R.id.tvSeeAll).setOnClickListener(v -> launchSearch(""));

        // Build quick filter pills
        buildQuickFilters();

        // Build category grid
        buildCategoryGrid();

        // Build value props
        buildValueProps();
    }

    private void buildQuickFilters() {
        LinearLayout ll = findViewById(R.id.llQuickFilters);
        for (String tag : QUICK_TAGS) {
            TextView pill = new TextView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMarginEnd(dp(8));
            pill.setLayoutParams(lp);
            pill.setText(tag.substring(0, 1).toUpperCase() + tag.substring(1));
            pill.setTextSize(13f);
            pill.setTextColor(0xCCFFFFFF);
            pill.setPadding(dp(14), dp(6), dp(14), dp(6));

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setColor(0x22FFFFFF);
            bg.setStroke(dp(1), 0x44FFFFFF);
            bg.setCornerRadius(dp(20));
            pill.setBackground(bg);

            pill.setOnClickListener(v -> {
                launchSearch(tag);
            });
            ll.addView(pill);
        }
    }

    private void buildCategoryGrid() {
        GridLayout grid = findViewById(R.id.gridCategories);
        grid.removeAllViews();

        for (int i = 0; i < CATEGORIES.length; i++) {
            final String domain = CATEGORIES[i][0];
            final String icon   = CATEGORIES[i][1];
            final String label  = CATEGORIES[i][2];
            final int bgColor   = CAT_BG_COLORS[i][0];

            // Count creators
            long count = InfluencerData.getAll().stream()
                .filter(inf -> domain.equals("All") || inf.domain.equals(domain))
                .count();

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(android.view.Gravity.CENTER);
            card.setPadding(dp(12), dp(16), dp(12), dp(16));

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setColor(bgColor);
            bg.setStroke(dp(1), 0x1A000000);
            bg.setCornerRadius(dp(20));
            card.setBackground(bg);

            // Icon
            TextView tvIcon = new TextView(this);
            tvIcon.setText(icon);
            tvIcon.setTextSize(28f);
            tvIcon.setGravity(android.view.Gravity.CENTER);
            card.addView(tvIcon);

            // Label
            TextView tvLabel = new TextView(this);
            tvLabel.setText(label);
            tvLabel.setTextSize(12f);
            tvLabel.setTextColor(ContextCompat.getColor(this, R.color.ink));
            tvLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            tvLabel.setGravity(android.view.Gravity.CENTER);
            tvLabel.setPadding(0, dp(6), 0, dp(2));
            card.addView(tvLabel);

            // Count
            TextView tvCount = new TextView(this);
            tvCount.setText(count + " creators");
            tvCount.setTextSize(11f);
            tvCount.setTextColor(ContextCompat.getColor(this, R.color.ink3));
            tvCount.setGravity(android.view.Gravity.CENTER);
            card.addView(tvCount);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, ResultsActivity.class);
                intent.putExtra("domain", domain.equals("All") ? "" : domain);
                intent.putExtra("query", "");
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width  = 0;
            lp.height = GridLayout.LayoutParams.WRAP_CONTENT;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));
            card.setLayoutParams(lp);
            grid.addView(card);
        }
    }

    private void buildValueProps() {
        LinearLayout container = findViewById(R.id.llValueProps);
        container.removeAllViews();

        for (String[] prop : VALUE_PROPS) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(20), dp(20), dp(20), dp(20));

            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setColor(ContextCompat.getColor(this, R.color.bg_white));
            bg.setStroke(dp(1), ContextCompat.getColor(this, R.color.border));
            bg.setCornerRadius(dp(20));
            card.setBackground(bg);

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardLp.setMargins(0, 0, 0, dp(12));
            card.setLayoutParams(cardLp);

            // Icon
            TextView tvIcon = new TextView(this);
            tvIcon.setText(prop[0]);
            tvIcon.setTextSize(22f);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                dp(44), dp(44)
            );
            iconLp.bottomMargin = dp(14);

            GradientDrawable iconBg = new GradientDrawable();
            iconBg.setShape(GradientDrawable.RECTANGLE);
            iconBg.setColor(ContextCompat.getColor(this, R.color.bg_off));
            iconBg.setCornerRadius(dp(14));
            tvIcon.setBackground(iconBg);
            tvIcon.setGravity(android.view.Gravity.CENTER);
            tvIcon.setLayoutParams(iconLp);
            card.addView(tvIcon);

            // Title
            TextView tvTitle = new TextView(this);
            tvTitle.setText(prop[1]);
            tvTitle.setTextSize(17f);
            tvTitle.setTextColor(ContextCompat.getColor(this, R.color.ink));
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            titleLp.bottomMargin = dp(6);
            tvTitle.setLayoutParams(titleLp);
            card.addView(tvTitle);

            // Body
            TextView tvBody = new TextView(this);
            tvBody.setText(prop[2]);
            tvBody.setTextSize(14f);
            tvBody.setTextColor(ContextCompat.getColor(this, R.color.ink3));
            tvBody.setLineSpacing(0, 1.5f);
            card.addView(tvBody);

            container.addView(card);
        }
    }

    private void launchSearch(String query) {
        Intent intent = new Intent(this, ResultsActivity.class);
        intent.putExtra("query", query);
        intent.putExtra("domain", "");
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private int dp(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
