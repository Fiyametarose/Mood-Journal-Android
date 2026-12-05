package com.fyori.journalapp.adapters;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.fyori.journalapp.R;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class DaysAdapter extends RecyclerView.Adapter<DaysAdapter.DayViewHolder> {

    public interface OnDayClickListener {
        void onDayClicked(int day);
    }

    private final List<Integer> days = new ArrayList<>();
    private final OnDayClickListener listener;

    private int selectedDay = -1;
    private int currentMonth;
    private int currentYear;
    private Calendar todayCal;

    public DaysAdapter(OnDayClickListener listener) {
        this.listener = listener;
    }

    public void setMonth(int year, int month, Calendar todayCalendar) {
        currentYear = year;
        currentMonth = month;
        todayCal = todayCalendar;

        days.clear();
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, 1);

        int firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 1; i < firstDayOfWeek; i++) {
            days.add(null);
        }
        for (int day = 1; day <= daysInMonth; day++) {
            days.add(day);
        }

        if (selectedDay == -1) {
            Calendar today = todayCal != null ? todayCal : Calendar.getInstance();
            if (year == today.get(Calendar.YEAR) && month == today.get(Calendar.MONTH)) {
                selectedDay = today.get(Calendar.DAY_OF_MONTH);
            }
        }

        notifyDataSetChanged();
    }

    public void setSelectedDay(int day) {
        selectedDay = day;
        notifyDataSetChanged();
    }

    public int getSelectedDay() {
        return selectedDay;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView textView = (TextView) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_day, parent, false);
        return new DayViewHolder(textView);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        Integer day = days.get(position);
        TextView textView = holder.textView;

        if (day == null) {
            textView.setText("");
            textView.setClickable(false);
            textView.setBackground(null);
            return;
        }

        textView.setText(String.valueOf(day));
        textView.setClickable(true);

        Calendar today = todayCal != null ? todayCal : Calendar.getInstance();

        boolean isToday = day == today.get(Calendar.DAY_OF_MONTH)
                && currentMonth == today.get(Calendar.MONTH)
                && currentYear == today.get(Calendar.YEAR);

        boolean isSelected = (day == selectedDay);

        textView.setTypeface(null, Typeface.BOLD);
        textView.setBackground(null);

        if (isSelected) {
            textView.setTextColor(ContextCompat.getColor(textView.getContext(), android.R.color.white));
            textView.setBackgroundResource(R.drawable.selected_day_bg);
        } else if (isToday) {
            if (selectedDay != today.get(Calendar.DAY_OF_MONTH)) {
                textView.setTextColor(ContextCompat.getColor(textView.getContext(), R.color.blue));
            } else {
                textView.setTextColor(ContextCompat.getColor(textView.getContext(), android.R.color.white));
            }
            textView.setBackgroundResource(R.drawable.today_circle_bg);
        } else {
            textView.setTextColor(ContextCompat.getColor(textView.getContext(), android.R.color.black));
        }

        textView.setOnClickListener(v -> {
            selectedDay = day;
            listener.onDayClicked(day);
            notifyDataSetChanged();
        });
    }

    @Override
    public int getItemCount() {
        return days.size();
    }

    static class DayViewHolder extends RecyclerView.ViewHolder {
        final TextView textView;

        DayViewHolder(@NonNull TextView itemView) {
            super(itemView);
            textView = itemView;
        }
    }
}
