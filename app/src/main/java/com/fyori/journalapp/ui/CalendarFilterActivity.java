package com.fyori.journalapp.ui;

import android.content.Intent;
import java.util.List;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fyori.journalapp.R;
import com.fyori.journalapp.adapters.DaysAdapter;
import com.fyori.journalapp.adapters.JournalEntryAdapter;
import com.fyori.journalapp.base.JournalListActivity;
import com.fyori.journalapp.data.JournalEntry;
import com.google.android.material.appbar.MaterialToolbar;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class CalendarFilterActivity extends JournalListActivity implements DaysAdapter.OnDayClickListener {

    private DaysAdapter daysAdapter;
    private final Calendar calendar = Calendar.getInstance();
    private TextView selectedDateText, emptyStateText, monthYearText;
    private LiveData<List<JournalEntry>> currentLiveData;
    private int lastShownMonth = -1;
    private int lastShownYear = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.calendar_filter_activity);

        setStatusBarStyle();
        setupToolbar("Calendar", R.id.calendarToolbar);

        selectedDateText = findViewById(R.id.selectedDateText);
        emptyStateText = findViewById(R.id.emptyStateText);
        monthYearText = findViewById(R.id.monthYearText);
        emptyStateText.setVisibility(View.GONE);

        MaterialToolbar toolbar = findViewById(R.id.calendarToolbar);
        toolbar.setNavigationOnClickListener(v -> {
            if (!handleBackPress())
                finish();
        });


        RecyclerView daysRecyclerView = findViewById(R.id.daysRecyclerView);
        daysAdapter = new DaysAdapter(this);
        daysRecyclerView.setLayoutManager(new GridLayoutManager(this, 7));
        daysRecyclerView.setAdapter(daysAdapter);

        findViewById(R.id.prevMonthBtn).setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, -1);
            updateCalendarDisplay();
        });

        findViewById(R.id.nextMonthBtn).setOnClickListener(v -> {
            calendar.add(Calendar.MONTH, 1);
            updateCalendarDisplay();
        });

        ImageButton addJournalButton = findViewById(R.id.addJournalInnerButton);
        addJournalButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditOrCreateJournalEntryActivity.class);
            intent.putExtra("selectedDate", formatDateToDbString(calendar.getTime()));
            startActivity(intent);
        });


        if (savedInstanceState != null) {
            String savedDate = savedInstanceState.getString("selected_date");
            if (savedDate != null) {
                try {
                    Date restoredDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(savedDate);
                    if (restoredDate != null) {
                        calendar.setTime(restoredDate);
                        daysAdapter.setSelectedDay(calendar.get(Calendar.DAY_OF_MONTH));
                    }
                } catch (ParseException ignored) {}
            }
        }

        setupRecyclerView();
        setupViewModel();
        updateCalendarDisplay();
    }

    @Override
    protected void onResume() {
        super.onResume();
        clearSelectionIfNeeded();
    }

    private void clearSelectionIfNeeded() {
        if (journalAdapter != null && journalAdapter.isSelectionMode) {
            journalAdapter.clearSelection();
            invalidateOptionsMenu();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("selected_date", formatDateToDbString(calendar.getTime()));
    }

    private void updateCalendarDisplay() {
        int currentMonth = calendar.get(Calendar.MONTH);
        int currentYear = calendar.get(Calendar.YEAR);
        if (currentMonth == lastShownMonth && currentYear == lastShownYear) return;

        lastShownMonth = currentMonth;
        lastShownYear = currentYear;

        Date date = calendar.getTime();
        selectedDateText.setText(formatDateToDisplay(date));
        monthYearText.setText(new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date));
        daysAdapter.setMonth(currentYear, currentMonth, Calendar.getInstance());
        fetchJournalsForSelectedDate();
    }

    private void fetchJournalsForSelectedDate() {
        String dateStr = formatDateToDbString(calendar.getTime());
        if (currentLiveData != null) {
            currentLiveData.removeObservers(this);
        }

        currentLiveData = journalViewModel.getEntriesByDate(dateStr);
        currentLiveData.observe(this, entries -> {
            boolean hasEntries = entries != null && !entries.isEmpty();
            journalAdapter.setEntries(hasEntries ? entries : new ArrayList<>());
            emptyStateText.setVisibility(hasEntries ? View.GONE : View.VISIBLE);
        });
    }

    @NonNull
    private String formatDateToDbString(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(date);
    }

    private String formatDateToDisplay(Date date) {
        return new SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(date);
    }

    @Override
    protected int getRecyclerViewId() {
        return R.id.filteredJournalsRecyclerView;
    }

    @Override
    protected void setupRecyclerView() {
        recyclerView = findViewById(getRecyclerViewId());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        journalAdapter = new JournalEntryAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(journalAdapter);
    }

    @Override
    public void onDayClicked(int day) {
        calendar.set(Calendar.DAY_OF_MONTH, day);
        selectedDateText.setText(formatDateToDisplay(calendar.getTime()));
        fetchJournalsForSelectedDate();
    }

}
