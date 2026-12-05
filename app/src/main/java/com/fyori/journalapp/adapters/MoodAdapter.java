package com.fyori.journalapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fyori.journalapp.R;
import com.fyori.journalapp.enums.Mood;

import java.util.List;

public class MoodAdapter extends RecyclerView.Adapter<MoodAdapter.MoodViewHolder> {

    public interface OnMoodClickListener {
        void onMoodClicked(Mood mood);
    }

    private final List<Mood> moods;
    private Mood selectedMood = null;
    private final OnMoodClickListener listener;
    private int maxVisibleItems = Integer.MAX_VALUE;

    public MoodAdapter(List<Mood> moods, OnMoodClickListener listener) {
        this.moods = moods;
        this.listener = listener;
    }

    public void setSelectedMood(Mood mood) {
        selectedMood = mood;
        notifyDataSetChanged();
    }

    public Mood getSelectedMood() {
        return selectedMood;
    }

    public int getSelectedMoodPosition() {
        return moods.indexOf(selectedMood);
    }


    public void setMaxVisibleItems(int maxVisibleItems) {
        this.maxVisibleItems = maxVisibleItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mood_button, parent, false);
        return new MoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MoodViewHolder holder, int position) {
        Mood mood = moods.get(position);

        holder.icon.setImageResource(mood.getIconResId());
        holder.label.setText(mood.getLabel());

        if (mood.equals(selectedMood)) {
            holder.itemView.setBackgroundResource(R.drawable.selected_mood_background);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.unselected_mood_background);
        }

        holder.itemView.setOnClickListener(v -> listener.onMoodClicked(mood));
    }

    @Override
    public int getItemCount() {
        return Math.min(moods.size(), maxVisibleItems);
    }

    static class MoodViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView label;

        public MoodViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.moodIcon);
            label = itemView.findViewById(R.id.moodLabel);
        }
    }
}
