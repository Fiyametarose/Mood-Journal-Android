package com.fyori.journalapp.ui;

import android.content.Context;
import androidx.core.content.ContextCompat;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Gravity;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.fyori.journalapp.R;
import com.fyori.journalapp.data.JournalEntry;
import com.fyori.journalapp.data.JournalRepository;
import com.fyori.journalapp.enums.Mood;
import com.fyori.journalapp.viewmodel.JournalViewModel;
import com.fyori.journalapp.viewmodel.JournalViewModelFactory;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import androidx.annotation.NonNull;
import com.wdullaer.materialdatetimepicker.date.DatePickerDialog;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class EditOrCreateJournalEntryActivity extends AppCompatActivity implements DatePickerDialog.OnDateSetListener {

    private static final String STATE_SELECTED_DATE = "state_selected_date";
    private static final String STATE_SELECTED_MOOD = "state_selected_mood";
    private static final String STATE_DATE_PICKER_SHOWN = "state_date_picker_shown";
    private static final String STATE_MOOD_POPUP_SHOWN = "state_mood_popup_shown";
    private static final String STATE_IS_IN_EDIT_MODE = "state_is_in_edit_mode";
    private static final String STATE_LAST_FOCUS = "state_last_focus";

    private TextView dateDayText, dateMonthYearText;
    private TextInputEditText titleEditText, bodyEditText;
    private ImageView selectedMoodIcon;
    private MaterialToolbar topAppBarEditMode, topAppBarViewMode;
    private ImageButton editButton;
    private Button saveButton;

    private Mood selectedMood = Mood.NEUTRAL;
    private Calendar selectedDate;
    private JournalViewModel journalViewModel;
    private JournalEntry currentEntry = null;
    private boolean isEntrySaved = false;
    private boolean isInEditMode = false;
    private boolean isNewEntry = false;

    private boolean isDatePickerShown = false;
    private boolean isMoodPopupShown = false;
    private PopupWindow moodPopupWindow;

    private DatePickerDialog datePickerDialog;

    private View lastFocusedView = null; // to remember last focused view

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_entry);

        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.soft_blue));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        topAppBarEditMode = findViewById(R.id.topAppBarEditMode);
        topAppBarViewMode = findViewById(R.id.topAppBarViewMode);
        saveButton = findViewById(R.id.action_save_entry);
        editButton = findViewById(R.id.action_edit_entry);
        selectedDate = Calendar.getInstance();

        JournalRepository repository = new JournalRepository(getApplication());
        JournalViewModelFactory factory = new JournalViewModelFactory(repository);
        journalViewModel = new ViewModelProvider(this, factory).get(JournalViewModel.class);

        setupHeaderSection();
        setupFormFields();

        boolean isRestoringState = savedInstanceState != null;

        if (isRestoringState) {
            isInEditMode = savedInstanceState.getBoolean(STATE_IS_IN_EDIT_MODE, false);

            long savedDateMillis = savedInstanceState.getLong(STATE_SELECTED_DATE, -1);
            if (savedDateMillis != -1) {
                selectedDate.setTimeInMillis(savedDateMillis);
            }

            int savedMoodOrdinal = savedInstanceState.getInt(STATE_SELECTED_MOOD, Mood.NEUTRAL.ordinal());
            selectedMood = Mood.values()[savedMoodOrdinal];

            isDatePickerShown = savedInstanceState.getBoolean(STATE_DATE_PICKER_SHOWN, false);
            isMoodPopupShown = savedInstanceState.getBoolean(STATE_MOOD_POPUP_SHOWN, false);

            int lastFocusId = savedInstanceState.getInt(STATE_LAST_FOCUS, -1);
            if (lastFocusId == R.id.titleEditText) {
                lastFocusedView = titleEditText;
            } else if (lastFocusId == R.id.bodyEditText) {
                lastFocusedView = bodyEditText;
            } else {
                lastFocusedView = null;
            }

            if (isDatePickerShown) {
                DatePickerDialog existingDialog = (DatePickerDialog) getSupportFragmentManager()
                        .findFragmentByTag("DatePickerDialog");
                if (existingDialog != null) {
                    datePickerDialog = existingDialog;
                    datePickerDialog.setOnDateSetListener(this);
                } else {
                    showDatePickerDialog();
                }
            }
        } else {
            String dateStr = getIntent().getStringExtra("selectedDate");
            if (dateStr != null) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    Date parsedDate = sdf.parse(dateStr);
                    if (parsedDate != null) {
                        selectedDate.setTime(parsedDate);
                    }
                } catch (ParseException e) {
                    selectedDate = Calendar.getInstance();
                }
            }
            selectedMood = Mood.NEUTRAL;
            lastFocusedView = null;
        }

        updateDateHeader();

        selectedMoodIcon.setImageResource(selectedMood.getIconResId());

        long entryId = getIntent().getLongExtra("entryId", -1);
        if (entryId != -1) {
            if (!isRestoringState) {
                observeAndLoadEntry(entryId);
            }
        } else {
            isInEditMode = true;
            isNewEntry = true;
            if (!isRestoringState) {
                selectedMoodIcon.post(() -> showMoodSelectorPopup(selectedMoodIcon, true));
            }
        }

        if (isMoodPopupShown && isInEditMode) {
            selectedMoodIcon.post(() -> showMoodSelectorPopup(selectedMoodIcon, false));
        }

        applyUiMode();

        titleEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                lastFocusedView = titleEditText;
                if (!isMoodPopupShown) showKeyboard(titleEditText);
            }
        });

        bodyEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                lastFocusedView = bodyEditText;
                if (!isMoodPopupShown) showKeyboard(bodyEditText);
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                String title = titleEditText.getText() != null ? titleEditText.getText().toString().trim() : "";
                String body = bodyEditText.getText() != null ? bodyEditText.getText().toString().trim() : "";
                boolean hasContent = !TextUtils.isEmpty(title) || !TextUtils.isEmpty(body);

                if (isNewEntry && !isEntrySaved) {
                    if (hasContent) saveEntry();
                    finish();
                } else if (isInEditMode) {
                    if (hasContent) saveEntry();
                    isInEditMode = false;
                    applyUiMode();
                } else {
                    finish();
                }
            }
        });
    }

    private void setupEditAppBar() {
        topAppBarEditMode.setVisibility(View.VISIBLE);
        topAppBarViewMode.setVisibility(View.GONE);
        setSupportActionBar(topAppBarEditMode);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(null);

        topAppBarEditMode.setNavigationOnClickListener(v -> {
            String title = titleEditText.getText() != null ? titleEditText.getText().toString().trim() : "";
            String body = bodyEditText.getText() != null ? bodyEditText.getText().toString().trim() : "";
            boolean hasContent = !TextUtils.isEmpty(title) || !TextUtils.isEmpty(body);

            if (isNewEntry) {
                if (hasContent) saveEntry();
                finish();
            } else {
                if (hasContent) saveEntry();
                isInEditMode = false;
                setupViewAppBar();
            }
        });

        saveButton.setOnClickListener(v -> saveEntry());
        setFormEditable(true);

        if (lastFocusedView != null) {
            lastFocusedView.requestFocus();
            showKeyboard(lastFocusedView);
        } else {
            bodyEditText.requestFocus();
            showKeyboard(bodyEditText);
        }
    }

    private void setupViewAppBar() {
        topAppBarViewMode.setVisibility(View.VISIBLE);
        topAppBarEditMode.setVisibility(View.GONE);
        setSupportActionBar(topAppBarViewMode);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle(null);

        topAppBarViewMode.setNavigationOnClickListener(v -> finish());

        editButton.setOnClickListener(v -> {
            isInEditMode = true;
            setupEditAppBar();

            if (lastFocusedView == null) {
                lastFocusedView = titleEditText;
            }

            if (lastFocusedView == bodyEditText) {
                String body = bodyEditText.getText() != null ? bodyEditText.getText().toString() : "";
                if (!body.isEmpty() && !body.endsWith(" ")) {
                    body += " ";
                    bodyEditText.setText(body);
                }
                bodyEditText.setSelection(bodyEditText.getText() != null ? bodyEditText.getText().length() : 0);
                bodyEditText.setHint(null);
                bodyEditText.requestFocus();
                showKeyboard(bodyEditText);
            } else if (lastFocusedView == titleEditText) {
                titleEditText.requestFocus();
                showKeyboard(titleEditText);
            }
        });

        setFormEditable(false);
    }

    private void setFormEditable(boolean editable) {
        titleEditText.setEnabled(editable);
        bodyEditText.setEnabled(editable);
        findViewById(R.id.dateContainer).setEnabled(editable);
        findViewById(R.id.moodContainer).setEnabled(editable);
    }

    private void setupHeaderSection() {
        dateDayText = findViewById(R.id.dateDay);
        dateMonthYearText = findViewById(R.id.dateMonthYear);
        selectedMoodIcon = findViewById(R.id.selectedMoodIcon);
        updateDateHeader();

        findViewById(R.id.dateContainer).setOnClickListener(v -> {
            if (isInEditMode) {
                showDatePickerDialog();
            }
        });

        findViewById(R.id.moodContainer).setOnClickListener(v -> {
            if (isInEditMode) {
                hideKeyboard();
                showMoodSelectorPopup(selectedMoodIcon, false);
            }
        });
    }

    private void setupFormFields() {
        titleEditText = findViewById(R.id.titleEditText);
        bodyEditText = findViewById(R.id.bodyEditText);
    }

    private void updateDateHeader() {
        SimpleDateFormat dayFormat = new SimpleDateFormat("dd", Locale.getDefault());
        SimpleDateFormat monthYearFormat = new SimpleDateFormat("MMM yyyy", Locale.getDefault());
        dateDayText.setText(dayFormat.format(selectedDate.getTime()));
        dateMonthYearText.setText(monthYearFormat.format(selectedDate.getTime()));
    }

    private void showDatePickerDialog() {
        View focused = getCurrentFocus();
        if (focused == titleEditText || focused == bodyEditText) {
            lastFocusedView = focused;
        } else {
            lastFocusedView = null;
        }
        hideKeyboard();

        isDatePickerShown = true;

        if (datePickerDialog != null && datePickerDialog.isAdded()) {
            datePickerDialog.dismiss();
        }

        Calendar now = Calendar.getInstance();
        now.setTimeInMillis(selectedDate.getTimeInMillis());

        datePickerDialog = DatePickerDialog.newInstance(this,
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH));

        datePickerDialog.setAccentColor(ContextCompat.getColor(this, R.color.blue_600));

        datePickerDialog.setOnDismissListener(dialog -> {
            isDatePickerShown = false;
            if (lastFocusedView != null) {
                new Handler().postDelayed(() -> {
                    lastFocusedView.requestFocus();
                    showKeyboard(lastFocusedView);
                }, 100);
            }
        });

        datePickerDialog.show(getSupportFragmentManager(), "DatePickerDialog");
    }


    @Override
    public void onDateSet(DatePickerDialog view, int year, int monthOfYear, int dayOfMonth) {
        isDatePickerShown = false;
        selectedDate.set(Calendar.YEAR, year);
        selectedDate.set(Calendar.MONTH, monthOfYear);
        selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
        updateDateHeader();
    }

    private void showMoodSelectorPopup(View anchorView, boolean focusAfter) {
        if (moodPopupWindow != null && moodPopupWindow.isShowing()) {
            moodPopupWindow.dismiss();
        }
        isMoodPopupShown = true;

        View popupView = LayoutInflater.from(this).inflate(R.layout.mood_selector_popup, null, false);
        GridLayout moodGrid = popupView.findViewById(R.id.moodGrid);
        moodGrid.removeAllViews();

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Mood mood : Mood.values()) {
            View moodItem = inflater.inflate(R.layout.mood_item, moodGrid, false);
            ImageView moodIcon = moodItem.findViewById(R.id.moodIcon);
            moodIcon.setImageResource(mood.getIconResId());

            moodItem.setOnClickListener(v -> {
                selectedMood = mood;
                selectedMoodIcon.setImageResource(selectedMood.getIconResId());
                isMoodPopupShown = false;
                moodPopupWindow.dismiss();
                if (lastFocusedView != null) {
                    new Handler().postDelayed(() -> {
                        lastFocusedView.requestFocus();
                        showKeyboard(lastFocusedView);
                    }, 100);
                }
            });

            moodGrid.addView(moodItem);
        }

        moodPopupWindow = new PopupWindow(popupView,
                GridLayout.LayoutParams.WRAP_CONTENT,
                GridLayout.LayoutParams.WRAP_CONTENT,
                true);

        moodPopupWindow.setOutsideTouchable(true);
        moodPopupWindow.setFocusable(true);

        moodPopupWindow.setOnDismissListener(() -> {
            isMoodPopupShown = false;
            if (lastFocusedView != null) {
                lastFocusedView.requestFocus();
                showKeyboard(lastFocusedView);
            }
        });

        moodPopupWindow.showAsDropDown(anchorView, 0, 0, Gravity.START);
        if (focusAfter) {
            new Handler().postDelayed(() -> {
                titleEditText.requestFocus();
                showKeyboard(titleEditText);
                lastFocusedView = titleEditText;
            }, 100);
        }
    }

    private void saveEntry() {
        String title = titleEditText.getText() != null ? titleEditText.getText().toString().trim() : "";
        String body = bodyEditText.getText() != null ? bodyEditText.getText().toString().trim() : "";
        long timestamp = selectedDate.getTimeInMillis();

        if (TextUtils.isEmpty(title) && TextUtils.isEmpty(body)) {
            String toastMessage = "Cannot save empty journal";
            Toast toast = Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT);
            toast.setGravity(Gravity.CENTER, 0, 0);
            toast.show();
            return;
        }

        boolean isDraft = TextUtils.isEmpty(title) || TextUtils.isEmpty(body);
        JournalEntry entry = isDraft
                ? new JournalEntry(title, body, timestamp, selectedMood, true)
                : new JournalEntry(title, body, timestamp, selectedMood);

        if (!isNewEntry && currentEntry != null) {
            entry.setId(currentEntry.getId());
            journalViewModel.update(entry);
        } else {
            journalViewModel.insert(entry);
        }

        currentEntry = entry;
        isEntrySaved = true;
        isInEditMode = false;

        String toastMessage;
        if (isDraft) {
            toastMessage = "Journal saved as draft";
        } else if (isNewEntry) {
            toastMessage = "Journal created";
        } else {
            toastMessage = "Journal updated";
        }

        Toast toast = Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT);
        toast.setGravity(Gravity.CENTER, 0, 0);
        toast.show();

        hideKeyboard();

        if (isNewEntry) {
            finish();
        } else {
            setupViewAppBar();
        }
    }


    private void observeAndLoadEntry(long entryId) {
        journalViewModel.getEntryById(entryId).observe(this, entry -> {
            if (entry != null) {
                currentEntry = entry;
                titleEditText.setText(entry.getTitle());
                bodyEditText.setText(entry.getBody());
                selectedDate.setTimeInMillis(entry.getTimestamp());
                selectedMood = entry.getMood();
                updateDateHeader();
                selectedMoodIcon.setImageResource(selectedMood.getIconResId());

                if (!isInEditMode) {
                    setupViewAppBar();
                } else {
                    setupEditAppBar();
                }
            }
        });
    }

    private void applyUiMode() {
        if (isInEditMode) {
            setupEditAppBar();
        } else {
            setupViewAppBar();
        }
    }

    private void showKeyboard(View view) {
        if (isMoodPopupShown) return; // do not show keyboard if mood popup is visible
        if (view == null) return;
        view.post(() -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
            }
        });
    }

    private void hideKeyboard() {
        View focusedView = getCurrentFocus();
        if (focusedView == null) return;
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(focusedView.getWindowToken(), 0);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_SELECTED_DATE, selectedDate.getTimeInMillis());
        outState.putInt(STATE_SELECTED_MOOD, selectedMood.ordinal());
        outState.putBoolean(STATE_DATE_PICKER_SHOWN, isDatePickerShown);
        outState.putBoolean(STATE_MOOD_POPUP_SHOWN, isMoodPopupShown);
        outState.putBoolean(STATE_IS_IN_EDIT_MODE, isInEditMode);

        if (lastFocusedView != null) {
            outState.putInt(STATE_LAST_FOCUS, lastFocusedView.getId());
        } else {
            outState.putInt(STATE_LAST_FOCUS, -1);
        }
    }
}