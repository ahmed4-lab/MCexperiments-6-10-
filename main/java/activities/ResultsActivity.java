package com.instabusiness.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.instabusiness.app.R;
import com.instabusiness.app.adapters.InfluencerAdapter;
import com.instabusiness.app.data.InfluencerData;
import com.instabusiness.app.models.Influencer;
import com.instabusiness.app.utils.MessageStore;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResultsActivity extends AppCompatActivity {

    private RecyclerView rv;
    private InfluencerAdapter adapter;
    private LinearLayout llEmpty;
    private TextView tvResultCount;

    private Spinner spinnerDomain, spinnerLocation, spinnerSort;
    private EditText etBudget, etMinFollowers;

    private List<Influencer> filtered = new ArrayList<>();

    private static final String[] SORT_OPTIONS = {
        "Best Match", "Price: Low → High", "Price: High → Low",
        "Followers: High → Low", "Engagement: High → Low"
    };

    private static final Map<String, String> SYNONYMS = new HashMap<String, String>() {{
        put("gym", "Fitness"); put("cafe", "Food"); put("restaurant", "Food");
        put("food", "Food"); put("fitness", "Fitness"); put("tech", "Tech");
        put("gadget", "Tech"); put("fashion", "Fashion"); put("clothes", "Fashion");
        put("gaming", "Gaming"); put("game", "Gaming"); put("travel", "Travel");
        put("trip", "Travel"); put("beauty", "Beauty"); put("makeup", "Beauty");
        put("skincare", "Beauty"); put("workout", "Fitness"); put("phone", "Tech");
        put("style", "Fashion"); put("ootd", "Fashion"); put("streetwear", "Fashion");
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        // Bind views
        rv             = findViewById(R.id.rvInfluencers);
        llEmpty        = findViewById(R.id.llEmpty);
        tvResultCount  = findViewById(R.id.tvResultCount);
        spinnerDomain  = findViewById(R.id.spinnerDomain);
        spinnerLocation= findViewById(R.id.spinnerLocation);
        spinnerSort    = findViewById(R.id.spinnerSort);
        etBudget       = findViewById(R.id.etBudgetFilter);
        etMinFollowers = findViewById(R.id.etMinFollowers);

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Inbox button
        ((MaterialButton) findViewById(R.id.btnNavInbox)).setOnClickListener(v -> {
            startActivity(new Intent(this, InboxActivity.class));
        });

        // Setup spinners
        setupSpinners();

        // Apply / Clear
        ((MaterialButton) findViewById(R.id.btnApplyFilter)).setOnClickListener(v -> applyFilters());
        ((MaterialButton) findViewById(R.id.btnClearFilter)).setOnClickListener(v -> clearFilters());

        // RecyclerView
        rv.setLayoutManager(new GridLayoutManager(this, 1));
        adapter = new InfluencerAdapter(this, filtered, new InfluencerAdapter.OnInfluencerClick() {
            @Override
            public void onCardClick(Influencer inf, int position) {
                Intent intent = new Intent(ResultsActivity.this, ProfileActivity.class);
                intent.putExtra("influencer_id", inf.id);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }

            @Override
            public void onHeartClick(Influencer inf, int position) {
                MessageStore.toggleLike(ResultsActivity.this, inf.id);
                adapter.notifyItemChanged(position);
                boolean nowLiked = MessageStore.isLiked(ResultsActivity.this, inf.id);
                Toast.makeText(ResultsActivity.this,
                    nowLiked ? "Saved ♥" : "Removed from saved",
                    Toast.LENGTH_SHORT).show();
            }
        });
        rv.setAdapter(adapter);

        // Load initial data from intent
        String query  = getIntent().getStringExtra("query");
        String domain = getIntent().getStringExtra("domain");
        if (query  == null) query  = "";
        if (domain == null) domain = "";

        // Pre-select domain spinner if passed
        if (!domain.isEmpty()) {
            String[] domains = getResources().getStringArray(R.array.domains);
            for (int i = 0; i < domains.length; i++) {
                if (domains[i].equals(domain)) {
                    spinnerDomain.setSelection(i);
                    break;
                }
            }
        }

        loadData(query, domain);
    }

    private void setupSpinners() {
        // Domain spinner
        ArrayAdapter<CharSequence> domainAdapter = ArrayAdapter.createFromResource(
            this, R.array.domains, android.R.layout.simple_spinner_item);
        domainAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDomain.setAdapter(domainAdapter);

        // Location spinner
        ArrayAdapter<CharSequence> locAdapter = ArrayAdapter.createFromResource(
            this, R.array.locations, android.R.layout.simple_spinner_item);
        locAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLocation.setAdapter(locAdapter);

        // Sort spinner
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_item, SORT_OPTIONS);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { applySort(pos); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void loadData(String query, String domain) {
        String q = query.toLowerCase().trim();
        String resolved = SYNONYMS.containsKey(q) ? SYNONYMS.get(q) : q;

        List<Influencer> all = InfluencerData.getAll();
        filtered.clear();

        for (Influencer inf : all) {
            boolean matchQ = q.isEmpty()
                || inf.name.toLowerCase().contains(q)
                || inf.domain.toLowerCase().equals(resolved.toLowerCase())
                || inf.tags.stream().anyMatch(t -> t.contains(q) || q.contains(t));
            boolean matchD = domain.isEmpty() || inf.domain.equals(domain);
            if (matchQ && matchD) filtered.add(inf);
        }

        filtered.sort((a, b) -> Double.compare(b.score, a.score));
        updateUI();
    }

    private void applyFilters() {
        String domain   = spinnerDomain.getSelectedItemPosition() == 0 ? ""
                            : spinnerDomain.getSelectedItem().toString();
        String location = spinnerLocation.getSelectedItemPosition() == 0 ? ""
                            : spinnerLocation.getSelectedItem().toString();
        String budgetStr  = etBudget.getText().toString().trim();
        String followStr  = etMinFollowers.getText().toString().trim();

        int maxBudget   = budgetStr.isEmpty()  ? Integer.MAX_VALUE : Integer.parseInt(budgetStr);
        long minFollow  = followStr.isEmpty()  ? 0 : Long.parseLong(followStr);

        List<Influencer> all = InfluencerData.getAll();
        filtered.clear();

        for (Influencer inf : all) {
            boolean matchD = domain.isEmpty()   || inf.domain.equals(domain);
            boolean matchL = location.isEmpty() || inf.location.equals(location);
            boolean matchB = inf.postPrice <= maxBudget;
            boolean matchF = inf.followers >= minFollow;
            if (matchD && matchL && matchB && matchF) filtered.add(inf);
        }

        applySort(spinnerSort.getSelectedItemPosition());
    }

    private void applySort(int pos) {
        switch (pos) {
            case 1: filtered.sort(Comparator.comparingInt(a -> a.postPrice)); break;
            case 2: filtered.sort((a, b) -> b.postPrice - a.postPrice); break;
            case 3: filtered.sort((a, b) -> Long.compare(b.followers, a.followers)); break;
            case 4: filtered.sort((a, b) -> Double.compare(b.engagement, a.engagement)); break;
            default: filtered.sort((a, b) -> Double.compare(b.score, a.score)); break;
        }
        updateUI();
    }

    private void clearFilters() {
        spinnerDomain.setSelection(0);
        spinnerLocation.setSelection(0);
        spinnerSort.setSelection(0);
        etBudget.setText("");
        etMinFollowers.setText("");
        loadData("", "");
    }

    private void updateUI() {
        adapter.updateData(filtered);
        tvResultCount.setText("Showing " + filtered.size() + " creators");
        boolean empty = filtered.isEmpty();
        rv.setVisibility(empty ? View.GONE : View.VISIBLE);
        llEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
