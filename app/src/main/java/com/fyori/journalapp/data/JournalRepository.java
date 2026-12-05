package com.fyori.journalapp.data;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JournalRepository {

    private final JournalEntryDao journalEntryDao;
    private final ExecutorService executorService;
    private final LiveData<List<JournalEntry>> allEntries;

    public JournalRepository(Application application) {
        JournalDatabase db = JournalDatabase.getInstance(application);
        journalEntryDao = db.journalEntryDao();
        allEntries = journalEntryDao.getAllEntries();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<JournalEntry>> getAllEntries() {
        return allEntries;
    }

    public void insert(JournalEntry entry) {
        executorService.execute(() -> journalEntryDao.insert(entry));
    }

    public void update(JournalEntry entry) {
        executorService.execute(() -> journalEntryDao.update(entry));
    }

    public void delete(JournalEntry entry) {
        executorService.execute(() -> journalEntryDao.delete(entry));
    }

    public LiveData<JournalEntry> getEntryById(long id) {
        return journalEntryDao.getEntryById(id);
    }
    public LiveData<List<JournalEntry>> getEntriesByMood(String mood) {
        return journalEntryDao.getEntriesByMood(mood);
    }

    public LiveData<List<JournalEntry>> getEntriesByDate(String date) {
        return journalEntryDao.getEntriesByDate(date);
    }

    public LiveData<List<JournalEntry>> getAllEntriesSortedAsc() {
        return journalEntryDao.getAllEntriesSortedAsc();
    }

    public LiveData<List<JournalEntry>> getAllEntriesSortedDesc() {
        return journalEntryDao.getAllEntriesSortedDesc();
    }

    public LiveData<List<JournalEntry>> searchEntries(String keyword) {
        return journalEntryDao.searchEntries(keyword);
    }

}
