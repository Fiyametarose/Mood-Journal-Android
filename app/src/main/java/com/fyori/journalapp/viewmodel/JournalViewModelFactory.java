package com.fyori.journalapp.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.fyori.journalapp.data.JournalRepository;

public class JournalViewModelFactory implements ViewModelProvider.Factory {

    private final JournalRepository repository;

    public JournalViewModelFactory(JournalRepository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(JournalViewModel.class)) {
            return (T) new JournalViewModel(repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
