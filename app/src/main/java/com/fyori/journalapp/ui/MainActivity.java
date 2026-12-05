package com.fyori.journalapp.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.content.res.Configuration;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import com.fyori.journalapp.R;
import com.fyori.journalapp.base.JournalListActivity;
import com.fyori.journalapp.data.JournalEntry;
import java.util.Collections;
import java.util.List;

public class MainActivity extends JournalListActivity {

    private View startJourneyLayout;
    private LiveData<List<JournalEntry>> currentEntriesLiveData;
    private boolean sortAscending = false;
    private boolean hasEntries = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.journal_list_screen);

        View heroSection = findViewById(R.id.heroSection);
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            if (heroSection != null) heroSection.setVisibility(View.GONE);
        }

        setStatusBarStyle();
        setupToolbar("", R.id.appbar);
        setupRecyclerView();
        setupViewModel();
        setupExtraUi();
        observeSortedEntries();
    }

    @Override
    protected int getRecyclerViewId() {
        return R.id.journalsRecyclerView;
    }

    private void setupExtraUi() {
        startJourneyLayout = findViewById(R.id.emptyStateMessage);

        ImageButton addButton = findViewById(R.id.addJournalButton);
        addButton.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, EditOrCreateJournalEntryActivity.class))
        );

        ImageView calendarIcon = findViewById(R.id.calendarIcon);
        calendarIcon.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CalendarFilterActivity.class))
        );
    }

    private void observeSortedEntries() {
        if (currentEntriesLiveData != null) {
            currentEntriesLiveData.removeObservers(this);
        }

        currentEntriesLiveData = sortAscending
                ? journalViewModel.getAllEntriesSortedAsc()
                : journalViewModel.getAllEntriesSortedDesc();

        currentEntriesLiveData.observe(this, entries -> {
            hasEntries = entries != null && !entries.isEmpty();
            if (hasEntries) {
                recyclerView.setVisibility(View.VISIBLE);
                startJourneyLayout.setVisibility(View.GONE);
                journalAdapter.setEntries(entries);
            } else {
                recyclerView.setVisibility(View.GONE);
                startJourneyLayout.setVisibility(View.VISIBLE);
                journalAdapter.setEntries(Collections.emptyList());
            }
            invalidateOptionsMenu();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (journalAdapter.isSelectionMode) {
            journalAdapter.clearSelection();
            invalidateOptionsMenu();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.clear();
        super.onCreateOptionsMenu(menu);
        if (!journalAdapter.isSelectionMode && hasEntries) {
            getMenuInflater().inflate(R.menu.menu_main, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (journalAdapter.isSelectionMode && item.getItemId() == R.id.action_delete) {
            return super.onOptionsItemSelected(item);
        }

        int itemId = item.getItemId();
        if (itemId == R.id.menu_search) {
            startActivity(new Intent(this, SearchActivity.class));
            return true;
        } else if (itemId == R.id.menu_more) {
            showStyledPopupMenu(findViewById(R.id.menu_more));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showStyledPopupMenu(View anchorView) {
        Context wrapper = new ContextThemeWrapper(this, R.style.CustomPopupMenu);
        PopupMenu popup = new PopupMenu(wrapper, anchorView);
        popup.getMenuInflater().inflate(R.menu.menu_sort_filter, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.sort_asc) {
                sortAscending = true;
                observeSortedEntries();
                return true;
            } else if (itemId == R.id.sort_desc) {
                sortAscending = false;
                observeSortedEntries();
                return true;
            }
            return false;
        });
        popup.show();
    }
}
