package com.fyori.journalapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fyori.journalapp.R;
import com.fyori.journalapp.data.JournalEntry;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class JournalEntryAdapter extends RecyclerView.Adapter<JournalEntryAdapter.EntryViewHolder> {

    public interface OnEntryClickListener {
        void onEntryClick(JournalEntry entry);
        void onEntryLongClick(int position);
        void onSelectionModeChanged(boolean active);
    }

    private List<JournalEntry> entries;
    private final OnEntryClickListener listener;
    private final List<JournalEntry> selectedEntries = new ArrayList<>();
    public boolean isSelectionMode = false;

    public JournalEntryAdapter(List<JournalEntry> entries, OnEntryClickListener listener) {
        this.entries = entries;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EntryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.journal, parent, false);
        return new EntryViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull EntryViewHolder holder, int position) {
        JournalEntry entry = entries.get(position);

        String[] dateParts = formatDate(entry.getTimestamp());
        holder.dateText.setText(dateParts[0]);
        holder.monthText.setText(dateParts[1]);
        holder.titleText.setText(formatTitle(entry.getTitle()));

        if (entry.getBody() != null && !entry.getBody().trim().isEmpty()) {
            holder.bodyPreview.setVisibility(View.VISIBLE);
            holder.bodyPreview.setText(entry.getBody());
        } else {
            holder.bodyPreview.setVisibility(View.GONE);
        }

        holder.draftContainer.setVisibility(entry.isDraft() ? View.VISIBLE : View.GONE);

        if (entry.getMood() != null) {
            holder.moodIcon.setImageResource(entry.getMood().getIconResId());
            holder.moodIcon.setVisibility(View.VISIBLE);
        } else {
            holder.moodIcon.setVisibility(View.GONE);
        }

        holder.itemView.setBackgroundResource(selectedEntries.contains(entry) ?
                R.drawable.journal_card_selected_bg : R.drawable.journal_card_bg);

        holder.itemView.setOnClickListener(v -> {
            if (isSelectionMode) {
                toggleSelection(entry);
            } else {
                listener.onEntryClick(entry);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            toggleSelection(entry);
            int pos = holder.getAdapterPosition();
            if (listener != null && pos != RecyclerView.NO_POSITION) {
                listener.onEntryLongClick(pos);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    public void setEntries(List<JournalEntry> newEntries) {
        this.entries = newEntries;
        notifyDataSetChanged();
    }

    public JournalEntry getEntryAt(int position) {
        return (position >= 0 && position < entries.size()) ? entries.get(position) : null;
    }

    public void removeEntryAt(int position) {
        if (position >= 0 && position < entries.size()) {
            entries.remove(position);
            notifyItemRemoved(position);
        }
    }

    public List<JournalEntry> getSelectedEntries() {
        return new ArrayList<>(selectedEntries);
    }

    public void clearSelection() {
        selectedEntries.clear();
        isSelectionMode = false;
        notifyDataSetChanged();
        if (listener != null) {
            listener.onSelectionModeChanged(false);
        }
    }

    public void toggleSelection(JournalEntry entry) {
        if (selectedEntries.contains(entry)) {
            selectedEntries.remove(entry);
        } else {
            selectedEntries.add(entry);
        }

        boolean newSelectionMode = !selectedEntries.isEmpty();
        if (newSelectionMode != isSelectionMode) {
            isSelectionMode = newSelectionMode;
            if (listener != null) {
                listener.onSelectionModeChanged(isSelectionMode);
            }
        }

        notifyDataSetChanged();
    }

    public void restoreSelectionByIds(List<Long> ids) {
        selectedEntries.clear();
        for (JournalEntry entry : entries) {
            if (ids.contains(entry.getId())) {
                selectedEntries.add(entry);
            }
        }
        isSelectionMode = !selectedEntries.isEmpty();
        notifyDataSetChanged();

        if (listener != null) {
            listener.onSelectionModeChanged(isSelectionMode);
        }
    }

    private String formatTitle(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        String trimmed = raw.trim();
        return trimmed.substring(0, 1).toUpperCase() + trimmed.substring(1);
    }

    private String[] formatDate(long timestamp) {
        SimpleDateFormat dayFormat = new SimpleDateFormat("dd", Locale.getDefault());
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMM", Locale.getDefault());
        return new String[]{dayFormat.format(timestamp), monthFormat.format(timestamp)};
    }

    static class EntryViewHolder extends RecyclerView.ViewHolder {
        final TextView dateText;
        final TextView monthText;
        final TextView titleText;
        final TextView bodyPreview;
        final ImageView moodIcon;
        final LinearLayout draftContainer;

        EntryViewHolder(View itemView) {
            super(itemView);
            dateText = itemView.findViewById(R.id.dateText);
            monthText = itemView.findViewById(R.id.monthText);
            titleText = itemView.findViewById(R.id.titleText);
            bodyPreview = itemView.findViewById(R.id.bodyPreview);
            moodIcon = itemView.findViewById(R.id.moodIcon);
            draftContainer = itemView.findViewById(R.id.draftContainer);
        }
    }
}
