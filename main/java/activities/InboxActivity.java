package com.instabusiness.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.instabusiness.app.R;
import com.instabusiness.app.adapters.ConversationAdapter;
import com.instabusiness.app.data.InfluencerData;
import com.instabusiness.app.models.Influencer;
import com.instabusiness.app.utils.MessageStore;

import java.util.ArrayList;
import java.util.List;

public class InboxActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inbox);

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        loadConversations();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh when returning from chat
        loadConversations();
    }

    private void loadConversations() {
        RecyclerView rv    = findViewById(R.id.rvConversations);
        LinearLayout empty = findViewById(R.id.llInboxEmpty);

        List<Integer> ids = MessageStore.getConversationIds(this);
        List<Influencer> convInfluencers = new ArrayList<>();

        for (int id : ids) {
            if (id >= 0 && id < InfluencerData.getAll().size()) {
                convInfluencers.add(InfluencerData.getAll().get(id));
            }
        }

        if (convInfluencers.isEmpty()) {
            rv.setVisibility(View.GONE);
            empty.setVisibility(View.VISIBLE);
            return;
        }

        rv.setVisibility(View.VISIBLE);
        empty.setVisibility(View.GONE);

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        rv.setAdapter(new ConversationAdapter(this, convInfluencers, inf -> {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("influencer_id", inf.id);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
