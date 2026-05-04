package com.instabusiness.app.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.instabusiness.app.R;
import com.instabusiness.app.models.Influencer;
import com.instabusiness.app.utils.FormatUtils;
import com.instabusiness.app.utils.MessageStore;

import java.util.List;

public class InfluencerAdapter extends RecyclerView.Adapter<InfluencerAdapter.VH> {

    public interface OnInfluencerClick {
        void onCardClick(Influencer inf, int position);
        void onHeartClick(Influencer inf, int position);
    }

    private final Context ctx;
    private List<Influencer> data;
    private final OnInfluencerClick listener;

    public InfluencerAdapter(Context ctx, List<Influencer> data, OnInfluencerClick listener) {
        this.ctx = ctx;
        this.data = data;
        this.listener = listener;
    }

    public void updateData(List<Influencer> newData) {
        this.data = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_influencer_card, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Influencer inf = data.get(position);

        // Avatar circle
        int color = ContextCompat.getColor(ctx, inf.colorResId);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        h.tvAvatar.setBackground(circle);
        h.tvAvatar.setText(inf.initials);

        // Name / handle
        h.tvName.setText(inf.name);
        h.tvHandle.setText(inf.username);

        // Domain badge
        h.tvDomain.setText(inf.domain);
        int[] domainColors = getDomainColors(inf.domain);
        GradientDrawable domainBg = new GradientDrawable();
        domainBg.setShape(GradientDrawable.RECTANGLE);
        domainBg.setColor(domainColors[0]);
        domainBg.setCornerRadius(8f * ctx.getResources().getDisplayMetrics().density);
        h.tvDomain.setBackground(domainBg);
        h.tvDomain.setTextColor(domainColors[1]);

        // Stats
        h.tvFollowers.setText(inf.formatFollowers());
        h.tvEngagement.setText(FormatUtils.formatEngagement(inf.engagement));
        h.tvLocation.setText(inf.locationShort());

        // Heart
        boolean liked = MessageStore.isLiked(ctx, inf.id);
        h.tvHeart.setText(liked ? "♥" : "♡");
        h.tvHeart.setTextColor(liked
            ? ContextCompat.getColor(ctx, R.color.rose)
            : ContextCompat.getColor(ctx, R.color.border2));

        // Badges
        h.llBadges.removeAllViews();
        if (position < 5) addBadge(h.llBadges, "🔥 Top Pick", R.color.rose_soft, R.color.rose);
        if (inf.engagement > 7) addBadge(h.llBadges, "⚡ High Engage", R.color.accent_soft, R.color.accent);
        if (inf.isVerified())   addBadge(h.llBadges, "✔ Verified", R.color.green_soft, R.color.green);
        if (inf.isTrusted())    addBadge(h.llBadges, "🏆 Trusted", R.color.amber_soft, R.color.amber);

        // Pricing
        h.llPricing.removeAllViews();
        addPriceTag(h.llPricing, "Post " + FormatUtils.formatPrice(inf.postPrice));
        addPriceTag(h.llPricing, "Reel " + FormatUtils.formatPrice(inf.reelPrice));
        addPriceTag(h.llPricing, "Story " + FormatUtils.formatPrice(inf.storyPrice));

        // Tags
        h.llTags.removeAllViews();
        for (String tag : inf.tags) {
            addTagChip(h.llTags, "#" + tag);
        }

        // Click listeners
        h.itemView.setOnClickListener(v -> listener.onCardClick(inf, position));
        h.tvHeart.setOnClickListener(v -> listener.onHeartClick(inf, position));
    }

    @Override
    public int getItemCount() { return data.size(); }

    // ── helpers ──────────────────────────────────────────────────────────────

    private void addBadge(LinearLayout parent, String text, int bgColorRes, int textColorRes) {
        TextView tv = new TextView(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMarginEnd(dp(6));
        tv.setLayoutParams(lp);

        float r = dp(8);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(ContextCompat.getColor(ctx, bgColorRes));
        bg.setCornerRadius(r);
        tv.setBackground(bg);
        tv.setPadding(dp(8), dp(3), dp(8), dp(3));
        tv.setText(text);
        tv.setTextSize(10f);
        tv.setTextColor(ContextCompat.getColor(ctx, textColorRes));
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        parent.addView(tv);
    }

    private void addPriceTag(LinearLayout parent, String text) {
        TextView tv = new TextView(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMarginEnd(dp(6));
        lp.bottomMargin = dp(4);
        tv.setLayoutParams(lp);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(ContextCompat.getColor(ctx, R.color.bg_off));
        bg.setCornerRadius(dp(10));
        tv.setBackground(bg);
        tv.setPadding(dp(10), dp(5), dp(10), dp(5));
        tv.setText(text);
        tv.setTextSize(11f);
        tv.setTextColor(ContextCompat.getColor(ctx, R.color.ink2));
        parent.addView(tv);
    }

    private void addTagChip(LinearLayout parent, String text) {
        TextView tv = new TextView(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lp.setMarginEnd(dp(5));
        tv.setLayoutParams(lp);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(ContextCompat.getColor(ctx, R.color.bg_off));
        bg.setCornerRadius(dp(6));
        tv.setBackground(bg);
        tv.setPadding(dp(8), dp(3), dp(8), dp(3));
        tv.setText(text);
        tv.setTextSize(11f);
        tv.setTextColor(ContextCompat.getColor(ctx, R.color.ink3));
        parent.addView(tv);
    }

    private int[] getDomainColors(String domain) {
        // returns [bgColor, textColor] as ARGB int
        switch (domain) {
            case "Food":    return new int[]{0xFFFFF8F0, 0xFFC0392B};
            case "Fitness": return new int[]{0xFFF0FFF8, 0xFF00B67A};
            case "Tech":    return new int[]{0xFFF0F4FF, 0xFF0057FF};
            case "Fashion": return new int[]{0xFFFFF0F8, 0xFFEC4899};
            case "Gaming":  return new int[]{0xFFF4F0FF, 0xFF7C3AED};
            case "Travel":  return new int[]{0xFFF0F9FF, 0xFF0891B2};
            case "Beauty":  return new int[]{0xFFFFF5F0, 0xFFF97316};
            default:        return new int[]{0xFFEEEEF5, 0xFF8888AA};
        }
    }

    private int dp(int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvName, tvHandle, tvDomain, tvHeart;
        TextView tvFollowers, tvEngagement, tvLocation;
        LinearLayout llBadges, llPricing, llTags;

        VH(View v) {
            super(v);
            tvAvatar     = v.findViewById(R.id.tvAvatar);
            tvName       = v.findViewById(R.id.tvName);
            tvHandle     = v.findViewById(R.id.tvHandle);
            tvDomain     = v.findViewById(R.id.tvDomain);
            tvHeart      = v.findViewById(R.id.tvHeart);
            tvFollowers  = v.findViewById(R.id.tvFollowers);
            tvEngagement = v.findViewById(R.id.tvEngagement);
            tvLocation   = v.findViewById(R.id.tvLocation);
            llBadges     = v.findViewById(R.id.llBadges);
            llPricing    = v.findViewById(R.id.llPricing);
            llTags       = v.findViewById(R.id.llTags);
        }
    }
}
