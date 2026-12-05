package com.fyori.journalapp.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Insert;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface JournalEntryDao {

    @Insert
    void insert(JournalEntry entry);

    @Update
    void update(JournalEntry entry);

    @Delete
    void delete(JournalEntry entry);

    @Query("SELECT * FROM journal_entries WHERE id = :id LIMIT 1")
    LiveData<JournalEntry> getEntryById(long id);


    @Query("SELECT * FROM journal_entries ORDER BY created_at DESC")
    LiveData<List<JournalEntry>> getAllEntries();


    @Query("SELECT * FROM journal_entries WHERE mood = :moodLabel ORDER BY created_at DESC")
    LiveData<List<JournalEntry>> getEntriesByMood(String moodLabel);

    @Query("SELECT * FROM journal_entries WHERE created_at LIKE :date || '%' ORDER BY created_at DESC")
    LiveData<List<JournalEntry>> getEntriesByDate(String date);

    @Query("SELECT * FROM journal_entries ORDER BY timestamp ASC")
    LiveData<List<JournalEntry>> getAllEntriesSortedAsc();

    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    LiveData<List<JournalEntry>> getAllEntriesSortedDesc();


    @Query("SELECT * FROM journal_entries WHERE entry_title LIKE '%' || :keyword || '%' OR entry_body LIKE '%' || :keyword || '%' ORDER BY created_at DESC")
    LiveData<List<JournalEntry>> searchEntries(String keyword);

}
