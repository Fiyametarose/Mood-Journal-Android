package com.fyori.journalapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fyori.journalapp.R;
import com.fyori.journalapp.base.JournalListActivity;
import com.fyori.journalapp.enums.Mood;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SearchActivity extends JournalListActivity {

    private static final String KEY_MOOD_EXPANDED = "key_mood_expanded";

    private LinearLayout filterContainer;
    private ImageView moodToggleArrow;
    private LinearLayout moodExpandableContainer;
    private boolean isMoodExpanded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_journal);

        setStatusBarStyle();
        setupRecyclerView();
        setupViewModel();
        setupToolbar("Search Journals", R.id.toolbar);

        filterContainer = findViewById(R.id.filterContainer);
        moodToggleArrow = findViewById(R.id.moodToggleArrow);
        moodExpandableContainer = findViewById(R.id.moodExpandableContainer);

        if (savedInstanceState != null) {
            isMoodExpanded = savedInstanceState.getBoolean(KEY_MOOD_EXPANDED, false);
            moodExpandableContainer.setVisibility(isMoodExpanded ? View.VISIBLE : View.GONE);
            moodToggleArrow.setImageResource(isMoodExpanded ? R.drawable.ic_arrow_up : R.drawable.ic_arrow_down);
        }

        findViewById(R.id.backButton).setOnClickListener(v -> {
            if (!handleBackPress()) {
                finish();
            }
        });

        RecyclerView moodRecyclerView = findViewById(R.id.moodRecyclerView);
        moodRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        MoodAdapter moodAdapter = new MoodAdapter(Arrays.asList(Mood.values()));
        moodRecyclerView.setAdapter(moodAdapter);

        findViewById(R.id.moodFilterRow).setOnClickListener(v -> toggleMoodList());
        moodToggleArrow.setOnClickListener(v -> toggleMoodList());

        EditText searchEditText = findViewById(R.id.searchEditText);
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    filterContainer.setVisibility(View.VISIBLE);
                    journalAdapter.setEntries(Collections.emptyList());
                } else {
                    filterContainer.setVisibility(View.GONE);
                    journalViewModel.searchEntries(query).observe(SearchActivity.this, entries -> journalAdapter.setEntries(entries));
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KEY_MOOD_EXPANDED, isMoodExpanded);
    }

    private void toggleMoodList() {
        isMoodExpanded = !isMoodExpanded;
        moodExpandableContainer.setVisibility(isMoodExpanded ? View.VISIBLE : View.GONE);
        moodToggleArrow.setImageResource(isMoodExpanded ? R.drawable.ic_arrow_up : R.drawable.ic_arrow_down);
    }

    @Override
    protected int getRecyclerViewId() {
        return R.id.journalsRecyclerView;
    }

    private class MoodAdapter extends RecyclerView.Adapter<MoodAdapter.MoodViewHolder> {

        private final List<Mood> moods;

        public MoodAdapter(List<Mood> moods) {
            this.moods = moods;
        }

        @NonNull
        @Override
        public MoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = getLayoutInflater().inflate(R.layout.mood_list_item, parent, false);
            return new MoodViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull MoodViewHolder holder, int position) {
            Mood mood = moods.get(position);
            holder.moodLabel.setText(mood.getLabel());
            holder.moodIcon.setImageResource(mood.getIconResId());
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(SearchActivity.this, FilterByMoodActivity.class);
                intent.putExtra("selected_mood", mood.name());
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return moods.size();
        }

        class MoodViewHolder extends RecyclerView.ViewHolder {
            ImageView moodIcon;
            TextView moodLabel;

            public MoodViewHolder(@NonNull View itemView) {
                super(itemView);
                moodIcon = itemView.findViewById(R.id.moodIconForList);
                moodLabel = itemView.findViewById(R.id.moodLabel);
            }
        }
    }
}
