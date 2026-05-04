package com.instabusiness.app.adapters;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.instabusiness.app.R;
import com.instabusiness.app.models.Influencer;
import com.instabusiness.app.utils.MessageStore;

import java.util.List;

public class ConversationAdapter extends RecyclerView.Adapter<ConversationAdapter.VH> {

    public interface OnConvClick {
        void onClick(Influencer inf);
    }

    private final Context ctx;
    private final List<Influencer> data;
    private final OnConvClick listener;

    public ConversationAdapter(Context ctx, List<Influencer> data, OnConvClick listener) {
        this.ctx = ctx;
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_conversation, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Influencer inf = data.get(position);

        // Avatar
        int color = ContextCompat.getColor(ctx, inf.colorResId);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        h.tvAvatar.setBackground(circle);
        h.tvAvatar.setText(inf.initials);

        h.tvName.setText(inf.name);
        h.tvPreview.setText(MessageStore.getLastMessageText(ctx, inf.id));
        h.tvTime.setText(MessageStore.getLastMessageTime(ctx, inf.id));

        h.itemView.setOnClickListener(v -> listener.onClick(inf));
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvName, tvPreview, tvTime;
        VH(View v) {
            super(v);
            tvAvatar  = v.findViewById(R.id.tvConvAvatar);
            tvName    = v.findViewById(R.id.tvConvName);
            tvPreview = v.findViewById(R.id.tvConvPreview);
            tvTime    = v.findViewById(R.id.tvConvTime);
        }
    }
}
