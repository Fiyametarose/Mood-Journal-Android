package com.fyori.journalapp.enums;

import com.fyori.journalapp.R;

public enum Mood {
    NEUTRAL("Neutral", R.drawable.mood_neutral),
    HAPPY("Happy", R.drawable.mood_happy),
    VERY_HAPPY("Very Happy", R.drawable.mood_very_happy),
    LOVE("Love", R.drawable.mood_love),
    SAD("Sad", R.drawable.mood_sad),
    CRYING("Crying", R.drawable.mood_crying),
    ANGRY("Angry", R.drawable.mood_angry),
    SICK("Sick", R.drawable.mood_sick),
    STRESSED("Stressed", R.drawable.mood_stressed),
    TIRED("Tired", R.drawable.mood_tired);

    private final String label;
    private final int iconResId;

    Mood(String label, int iconResId) {
        this.label = label;
        this.iconResId = iconResId;
    }

    public String getLabel() {
        return label;
    }

    public int getIconResId() {
        return iconResId;
    }
}
