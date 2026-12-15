package com.example.cookbookapp.activities;

import android.text.Editable;
import android.text.TextWatcher;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Shared form validation helper so errors clear immediately when the user edits a field.
 */
public final class FormHelper {

    private FormHelper() {}

    public static void clearErrorOnType(TextInputLayout layout, TextInputEditText editText) {
        if (layout == null || editText == null) return;
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (layout.getError() != null) {
                    layout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
}
