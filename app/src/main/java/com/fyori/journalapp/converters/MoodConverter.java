package com.fyori.journalapp.converters;

import androidx.room.TypeConverter;
import com.fyori.journalapp.enums.Mood;

public class MoodConverter {

    @TypeConverter
    public static Mood toMood(String label) {
        if (label == null) return null;
        for (Mood mood : Mood.values()) {
            if (mood.getLabel().equals(label)) return mood;
        }
        return Mood.NEUTRAL;
    }

    @TypeConverter
    public static String fromMood(Mood mood) {
        return mood == null ? null : mood.getLabel();
    }
}
