package com.instabusiness.app.activities;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.instabusiness.app.R;
import com.instabusiness.app.data.InfluencerData;
import com.instabusiness.app.models.Influencer;
import com.instabusiness.app.models.Message;
import com.instabusiness.app.utils.FormatUtils;
import com.instabusiness.app.utils.MessageStore;

public class ProfileActivity extends AppCompatActivity {

    private Influencer inf;
    private TextView tvHeartProfile;
    private static final String[] POST_EMOJIS = {"🍔","🏋️","💻","👗","🎮","✈️","💄","📸","🎬"};
    private static final int[] POST_BG_COLORS = {
        0xFFFFF8F0, 0xFFF0FFF8, 0xFFF0F4FF,
        0xFFFFF0F8, 0xFFF4F0FF, 0xFFF0F9FF,
        0xFFFFF5F0, 0xFFF7F7FB, 0xFFEEEEF5
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        int id = getIntent().getIntExtra("influencer_id", 0);
        inf = InfluencerData.getAll().get(id);

        tvHeartProfile = findViewById(R.id.tvHeartProfile);

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        populateProfile();
        setupButtons();
    }

    private void populateProfile() {
        // Avatar
        TextView tvAvatar = findViewById(R.id.tvProfileAvatar);
        int color = ContextCompat.getColor(this, inf.colorResId);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        tvAvatar.setBackground(circle);
        tvAvatar.setText(inf.initials);

        // Name / handle
        ((TextView) findViewById(R.id.tvProfileName)).setText(inf.name);
        ((TextView) findViewById(R.id.tvProfileHandle)).setText(inf.username + " · " + inf.location);

        // Badges
        LinearLayout llBadges = findViewById(R.id.llProfileBadges);
        llBadges.removeAllViews();
        addDomainPill(llBadges, inf.domain);
        if (inf.isVerified())   addBadge(llBadges, "✔ Verified",           R.color.green_soft, R.color.green);
        if (inf.isTrusted())    addBadge(llBadges, "🏆 Trusted · " + inf.dealsCompleted + " deals", R.color.amber_soft, R.color.amber);
        if (inf.engagement > 7) addBadge(llBadges, "⚡ High Engage",        R.color.accent_soft, R.color.accent);

        // Bio
        ((TextView) findViewById(R.id.tvProfileBio)).setText(inf.bio);

        // Tags
        LinearLayout llTags = findViewById(R.id.llProfileTags);
        llTags.removeAllViews();
        for (String tag : inf.tags) {
            addTagChip(llTags, "#" + tag);
        }

        // Stats
        ((TextView) findViewById(R.id.tvStatFollowers)).setText(inf.formatFollowers());
        ((TextView) findViewById(R.id.tvStatEngagement)).setText(FormatUtils.formatEngagement(inf.engagement));
        ((TextView) findViewById(R.id.tvStatAvgLikes)).setText(inf.formatAvgLikes());
        ((TextView) findViewById(R.id.tvStatDeals)).setText(String.valueOf(inf.dealsCompleted));

        // Pricing
        ((TextView) findViewById(R.id.tvPricePost)).setText(FormatUtils.formatPrice(inf.postPrice));
        ((TextView) findViewById(R.id.tvPriceReel)).setText(FormatUtils.formatPrice(inf.reelPrice));
        ((TextView) findViewById(R.id.tvPriceStory)).setText(FormatUtils.formatPrice(inf.storyPrice));

        // Posts grid (dummy)
        GridLayout gridPosts = findViewById(R.id.gridPosts);
        gridPosts.removeAllViews();
        for (int i = 0; i < 9; i++) {
            TextView post = new TextView(this);
            int sz = (int)(getResources().getDisplayMetrics().widthPixels * 0.25f);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width  = sz;
            lp.height = sz;
            lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            lp.setMargins(dp(3), dp(3), dp(3), dp(3));
            post.setLayoutParams(lp);
            post.setGravity(android.view.Gravity.CENTER);
            post.setText(POST_EMOJIS[i % POST_EMOJIS.length]);
            post.setTextSize(22f);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setColor(POST_BG_COLORS[i % POST_BG_COLORS.length]);
            bg.setCornerRadius(dp(14));
            post.setBackground(bg);
            gridPosts.addView(post);
        }

        // Heart
        updateHeart();
    }

    private void setupButtons() {
        // Heart / save
        tvHeartProfile.setOnClickListener(v -> {
            MessageStore.toggleLike(this, inf.id);
            updateHeart();
            boolean liked = MessageStore.isLiked(this, inf.id);
            Toast.makeText(this, liked ? "Saved ♥" : "Removed from saved", Toast.LENGTH_SHORT).show();
        });

        // Both collab buttons (top card + bottom bar)
        View.OnClickListener collabClick = v -> showCollabDialog();
        findViewById(R.id.btnRequestCollab).setOnClickListener(collabClick);
        findViewById(R.id.btnBottomCollab).setOnClickListener(collabClick);

        // Both message buttons
        View.OnClickListener msgClick = v -> openChat();
        findViewById(R.id.btnMessage).setOnClickListener(msgClick);
        findViewById(R.id.btnBottomMessage).setOnClickListener(msgClick);
    }

    private void updateHeart() {
        boolean liked = MessageStore.isLiked(this, inf.id);
        tvHeartProfile.setText(liked ? "♥" : "♡");
        tvHeartProfile.setTextColor(liked
            ? ContextCompat.getColor(this, R.color.rose)
            : ContextCompat.getColor(this, R.color.border2));
    }

    private void showCollabDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_collab, null);
        dialog.setContentView(view);

        // Make dialog full-width with rounded corners
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                (int)(getResources().getDisplayMetrics().widthPixels * 0.92f),
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        Spinner spinnerType   = view.findViewById(R.id.spinnerCampaignType);
        EditText etBudget     = view.findViewById(R.id.etCollabBudget);
        EditText etMsg        = view.findViewById(R.id.etCollabMessage);
        MaterialButton btnSend = view.findViewById(R.id.btnSendCollab);
        TextView btnClose     = view.findViewById(R.id.tvCloseCollab);

        // Setup campaign type spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
            this, R.array.campaign_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        btnClose.setOnClickListener(v -> dialog.dismiss());

        btnSend.setOnClickListener(v -> {
            String type   = spinnerType.getSelectedItem().toString();
            String budget = etBudget.getText().toString().trim();
            String msg    = etMsg.getText().toString().trim();

            if (msg.isEmpty()) msg = "Hi! I'd love to collaborate on a " + type + " campaign.";
            String fullMsg = "[" + type + " · ₹" + (budget.isEmpty() ? "0" : budget) + "] " + msg;

            Message message = new Message(fullMsg, true, FormatUtils.currentTime());
            MessageStore.addMessage(this, inf.id, message);

            // Simulate auto-reply after 2 sec
            scheduleAutoReply();

            dialog.dismiss();
            Toast.makeText(this, "Request sent! 🎉", Toast.LENGTH_SHORT).show();
            openChat();
        });

        dialog.show();
    }

    private void scheduleAutoReply() {
        String[] replies = {
            "Thanks for reaching out! This sounds like a great fit.",
            "I love the concept! Can you share more details about the product?",
            "Excited about this collab — what's your timeline?",
            "This aligns with my content well. Let's connect!",
            "Sounds interesting! Could you send a brief or product sample?"
        };
        String reply = replies[inf.id % replies.length];

        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            Message auto = new Message(reply, false, FormatUtils.currentTime());
            MessageStore.addMessage(this, inf.id, auto);
        }, 2500);
    }

    private void openChat() {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("influencer_id", inf.id);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private void addDomainPill(LinearLayout parent, String domain) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(6));
        tv.setLayoutParams(lp);
        tv.setText(domain);
        tv.setTextSize(12f);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setPadding(dp(12), dp(5), dp(12), dp(5));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(ContextCompat.getColor(this, R.color.accent_soft));
        bg.setStroke(dp(1), ContextCompat.getColor(this, R.color.accent));
        bg.setCornerRadius(dp(20));
        tv.setBackground(bg);
        tv.setTextColor(ContextCompat.getColor(this, R.color.accent));
        parent.addView(tv);
    }

    private void addBadge(LinearLayout parent, String text, int bgRes, int textRes) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(6));
        tv.setLayoutParams(lp);
        tv.setText(text);
        tv.setTextSize(11f);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setPadding(dp(8), dp(3), dp(8), dp(3));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(ContextCompat.getColor(this, bgRes));
        bg.setCornerRadius(dp(8));
        tv.setBackground(bg);
        tv.setTextColor(ContextCompat.getColor(this, textRes));
        parent.addView(tv);
    }

    private void addTagChip(LinearLayout parent, String tag) {
        TextView tv = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(dp(6));
        tv.setLayoutParams(lp);
        tv.setText(tag);
        tv.setTextSize(11f);
        tv.setPadding(dp(8), dp(3), dp(8), dp(3));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(ContextCompat.getColor(this, R.color.bg_off));
        bg.setCornerRadius(dp(6));
        tv.setBackground(bg);
        tv.setTextColor(ContextCompat.getColor(this, R.color.ink3));
        parent.addView(tv);
    }

    private int dp(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
