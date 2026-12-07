package com.example.stylemate;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.util.TypedValue;

import com.google.android.material.snackbar.Snackbar;

public class StyleMateMessage {

    private static final String DEEP_MOCHA = "#49352D";
    private static final String TEXT_CREAM = "#F8F5F0";

    private StyleMateMessage() {
        // Prevent object creation
    }

    public static void show(View anchor, String message) {

        if (anchor == null || message == null || message.trim().isEmpty()) {
            return;
        }

        Snackbar snackbar = Snackbar.make(
                anchor,
                message,
                Snackbar.LENGTH_LONG
        );

        View snackbarView = snackbar.getView();

        // Deep mocha background
        GradientDrawable background = new GradientDrawable();

        background.setColor(Color.parseColor(DEEP_MOCHA));

        background.setCornerRadius(dp(anchor, 18));

        // Remove Material theme tint
        snackbarView.setBackgroundTintList(null);

        snackbarView.setBackground(background);

        // Soft elevation
        snackbarView.setElevation(dp(anchor, 8));

        // Add margins
        ViewGroup.LayoutParams params =
                snackbarView.getLayoutParams();

        if (params instanceof ViewGroup.MarginLayoutParams) {

            ViewGroup.MarginLayoutParams marginParams =
                    (ViewGroup.MarginLayoutParams) params;

            int horizontalMargin = dp(anchor, 16);
            int bottomMargin = dp(anchor, 16);

            marginParams.setMargins(
                    horizontalMargin,
                    dp(anchor, 8),
                    horizontalMargin,
                    bottomMargin
            );

            snackbarView.setLayoutParams(marginParams);
        }

        // Style message text
        TextView messageView = snackbarView.findViewById(
                com.google.android.material.R.id.snackbar_text
        );

        if (messageView != null) {

            messageView.setTextColor(
                    Color.parseColor(TEXT_CREAM)
            );

            messageView.setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    16
            );

            messageView.setMaxLines(4);

            messageView.setLineSpacing(
                    dp(anchor, 2),
                    1.0f
            );
        }

        snackbar.show();
    }

    private static int dp(View view, int value) {

        return (int) (
                value * view.getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }
}