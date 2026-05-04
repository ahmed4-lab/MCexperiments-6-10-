package com.instabusiness.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.instabusiness.app.R;
import com.instabusiness.app.models.Message;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_SENT = 1;
    private static final int VIEW_RECV = 2;

    private final Context ctx;
    private final List<Message> messages;

    public MessageAdapter(Context ctx, List<Message> messages) {
        this.ctx = ctx;
        this.messages = messages;
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).isSent ? VIEW_SENT : VIEW_RECV;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_SENT) {
            View v = LayoutInflater.from(ctx).inflate(R.layout.item_message_sent, parent, false);
            return new MsgVH(v);
        } else {
            View v = LayoutInflater.from(ctx).inflate(R.layout.item_message_recv, parent, false);
            return new MsgVH(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message msg = messages.get(position);
        MsgVH h = (MsgVH) holder;
        h.tvText.setText(msg.text);
        h.tvTime.setText(msg.time);
    }

    @Override
    public int getItemCount() { return messages.size(); }

    public void addMessage(Message msg) {
        messages.add(msg);
        notifyItemInserted(messages.size() - 1);
    }

    static class MsgVH extends RecyclerView.ViewHolder {
        TextView tvText, tvTime;
        MsgVH(View v) {
            super(v);
            tvText = v.findViewById(R.id.tvMsgText);
            tvTime = v.findViewById(R.id.tvMsgTime);
        }
    }
}
