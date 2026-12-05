package com.fyori.journalapp.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fyori.journalapp.R;
import com.fyori.journalapp.adapters.MoodAdapter;
import com.fyori.journalapp.base.JournalListActivity;
import com.fyori.journalapp.enums.Mood;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.Arrays;

public class FilterByMoodActivity extends JournalListActivity implements MoodAdapter.OnMoodClickListener {

    private static final String KEY_SELECTED_MOOD = "selected_mood_key";

    private RecyclerView moodSelectionRecyclerView;
    private MoodAdapter moodAdapter;
    private TextView emptyMoodMessage;

    private Mood selectedMood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter_by_mood);

        setStatusBarStyle();
        setupRecyclerView();
        setupViewModel();
        setupToolbar("Filter by Mood", R.id.filterMoodToolbar);

        MaterialToolbar toolbar = findViewById(R.id.filterMoodToolbar);
        toolbar.setNavigationOnClickListener(v -> {
            if (!handleBackPress()) {
                finish();
            }
        });


        emptyMoodMessage = findViewById(R.id.emptyMoodMessage);

        if (savedInstanceState != null && savedInstanceState.containsKey(KEY_SELECTED_MOOD)) {
            String savedMoodName = savedInstanceState.getString(KEY_SELECTED_MOOD);
            selectedMood = savedMoodName != null ? Mood.valueOf(savedMoodName) : null;
        } else {
            String moodName = getIntent().getStringExtra("selected_mood");
            selectedMood = moodName != null ? Mood.valueOf(moodName) : null;
        }

        moodSelectionRecyclerView = findViewById(R.id.moodSelectionRecyclerView);
        moodAdapter = new MoodAdapter(Arrays.asList(Mood.values()), this);
        moodSelectionRecyclerView.setLayoutManager(new GridLayoutManager(this, 1, RecyclerView.HORIZONTAL, false));
        moodSelectionRecyclerView.setAdapter(moodAdapter);

        if (selectedMood == null) {
            selectedMood = Mood.values()[0];
        }

        moodAdapter.setSelectedMood(selectedMood);
        journalViewModel.getEntriesByMood(selectedMood.getLabel()).observe(this, entries -> {
            journalAdapter.setEntries(entries);
            emptyMoodMessage.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
            journalAdapter.clearSelection();
            updateDeleteMenuVisibility();
        });

        moodSelectionRecyclerView.post(() -> {
            int selectedPosition = moodAdapter.getSelectedMoodPosition();
            if (selectedPosition != -1) {
                moodSelectionRecyclerView.smoothScrollToPosition(selectedPosition);
            }
            if (getResources().getConfiguration().orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE) {
                centerMoodItems();
            }
        });
    }

    @Override
    public void onMoodClicked(Mood mood) {
        if (mood == null || mood.equals(selectedMood)) {
            return;
        }
        selectedMood = mood;
        journalViewModel.getEntriesByMood(mood.getLabel()).observe(this, entries -> {
            journalAdapter.setEntries(entries);
            emptyMoodMessage.setVisibility(entries.isEmpty() ? View.VISIBLE : View.GONE);
            journalAdapter.clearSelection();
            updateDeleteMenuVisibility();
        });
        moodAdapter.setSelectedMood(mood);
    }

    private void centerMoodItems() {
        int itemWidthDp = 56;
        int itemMarginEndDp = 12;
        int totalItems = Mood.values().length;
        int totalItemWidthPx = dpToPx(itemWidthDp + itemMarginEndDp) * totalItems;
        int width = moodSelectionRecyclerView.getWidth();
        int padding = Math.max(0, (width - totalItemWidthPx) / 2);

        moodSelectionRecyclerView.setPadding(padding,
                moodSelectionRecyclerView.getPaddingTop(),
                padding,
                moodSelectionRecyclerView.getPaddingBottom());
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override
    protected int getRecyclerViewId() {
        return R.id.filteredMoodRecyclerView;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (selectedMood != null) {
            outState.putString(KEY_SELECTED_MOOD, selectedMood.name());
        }
    }
}
