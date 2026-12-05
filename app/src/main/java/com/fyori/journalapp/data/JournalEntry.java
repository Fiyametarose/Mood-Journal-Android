package com.fyori.journalapp.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.fyori.journalapp.converters.MoodConverter;
import com.fyori.journalapp.enums.Mood;

import java.text.SimpleDateFormat;
import java.util.Locale;

@Entity(tableName = "journal_entries")
public class JournalEntry {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "entry_title")
    private String title;

    @ColumnInfo(name = "entry_body")
    private String body;

    @ColumnInfo(name = "created_at")
    private String createdAt;

    @ColumnInfo(name = "timestamp")
    private long timestamp;

    @ColumnInfo(name = "mood")
    @TypeConverters(MoodConverter.class)
    private Mood mood;

    @ColumnInfo(name = "draft")
    private boolean draft = false;

    public JournalEntry() {}

    public JournalEntry(String title, String body, long timestamp, Mood mood) {
        this(title, body, timestamp, mood, false);
    }

    public JournalEntry(String title, String body, long timestamp, Mood mood, boolean draft) {
        this.title = title;
        this.body = body;
        this.timestamp = timestamp;
        this.createdAt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(timestamp);
        this.mood = mood;
        this.draft = draft;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public Mood getMood() {
        return mood;
    }

    public void setMood(Mood mood) {
        this.mood = mood;
    }

    public boolean isDraft() {
        return draft;
    }

    public void setDraft(boolean draft) {
        this.draft = draft;
    }
}
