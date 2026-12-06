package com.example.stylemate;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.google.android.material.snackbar.Snackbar;

public class StyleMateMessage {

    private static final String DARK_BROWN = "#6B5143";
    private static final String CREAM = "#F8F5F0";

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

        // Custom rounded background
        GradientDrawable background = new GradientDrawable();

        background.setColor(Color.parseColor(DARK_BROWN));

        background.setCornerRadius(
                dp(anchor, 16)
        );

        snackbarView.setBackground(background);

        // Soft elevation
        snackbarView.setElevation(
                dp(anchor, 8)
        );

        // Add margins
        ViewGroup.LayoutParams params =
                snackbarView.getLayoutParams();

        if (params instanceof ViewGroup.MarginLayoutParams) {

            ViewGroup.MarginLayoutParams marginParams =
                    (ViewGroup.MarginLayoutParams) params;

            int margin = dp(anchor, 16);

            marginParams.setMargins(
                    margin,
                    margin,
                    margin,
                    dp(anchor, 12)
            );

            snackbarView.setLayoutParams(marginParams);
        }

        // Style message text
        TextView messageView = snackbarView.findViewById(
                com.google.android.material.R.id.snackbar_text
        );

        if (messageView != null) {

            messageView.setTextColor(
                    Color.parseColor(CREAM)
            );

            messageView.setTextSize(14);

            messageView.setMaxLines(3);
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