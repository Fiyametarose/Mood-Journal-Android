package com.fyori.journalapp.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.fyori.journalapp.data.JournalEntry;
import com.fyori.journalapp.data.JournalRepository;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class JournalViewModel extends ViewModel {

    private final JournalRepository repository;
    private final LiveData<List<JournalEntry>> allEntries;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public JournalViewModel(JournalRepository repository) {
        this.repository = repository;
        this.allEntries = repository.getAllEntries();
    }

    public LiveData<List<JournalEntry>> getAllEntries() {
        return allEntries;
    }

    public void insert(JournalEntry entry) {
        executor.execute(() -> repository.insert(entry));
    }

    public void update(JournalEntry entry) {
        executor.execute(() -> repository.update(entry));
    }

    public void delete(JournalEntry entry) {
        executor.execute(() -> repository.delete(entry));
    }

    public LiveData<JournalEntry> getEntryById(long id) {
        return repository.getEntryById(id);
    }

    public LiveData<List<JournalEntry>> getEntriesByDate(String date) {
        return repository.getEntriesByDate(date);
    }

    public LiveData<List<JournalEntry>> getEntriesByMood(String mood) {
        return repository.getEntriesByMood(mood);
    }

    public LiveData<List<JournalEntry>> getAllEntriesSortedAsc() {
        return repository.getAllEntriesSortedAsc();
    }

    public LiveData<List<JournalEntry>> getAllEntriesSortedDesc() {
        return repository.getAllEntriesSortedDesc();
    }

    public LiveData<List<JournalEntry>> searchEntries(String keyword) {
        return repository.searchEntries(keyword);
    }

}
