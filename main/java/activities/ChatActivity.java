package com.instabusiness.app.activities;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.instabusiness.app.R;
import com.instabusiness.app.adapters.MessageAdapter;
import com.instabusiness.app.data.InfluencerData;
import com.instabusiness.app.models.Influencer;
import com.instabusiness.app.models.Message;
import com.instabusiness.app.utils.FormatUtils;
import com.instabusiness.app.utils.MessageStore;

import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private Influencer inf;
    private RecyclerView rv;
    private MessageAdapter adapter;
    private EditText etInput;
    private List<Message> messages;
    private LinearLayoutManager llm;

    private static final String[] AUTO_REPLIES = {
        "Thanks for reaching out! This sounds like a great fit.",
        "I love the concept! Can you share more details about the product?",
        "Excited about this collab — what's your timeline?",
        "This aligns with my content really well. Let's connect!",
        "Sounds interesting! Could you send a brief or product sample?",
        "I'm open to this! My audience will definitely resonate.",
        "Great! I usually respond within 24 hours. Looking forward to it!"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        int id = getIntent().getIntExtra("influencer_id", 0);
        inf = InfluencerData.getAll().get(id);

        // Back
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Header avatar + name
        TextView tvAvatar = findViewById(R.id.tvChatAvatar);
        int color = ContextCompat.getColor(this, inf.colorResId);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        tvAvatar.setBackground(circle);
        tvAvatar.setText(inf.initials);
        ((TextView) findViewById(R.id.tvChatName)).setText(inf.name);

        // RecyclerView
        rv  = findViewById(R.id.rvMessages);
        llm = new LinearLayoutManager(this);
        llm.setStackFromEnd(true);
        rv.setLayoutManager(llm);

        messages = MessageStore.getMessages(this, inf.id);
        adapter  = new MessageAdapter(this, messages);
        rv.setAdapter(adapter);
        scrollToBottom();

        // Input
        etInput = findViewById(R.id.etChatInput);
        etInput.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN) {
                sendMessage();
                return true;
            }
            return false;
        });

        ((MaterialButton) findViewById(R.id.btnSend)).setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String text = etInput.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Please type a message", Toast.LENGTH_SHORT).show();
            return;
        }

        String time = FormatUtils.currentTime();
        Message sent = new Message(text, true, time);
        MessageStore.addMessage(this, inf.id, sent);
        adapter.addMessage(sent);
        etInput.setText("");
        scrollToBottom();

        // Auto-reply with delay
        String reply = AUTO_REPLIES[inf.id % AUTO_REPLIES.length];
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            String rtime = FormatUtils.currentTime();
            Message recv = new Message(reply, false, rtime);
            MessageStore.addMessage(this, inf.id, recv);
            adapter.addMessage(recv);
            scrollToBottom();
        }, 1200 + (long)(Math.random() * 1000));
    }

    private void scrollToBottom() {
        rv.post(() -> {
            if (adapter.getItemCount() > 0) {
                rv.smoothScrollToPosition(adapter.getItemCount() - 1);
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
