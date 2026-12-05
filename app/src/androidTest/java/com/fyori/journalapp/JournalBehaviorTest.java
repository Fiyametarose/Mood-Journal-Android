package com.fyori.journalapp;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.fyori.journalapp.data.JournalDatabase;
import com.fyori.journalapp.data.JournalEntry;
import com.fyori.journalapp.data.JournalEntryDao;
import com.fyori.journalapp.enums.Mood;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;

@RunWith(AndroidJUnit4.class)
public class JournalBehaviorTest {

    private JournalDatabase database;
    private JournalEntryDao dao;

    @Before
    public void createDatabase() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        database = Room.inMemoryDatabaseBuilder(context, JournalDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = database.journalEntryDao();
    }

    @After
    public void closeDatabase() {
        database.close();
    }

    @Test
    public void entryCanBeSearchedEditedAndDeleted() throws Exception {
        JournalEntry entry = new JournalEntry(
                "Morning note", "A quiet walk", 1_700_000_000_000L, Mood.HAPPY);
        dao.insert(entry);

        List<JournalEntry> searchResults = awaitValue(dao.searchEntries("quiet"));
        assertEquals(1, searchResults.size());
        JournalEntry savedEntry = searchResults.get(0);
        assertEquals("Morning note", savedEntry.getTitle());

        savedEntry.setTitle("Evening note");
        savedEntry.setBody("Rain outside");
        savedEntry.setMood(Mood.SAD);
        dao.update(savedEntry);

        List<JournalEntry> editedResults = awaitValue(dao.searchEntries("Rain"));
        assertEquals(1, editedResults.size());
        assertEquals("Evening note", editedResults.get(0).getTitle());
        assertEquals(Mood.SAD, editedResults.get(0).getMood());

        dao.delete(editedResults.get(0));
        assertEquals(0, awaitValue(dao.searchEntries("Rain")).size());
    }

    private static <T> T awaitValue(LiveData<T> liveData) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<T> result = new AtomicReference<>();
        Observer<T> observer = new Observer<T>() {
            @Override
            public void onChanged(T value) {
                result.set(value);
                latch.countDown();
            }
        };
        InstrumentationRegistry.getInstrumentation().runOnMainSync(
                () -> liveData.observeForever(observer));
        try {
            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError("Timed out waiting for Room query result");
            }
            return result.get();
        } finally {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(
                    () -> liveData.removeObserver(observer));
        }
    }
}
