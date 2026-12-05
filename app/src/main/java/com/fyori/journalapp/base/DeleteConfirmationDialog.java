package com.fyori.journalapp.base;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.fyori.journalapp.R;

public class DeleteConfirmationDialog extends Dialog {

    public interface DeleteDialogListener {
        void onDeleteConfirmed();
        void onCancel();
    }

    private final DeleteDialogListener listener;

    public DeleteConfirmationDialog(@NonNull Context context, DeleteDialogListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_delete_confirmation);

        TextView deleteButton = findViewById(R.id.deleteButton);
        TextView cancelButton = findViewById(R.id.cancelButton);

        deleteButton.setOnClickListener(v -> {
            listener.onDeleteConfirmed();
            dismiss();
        });

        cancelButton.setOnClickListener(v -> {
            listener.onCancel();
            dismiss();
        });

        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            WindowManager.LayoutParams params = window.getAttributes();
            params.width = WindowManager.LayoutParams.WRAP_CONTENT;
            params.height = WindowManager.LayoutParams.WRAP_CONTENT;
            window.setAttributes(params);
        }
    }
}
