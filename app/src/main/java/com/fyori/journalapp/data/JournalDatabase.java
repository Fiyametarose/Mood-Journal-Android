package com.fyori.journalapp.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.fyori.journalapp.converters.MoodConverter;

@Database(entities = {JournalEntry.class}, version = 1, exportSchema = false)
@TypeConverters({MoodConverter.class})
public abstract class JournalDatabase extends RoomDatabase {

    private static volatile JournalDatabase INSTANCE;

    public abstract JournalEntryDao journalEntryDao();

    public static JournalDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (JournalDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            JournalDatabase.class,
                            "journal_database"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
