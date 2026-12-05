package com.fyori.journalapp.base;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import androidx.annotation.NonNull;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fyori.journalapp.R;
import com.fyori.journalapp.adapters.JournalEntryAdapter;
import com.fyori.journalapp.data.JournalEntry;
import com.fyori.journalapp.data.JournalRepository;
import com.fyori.journalapp.ui.EditOrCreateJournalEntryActivity;
import com.fyori.journalapp.viewmodel.JournalViewModel;
import com.fyori.journalapp.viewmodel.JournalViewModelFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class JournalListActivity extends AppCompatActivity implements JournalEntryAdapter.OnEntryClickListener {

    protected JournalEntryAdapter journalAdapter;
    protected JournalViewModel journalViewModel;
    protected RecyclerView recyclerView;
    private MenuItem deleteMenuItem;
    private static final String KEY_SELECTED_IDS = "selected_entry_ids";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (!handleBackOrSelectionClear()) {
                    setEnabled(false);
                    finish();
                }
            }
        });
    }

    protected abstract int getRecyclerViewId();

    protected void setupRecyclerView() {
        recyclerView = findViewById(getRecyclerViewId());
        int orientation = getResources().getConfiguration().orientation;

        recyclerView.setLayoutManager(
                orientation == Configuration.ORIENTATION_LANDSCAPE ?
                        new GridLayoutManager(this, 2) :
                        new LinearLayoutManager(this)
        );

        journalAdapter = new JournalEntryAdapter(Collections.emptyList(), this);
        recyclerView.setAdapter(journalAdapter);
    }

    protected void setupViewModel() {
        JournalRepository repository = new JournalRepository(getApplication());
        JournalViewModelFactory factory = new JournalViewModelFactory(repository);
        journalViewModel = new ViewModelProvider(this, factory).get(JournalViewModel.class);
    }

    protected void setStatusBarStyle() {
        Window window = getWindow();
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.soft_blue));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.setSystemBarsAppearance(
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                        WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                );
            }
        } else {
            int flags = window.getDecorView().getSystemUiVisibility();
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            window.getDecorView().setSystemUiVisibility(flags);
        }
    }

    protected void setupToolbar(String title, int toolbarId) {
        Toolbar toolbar = findViewById(toolbarId);
        if (toolbar != null) {
            toolbar.setTitle(title);
            setSupportActionBar(toolbar);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.reusable_toolbar, menu);
        deleteMenuItem = menu.findItem(R.id.action_delete);
        updateDeleteMenuVisibility();
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        updateDeleteMenuVisibility();
        return super.onPrepareOptionsMenu(menu);
    }

    protected void updateDeleteMenuVisibility() {
        if (deleteMenuItem != null) {
            deleteMenuItem.setVisible(journalAdapter.isSelectionMode);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            showDeleteConfirmationDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDeleteConfirmationDialog() {
        DeleteConfirmationDialog dialog = new DeleteConfirmationDialog(this, new DeleteConfirmationDialog.DeleteDialogListener() {
            @Override
            public void onDeleteConfirmed() {
                for (JournalEntry entry : journalAdapter.getSelectedEntries()) {
                    journalViewModel.delete(entry);
                }
                journalAdapter.clearSelection();
                updateDeleteMenuVisibility();
            }

            @Override
            public void onCancel() {
                journalAdapter.clearSelection();
                updateDeleteMenuVisibility();
            }
        });
        dialog.show();
    }

    @Override
    public void onEntryClick(JournalEntry entry) {
        if (journalAdapter.isSelectionMode) {
            journalAdapter.toggleSelection(entry);
            invalidateOptionsMenu();
        } else {
            Intent intent = new Intent(this, EditOrCreateJournalEntryActivity.class);
            intent.putExtra("entryId", entry.getId());
            intent.putExtra("readOnly", true);
            startActivity(intent);
        }
    }

    @Override
    public void onEntryLongClick(int position) {
        if (!journalAdapter.isSelectionMode) {
            journalAdapter.isSelectionMode = true;
            JournalEntry entry = journalAdapter.getEntryAt(position);
            if (entry != null) {
                journalAdapter.toggleSelection(entry);
            }
            invalidateOptionsMenu();
        }
    }

    @Override
    public void onSelectionModeChanged(boolean isSelectionMode) {
        invalidateOptionsMenu();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        List<JournalEntry> selected = journalAdapter.getSelectedEntries();
        long[] selectedIds = new long[selected.size()];
        for (int i = 0; i < selected.size(); i++) {
            selectedIds[i] = selected.get(i).getId();
        }
        outState.putLongArray(KEY_SELECTED_IDS, selectedIds);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        long[] selectedIds = savedInstanceState.getLongArray(KEY_SELECTED_IDS);
        if (selectedIds != null) {
            recyclerView.post(() -> {
                List<Long> idList = new ArrayList<>();
                for (long id : selectedIds) idList.add(id);
                journalAdapter.restoreSelectionByIds(idList);
                updateDeleteMenuVisibility();
            });
        }
    }

    protected boolean handleBackOrSelectionClear() {
        if (journalAdapter != null && journalAdapter.isSelectionMode) {
            journalAdapter.clearSelection();
            invalidateOptionsMenu();
            return true;
        }
        return false;
    }

    public boolean handleBackPress() {
        return handleBackOrSelectionClear();
    }
}
