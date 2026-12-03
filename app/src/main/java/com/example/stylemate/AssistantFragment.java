package com.example.stylemate;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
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

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AssistantFragment extends Fragment {

    private LinearLayout chatContainer;
    private ScrollView chatScrollView;
    private EditText messageInput;

    private final List<String> wardrobeItems = new ArrayList<>();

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

        TextView sendButton = view.findViewById(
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

        loadWardrobe();

        showWelcomeMessage();

        sendButton.setOnClickListener(v -> sendMessage());

        suggestionCasual.setOnClickListener(v ->
                sendSuggestedMessage(
                        "Suggest a casual outfit"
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

        String message = messageInput.getText()
                .toString()
                .trim();

        if (message.isEmpty()) {
            messageInput.setError("Please enter a message");
            return;
        }

        messageInput.setText("");

        addUserMessage(message);

        String response = generateResponse(message);

        addAssistantMessage(response);
    }

    private void sendSuggestedMessage(String message) {

        addUserMessage(message);

        String response = generateResponse(message);

        addAssistantMessage(response);
    }

    private void loadWardrobe() {

        wardrobeItems.clear();

        SharedPreferences preferences =
                requireContext().getSharedPreferences(
                        "StyleMateWardrobe",
                        Context.MODE_PRIVATE
                );

        String savedItems = preferences.getString(
                "clothing_items",
                "[]"
        );

        try {

            JSONArray array = new JSONArray(savedItems);

            for (int i = 0; i < array.length(); i++) {

                JSONObject item = array.getJSONObject(i);

                String name = item.optString("name", "");
                String category = item.optString("category", "");

                if (!name.trim().isEmpty()) {

                    String displayName = name;

                    if (!category.trim().isEmpty()) {
                        displayName += " (" + category + ")";
                    }

                    wardrobeItems.add(displayName);
                }
            }

        } catch (Exception e) {
            wardrobeItems.clear();
        }
    }

    private String generateResponse(String message) {

        String text = message.toLowerCase(Locale.ROOT);

        if (containsAny(text,
                "university", "college", "campus", "class")) {

            return suggestOutfit(
                    "University",
                    "For university, try a comfortable and polished outfit. " +
                            "Choose breathable clothing and comfortable shoes."
            );
        }

        if (containsAny(text,
                "party", "birthday", "celebration")) {

            return suggestOutfit(
                    "Party",
                    "For a party, choose a stylish outfit that feels " +
                            "comfortable and suits the event. " +
                            "You can add a simple accessory to complete the look."
            );
        }

        if (containsAny(text,
                "office", "work", "meeting")) {

            return suggestOutfit(
                    "Office",
                    "For an office or meeting, try a neat shirt or blouse " +
                            "with tailored trousers or a skirt. " +
                            "Keep the colors coordinated for a polished look."
            );
        }

        if (containsAny(text,
                "formal", "wedding", "ceremony")) {

            return suggestOutfit(
                    "Formal",
                    "For a formal event, consider a dress, a coordinated " +
                            "traditional outfit, or a tailored combination. " +
                            "Elegant neutral colors can work well."
            );
        }

        if (containsAny(text,
                "casual", "everyday", "daily")) {

            return suggestOutfit(
                    "Casual",
                    "For a casual look, pair a comfortable top with jeans " +
                            "or trousers. Add sneakers or flats for an easy " +
                            "everyday outfit."
            );
        }

        if (containsAny(text,
                "color", "colour", "match", "matching")) {

            return "For easy color matching, try these combinations:\n\n" +
                    "• Cream + beige\n" +
                    "• White + blue denim\n" +
                    "• Brown + ivory\n" +
                    "• Black + grey\n" +
                    "• Olive + cream\n\n" +
                    "You can also choose one main color and keep the " +
                    "remaining pieces in neutral shades.";
        }

        if (containsAny(text,
                "wardrobe", "closet", "my clothes", "my clothing")) {

            return getWardrobeResponse();
        }

        if (containsAny(text, "hello", "hi", "hey")) {

            return "Hello! Tell me the occasion, style, or clothing " +
                    "items you're planning to wear. I'll help you " +
                    "put together an outfit.";
        }

        return "I can help you with outfit ideas, occasion-based " +
                "styling, wardrobe combinations, and color matching.\n\n" +
                "Try asking:\n" +
                "• What should I wear to university?\n" +
                "• Suggest a casual outfit\n" +
                "• Help me match clothing colors\n" +
                "• Suggest an outfit for a party";
    }

    private String suggestOutfit(
            String occasion,
            String generalAdvice) {

        StringBuilder response = new StringBuilder();

        response.append(generalAdvice);

        if (!wardrobeItems.isEmpty()) {

            response.append(
                    "\n\nFrom your wardrobe, you could consider:"
            );

            int count = Math.min(wardrobeItems.size(), 4);

            for (int i = 0; i < count; i++) {

                response.append("\n• ")
                        .append(wardrobeItems.get(i));
            }

            response.append(
                            "\n\nTry combining suitable pieces from these " +
                                    "items for your "
                    ).append(occasion.toLowerCase(Locale.ROOT))
                    .append(" look.");

        } else {

            response.append(
                    "\n\nYour digital wardrobe is currently empty. " +
                            "Add clothing items to your Wardrobe so I can " +
                            "include them in future suggestions."
            );
        }

        return response.toString();
    }

    private String getWardrobeResponse() {

        if (wardrobeItems.isEmpty()) {

            return "Your digital wardrobe doesn't have any saved " +
                    "clothing items yet.\n\n" +
                    "Open My Digital Wardrobe and add some items. " +
                    "Then I can use them when suggesting outfits.";
        }

        StringBuilder response = new StringBuilder();

        response.append(
                "I found these items in your digital wardrobe:\n\n"
        );

        for (String item : wardrobeItems) {

            response.append("• ")
                    .append(item)
                    .append("\n");
        }

        response.append(
                "\nYou can ask me to suggest an outfit for " +
                        "university, casual wear, office, or a party."
        );

        return response.toString();
    }

    private boolean containsAny(
            String text,
            String... keywords) {

        for (String keyword : keywords) {

            if (text.contains(keyword)) {
                return true;
            }
        }

        return false;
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

        // Readable typography
        textView.setTextSize(14);
        textView.setLineSpacing(4f, 1.08f);
        textView.setIncludeFontPadding(true);

        // Message text colors
        textView.setTextColor(
                android.graphics.Color.parseColor(
                        isUser ? "#FFFFFF" : "#3F3028"
                )
        );

        // Comfortable card spacing
        textView.setPadding(
                18,
                15,
                18,
                15
        );

        // Different backgrounds for user and assistant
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

            params.gravity = android.view.Gravity.END;

        } else {

            params.gravity = android.view.Gravity.START;

            params.width = (int) (
                    getResources().getDisplayMetrics().widthPixels * 0.88f
            );
        }

        textView.setLayoutParams(params);

        return textView;
    }

    private void scrollToBottom() {

        chatScrollView.post(() ->
                chatScrollView.fullScroll(
                        View.FOCUS_DOWN
                )
        );
    }
}