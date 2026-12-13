package com.example.stylemate;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AssistantFragment extends Fragment {

    private LinearLayout chatContainer;
    private ScrollView chatScrollView;
    private EditText messageInput;
    private TextView sendButton;

    private ExecutorService backgroundExecutor;

    private StyleMateResponseEngine responseEngine;

    private final Handler mainHandler =
            new Handler(Looper.getMainLooper());

    private boolean isRequestInProgress = false;

    public AssistantFragment() {
        // Required empty constructor
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_assistant,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        chatContainer = view.findViewById(
                R.id.assistant_chat_container
        );

        chatScrollView = view.findViewById(
                R.id.assistant_chat_scroll
        );

        messageInput = view.findViewById(
                R.id.assistant_message_input
        );

        sendButton = view.findViewById(
                R.id.assistant_send_button
        );

        TextView suggestionCasual = view.findViewById(
                R.id.suggestion_casual
        );

        TextView suggestionUniversity = view.findViewById(
                R.id.suggestion_university
        );

        TextView suggestionColors = view.findViewById(
                R.id.suggestion_colors
        );

        backgroundExecutor = Executors.newSingleThreadExecutor();

        showWelcomeMessage();

        sendButton.setOnClickListener(v ->
                sendMessage()
        );

        suggestionCasual.setOnClickListener(v ->
                sendSuggestedMessage(
                        "Suggest a casual outfit from my wardrobe."
                )
        );

        suggestionUniversity.setOnClickListener(v ->
                sendSuggestedMessage(
                        "What should I wear to university?"
                )
        );

        suggestionColors.setOnClickListener(v ->
                sendSuggestedMessage(
                        "Help me match clothing colors"
                )
        );
    }

    // -----------------------------------------
    // WELCOME MESSAGE
    // -----------------------------------------

    private void showWelcomeMessage() {

        addAssistantMessage(
                "Hello! I'm your StyleMate Fashion Assistant.\n\n" +
                        "I can help you plan outfits, match colors, " +
                        "and choose clothing for different occasions.\n\n" +
                        "Tell me where you're going or what style you're looking for!"
        );
    }

    // -----------------------------------------
    // SEND MESSAGE
    // -----------------------------------------

    private void sendMessage() {

        if (isRequestInProgress) {
            return;
        }

        String message = messageInput.getText()
                .toString()
                .trim();

        if (message.isEmpty()) {

            messageInput.setError("Please enter a message");

            return;
        }

        messageInput.setText("");

        sendToChatbot(message);
    }

    private void sendSuggestedMessage(String message) {

        if (isRequestInProgress) {
            return;
        }

        sendToChatbot(message);
    }

    // -----------------------------------------
    // OFFLINE CHATBOT PROCESSING
    // -----------------------------------------

    private void sendToChatbot(String message) {

        if (!isAdded()
                || backgroundExecutor == null
                || chatContainer == null) {

            return;
        }

        isRequestInProgress = true;

        sendButton.setEnabled(false);
        sendButton.setAlpha(0.6f);

        addUserMessage(message);

        addAssistantMessage("StyleMate is thinking...");

        int loadingMessageIndex =
                chatContainer.getChildCount() - 1;

        backgroundExecutor.execute(() -> {

            String response;

            try {

                // Initialize local AI engine when first required
                if (responseEngine == null) {

                    responseEngine = new StyleMateResponseEngine(
                            requireContext().getApplicationContext()
                    );
                }

                // Generate response locally on the device
                response = responseEngine.generateResponse(message);

            } catch (Exception e) {

                android.util.Log.e(
                        "StyleMateOfflineAI",
                        "Offline chatbot processing failed",
                        e
                );

                response =
                        "Sorry, StyleMate could not process your message.\n\n" +
                                "Please try again.";
            }

            final String finalResponse = response;

            mainHandler.post(() -> {

                if (!isAdded() || chatContainer == null) {
                    return;
                }

                if (loadingMessageIndex >= 0
                        && loadingMessageIndex < chatContainer.getChildCount()) {

                    chatContainer.removeViewAt(
                            loadingMessageIndex
                    );
                }

                addAssistantMessage(finalResponse);

                isRequestInProgress = false;

                if (sendButton != null) {

                    sendButton.setEnabled(true);
                    sendButton.setAlpha(1.0f);
                }
            });
        });
    }

    // -----------------------------------------
    // USER MESSAGE
    // -----------------------------------------

    private void addUserMessage(String message) {

        TextView textView = createMessageTextView(
                message,
                true
        );

        chatContainer.addView(textView);

        scrollToBottom();
    }

    // -----------------------------------------
    // ASSISTANT MESSAGE
    // -----------------------------------------

    private void addAssistantMessage(String message) {

        TextView textView = createMessageTextView(
                message,
                false
        );

        chatContainer.addView(textView);

        scrollToBottom();
    }

    // -----------------------------------------
    // PREMIUM CHAT MESSAGE STYLING
    // -----------------------------------------

    private TextView createMessageTextView(
            String message,
            boolean isUser) {

        TextView textView = new TextView(
                requireContext()
        );

        textView.setText(message);

        textView.setTextSize(14);
        textView.setLineSpacing(4f, 1.08f);
        textView.setIncludeFontPadding(true);

        textView.setTextColor(
                android.graphics.Color.parseColor(
                        isUser ? "#FFFFFF" : "#3F3028"
                )
        );

        textView.setPadding(
                18,
                15,
                18,
                15
        );

        textView.setBackgroundResource(
                isUser
                        ? R.drawable.bg_assistant_user_message
                        : R.drawable.bg_assistant_bot_message
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(
                0,
                8,
                0,
                8
        );

        if (isUser) {

            params.gravity =
                    android.view.Gravity.END;

        } else {

            params.gravity =
                    android.view.Gravity.START;

            params.width = (int) (
                    getResources()
                            .getDisplayMetrics()
                            .widthPixels * 0.88f
            );
        }

        textView.setLayoutParams(params);

        return textView;
    }

    // -----------------------------------------
    // AUTO SCROLL
    // -----------------------------------------

    private void scrollToBottom() {

        if (chatScrollView == null) {
            return;
        }

        chatScrollView.post(() ->
                chatScrollView.fullScroll(
                        View.FOCUS_DOWN
                )
        );
    }

    // -----------------------------------------
    // CLEANUP
    // -----------------------------------------

    @Override
    public void onDestroyView() {

        if (backgroundExecutor != null) {

            backgroundExecutor.shutdownNow();

            backgroundExecutor = null;
        }

        chatContainer = null;
        chatScrollView = null;
        messageInput = null;
        sendButton = null;

        super.onDestroyView();
    }
}