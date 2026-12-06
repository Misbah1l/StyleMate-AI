package com.example.stylemate;

import android.os.Bundle;
import android.util.Log;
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

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AssistantFragment extends Fragment {

    private static final String TAG = "StyleMateAPI";

    private static final String API_URL =
            "http://192.168.0.104:5000/chat";

    private LinearLayout chatContainer;
    private ScrollView chatScrollView;
    private EditText messageInput;
    private TextView sendButton;

    private ExecutorService networkExecutor;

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

        networkExecutor = Executors.newSingleThreadExecutor();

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

    private void showWelcomeMessage() {

        addAssistantMessage(
                "Hello! I'm your StyleMate Fashion Assistant.\n\n" +
                        "I can help you plan outfits, match colors, " +
                        "and choose clothing for different occasions.\n\n" +
                        "Tell me where you're going or what style you're looking for!"
        );
    }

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

    private void sendToChatbot(String message) {

        if (!isAdded() || networkExecutor == null) {
            return;
        }

        isRequestInProgress = true;

        sendButton.setEnabled(false);
        sendButton.setAlpha(0.6f);

        addUserMessage(message);

        addAssistantMessage("StyleMate is thinking...");

        int loadingMessageIndex =
                chatContainer.getChildCount() - 1;

        networkExecutor.execute(() -> {

            String response;

            try {

                Log.d(TAG, "Sending chat request to: " + API_URL);

                response = getChatbotResponse(message);

                Log.d(TAG, "Chat API response received successfully.");

            } catch (Exception e) {

                Log.e(
                        TAG,
                        "Chat API request failed",
                        e
                );

                response =
                        "I couldn't connect to the StyleMate AI server.\n\n" +
                                "Please check the connection and try again.";
            }

            final String finalResponse = response;

            if (!isAdded()) {
                return;
            }

            requireActivity().runOnUiThread(() -> {

                if (!isAdded() || chatContainer == null) {
                    return;
                }

                if (loadingMessageIndex >= 0 &&
                        loadingMessageIndex < chatContainer.getChildCount()) {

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

    private String getChatbotResponse(String message)
            throws Exception {

        HttpURLConnection connection = null;

        try {

            URL url = new URL(API_URL);

            connection = (HttpURLConnection)
                    url.openConnection();

            connection.setRequestMethod("POST");

            connection.setConnectTimeout(10000);
            connection.setReadTimeout(30000);

            connection.setDoOutput(true);

            connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            connection.setRequestProperty(
                    "Accept",
                    "application/json"
            );

            JSONObject requestBody = new JSONObject();

            requestBody.put(
                    "message",
                    message
            );

            byte[] requestBytes = requestBody
                    .toString()
                    .getBytes(StandardCharsets.UTF_8);

            try (OutputStream outputStream =
                         connection.getOutputStream()) {

                outputStream.write(requestBytes);
                outputStream.flush();
            }

            int responseCode =
                    connection.getResponseCode();

            Log.d(
                    TAG,
                    "HTTP response code: " + responseCode
            );

            InputStream inputStream;

            if (responseCode >= 200 &&
                    responseCode < 300) {

                inputStream = connection.getInputStream();

            } else {

                inputStream = connection.getErrorStream();

                if (inputStream == null) {
                    throw new Exception(
                            "Server returned HTTP " + responseCode
                    );
                }
            }

            StringBuilder responseBuilder =
                    new StringBuilder();

            try (BufferedReader reader =
                         new BufferedReader(
                                 new InputStreamReader(
                                         inputStream,
                                         StandardCharsets.UTF_8
                                 )
                         )) {

                String line;

                while ((line = reader.readLine()) != null) {

                    responseBuilder.append(line);
                }
            }

            JSONObject responseJson =
                    new JSONObject(
                            responseBuilder.toString()
                    );

            if (responseCode < 200 ||
                    responseCode >= 300) {

                String error = responseJson.optString(
                        "error",
                        "The chatbot server returned an error."
                );

                throw new Exception(error);
            }

            boolean success =
                    responseJson.optBoolean(
                            "success",
                            false
                    );

            if (!success) {

                return responseJson.optString(
                        "error",
                        "Sorry, I couldn't generate a response."
                );
            }

            String chatbotResponse =
                    responseJson.optString(
                            "response",
                            ""
                    );

            if (chatbotResponse.trim().isEmpty()) {

                return "I received an empty response. Please try again.";
            }

            return chatbotResponse;

        } finally {

            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private void addUserMessage(String message) {

        TextView textView = createMessageTextView(
                message,
                true
        );

        chatContainer.addView(textView);

        scrollToBottom();
    }

    private void addAssistantMessage(String message) {

        TextView textView = createMessageTextView(
                message,
                false
        );

        chatContainer.addView(textView);

        scrollToBottom();
    }

    // Premium chat message styling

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

    @Override
    public void onDestroyView() {

        if (networkExecutor != null) {
            networkExecutor.shutdownNow();
            networkExecutor = null;
        }

        chatContainer = null;
        chatScrollView = null;
        messageInput = null;
        sendButton = null;

        super.onDestroyView();
    }
}
