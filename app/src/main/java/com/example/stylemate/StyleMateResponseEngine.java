package com.example.stylemate;

import android.content.Context;

import java.util.Arrays;
import java.util.Locale;

public class StyleMateResponseEngine {

    private final StyleMateNlpEngine nlpEngine;
    private final StyleMateWardrobeEngine wardrobeEngine;
    private final Context context;

    private String lastIntent = null;
    private String lastTopic = null;
    private String lastOccasion = "";
    private String lastRequestedStyle = "";

    private boolean isRomanUrdu = false;

    public StyleMateResponseEngine(Context context) throws Exception {

        this.context = context.getApplicationContext();

        nlpEngine = new StyleMateNlpEngine(this.context);
        wardrobeEngine = new StyleMateWardrobeEngine();
    }

    public String generateResponse(String input) {

        if (input == null || input.trim().isEmpty()) {
            return "Please enter a message so I can help you.";
        }

        String message = normalize(input);

        isRomanUrdu = detectRomanUrdu(message);

        StyleMateNlpEngine.Prediction prediction =
                nlpEngine.predict(input);

        String intent = prediction.intent;

        double confidence = prediction.confidence * 100.0;

        // Specific fashion topics
        String topic = detectSpecificTopic(message);

        if (topic != null) {

            lastTopic = topic;
            lastIntent = "fashion_advice";

            return getTopicResponse(topic);
        }

        // Weather requests
        String weather = detectWeather(message);

        if (weather != null) {

            lastIntent = "weather_styling";

            return getWeatherResponse(weather);
        }

        // Follow-up messages
        if (isFollowUp(message)) {

            return handleFollowUp(message);
        }

        // Detect requested style and occasion
        String style = detectStyle(message);
        String occasion = detectOccasion(message);

        if (!style.isEmpty()) {
            lastRequestedStyle = style;
        }

        if (!occasion.isEmpty()) {
            lastOccasion = occasion;
        }

        // Outfit recommendation requests
        if (isOutfitRequest(message, intent)) {

            lastIntent = occasion.isEmpty()
                    ? "outfit_recommendation"
                    : "occasion_styling";

            String response = wardrobeEngine.recommendOutfit(
                    context,
                    lastRequestedStyle,
                    occasion
            );

            return localizeWardrobeResponse(response);
        }

        // Wardrobe query
        if (intent.equals("wardrobe_query")) {

            lastIntent = "wardrobe_query";

            String response =
                    wardrobeEngine.getWardrobeSummary(context);

            return localizeWardrobeResponse(response);
        }

        // Intent confidence check
        if (confidence < 20) {
            return isRomanUrdu
                    ? "Maaf kijiye, mujhe aapka sawal samajh nahi aya. Aap fashion ya outfit ke bare mein pooch sakti hain."
                    : "I'm sorry, I couldn't understand that. You can ask me about fashion, outfits or your wardrobe.";
        }

        // Greeting
        if (intent.equals("greeting")) {

            lastIntent = "greeting";

            return isRomanUrdu
                    ? "Assalam-o-Alaikum! Main StyleMate hoon. Aapko outfit selection aur fashion styling mein help kar sakti hoon."
                    : "Hello! I'm StyleMate, your personal fashion assistant. How can I help you today?";
        }

        // Thanks
        if (intent.equals("thanks")) {

            lastIntent = "thanks";

            return isRomanUrdu
                    ? "Aapka welcome hai! StyleMate se fashion help lene ke liye shukriya."
                    : "You're welcome! I'm always happy to help with your fashion questions.";
        }

        // Goodbye
        if (intent.equals("goodbye")) {

            lastIntent = null;
            lastTopic = null;
            lastOccasion = "";
            lastRequestedStyle = "";

            return isRomanUrdu
                    ? "Allah Hafiz! StyleMate use karne ka shukriya."
                    : "Goodbye! Thank you for using StyleMate.";
        }

        // General fashion intents
        if (intent.equals("color_matching")) {

            lastIntent = intent;

            return getColorMatchingResponse();
        }

        if (intent.equals("clothing_combinations")) {

            lastIntent = intent;

            return getCombinationResponse();
        }

        if (intent.equals("fashion_advice")) {

            lastIntent = intent;

            return isRomanUrdu
                    ? "Fashion mein apne personal style, comfort aur colors ke combination ko importance dein. Aap kis type ki styling ke bare mein jan'na chahti hain?"
                    : "Good fashion styling is about combining suitable colors, comfortable clothing and your personal style. What would you like to explore?";
        }

        if (intent.equals("fashion_conversation")) {

            lastIntent = intent;

            return isRomanUrdu
                    ? "Minimal aur elegant outfits ke liye neutral colors aur simple combinations achay rehte hain."
                    : "Minimal and elegant fashion often works well with neutral colors, simple designs and coordinated outfits.";
        }

        if (intent.equals("weather_styling")) {

            lastIntent = intent;

            return isRomanUrdu
                    ? "Mausam ke mutabiq comfortable aur suitable clothing select karein."
                    : "Choose comfortable clothing according to the weather conditions.";
        }

        if (intent.equals("occasion_styling")
                || intent.equals("outfit_recommendation")) {

            lastIntent = intent;

            return isRomanUrdu
                    ? "Aap kis occasion ke liye outfit chahti hain? Jaise university, wedding, party ya office?"
                    : "Which occasion are you dressing for? For example, university, wedding, party or office?";
        }

        if (intent.equals("follow_up")) {

            return isRomanUrdu
                    ? "Aap kis cheez ke bare mein mazeed jan'na chahti hain?"
                    : "What would you like to know more about?";
        }

        return isRomanUrdu
                ? "Main aapki fashion styling mein help kar sakti hoon. Aap apna question thora detail mein batayein."
                : "I can help with fashion styling, outfit recommendations, color combinations and wardrobe management. Could you tell me a little more?";
    }

    // -----------------------------------------
    // LANGUAGE DETECTION
    // -----------------------------------------

    private boolean detectRomanUrdu(String text) {

        String[] markers = {
                "mujhe", "kya", "kaise", "kaisa",
                "pehnu", "pehnun", "kapray",
                "kapre", "acha", "achi", "hai",
                "hain", "chahiye", "batao",
                "btao", "karo", "karna",
                "meri", "mera", "mere",
                "shukriya", "bohat", "sath",
                "ke liye", "mein", "mausam"
        };

        for (String marker : markers) {

            if (text.contains(marker)) {
                return true;
            }
        }

        return false;
    }

    // -----------------------------------------
    // NORMALIZATION
    // -----------------------------------------

    private String normalize(String text) {

        return text.toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("\\s+", " ");
    }

    // -----------------------------------------
    // STYLE DETECTION
    // -----------------------------------------

    private String detectStyle(String text) {

        if (containsAny(text,
                "casual", "everyday", "relaxed",
                "daily wear")) {

            return "casual";
        }

        if (containsAny(text,
                "elegant", "classy",
                "sophisticated")) {

            return "elegant";
        }

        if (containsAny(text,
                "minimalist", "minimal",
                "simple style")) {

            return "minimalist";
        }

        return "";
    }

    // -----------------------------------------
    // OCCASION DETECTION
    // -----------------------------------------

    private String detectOccasion(String text) {

        String[][] occasions = {

                {"wedding", "marriage", "shaadi", "shadi", "bridal event"},

                {"nikkah", "nikah"},

                {"mehndi"},

                {"mayun", "mayoon"},

                {"baraat", "barat"},

                {"walima", "reception"},

                {"engagement", "mangni"},

                {"party", "celebration", "get together", "night out"},

                {"birthday"},

                {"office", "workplace", "professional meeting", "interview"},

                {"university", "uni", "college", "campus", "lecture", "class"},

                {"formal", "formal event"},

                {"casual", "outing", "shopping", "daily wear", "everyday"}
        };

        String[] names = {
                "wedding",
                "nikkah",
                "mehndi",
                "mayun",
                "baraat",
                "walima",
                "engagement",
                "party",
                "birthday",
                "office",
                "university",
                "formal",
                "casual"
        };

        for (int i = 0; i < occasions.length; i++) {

            if (containsAny(text, occasions[i])) {
                return names[i];
            }
        }

        return "";
    }

    // -----------------------------------------
    // OUTFIT REQUEST DETECTION
    // -----------------------------------------

    private boolean isOutfitRequest(
            String text,
            String intent
    ) {

        boolean outfitPhrase = containsAny(
                text,

                "outfit",
                "what should i wear",
                "what can i wear",
                "suggest me",
                "recommend me",
                "style me",
                "outfit suggest",
                "outfit recommend",
                "suggest an outfit",
                "suggest outfit",
                "recommend an outfit",
                "recommend outfit",
                "wear for",
                "dress for",
                "outfit for",
                "styling for",
                "kya pehnu",
                "kya pehnun",
                "kapray suggest",
                "kapre suggest",
                "outfit suggest karo",
                "outfit recommend karo",
                "mujhe pehnay ke liye"
        );

        boolean occasionRequest =
                !detectOccasion(text).isEmpty();

        return outfitPhrase
                || (occasionRequest
                && (intent.equals("occasion_styling")
                || intent.equals("outfit_recommendation")));
    }

    // -----------------------------------------
    // WEATHER DETECTION
    // -----------------------------------------

    private String detectWeather(String text) {

        if (containsAny(text,
                "rainy", "rain", "raining",
                "barish", "baarish",
                "rainy day", "wet weather")) {

            return "rainy";
        }

        if (containsAny(text,
                "summer", "hot weather",
                "hot day", "garmi",
                "garam mausam", "dhoop")) {

            return "summer";
        }

        if (containsAny(text,
                "winter", "cold", "chilly",
                "thand", "sardi",
                "thanday mausam", "snow")) {

            return "winter";
        }

        if (containsAny(text,
                "windy", "wind",
                "hawa", "tez hawa")) {

            return "windy";
        }

        return null;
    }

    private String getWeatherResponse(String weather) {

        switch (weather) {

            case "rainy":

                return isRomanUrdu
                        ? "Barish ke din light waterproof jacket, comfortable trousers aur water-resistant shoes achay rehte hain."
                        : "On rainy days, consider a light waterproof jacket, comfortable trousers and water-resistant shoes.";

            case "summer":

                return isRomanUrdu
                        ? "Garmi mein breathable cotton ya linen clothing aur light colors comfortable rehte hain."
                        : "During summer, breathable cotton or linen clothing and light colors are comfortable choices.";

            case "winter":

                return isRomanUrdu
                        ? "Sardi mein sweater ke saath warm jacket aur comfortable trousers pehnein."
                        : "During winter, layer a sweater with a warm jacket and comfortable trousers.";

            case "windy":

                return isRomanUrdu
                        ? "Tez hawa mein lightweight jacket, trousers aur closed shoes suitable rehte hain."
                        : "On windy days, a lightweight jacket, trousers and closed shoes are suitable.";

            default:

                return "Choose comfortable clothing according to the weather.";
        }
    }

    // -----------------------------------------
    // SPECIFIC FASHION TOPICS
    // -----------------------------------------

    private String detectSpecificTopic(String text) {

        if (containsAny(text,
                "wardrobe essentials",
                "wardrobe basics",
                "basic wardrobe")) {

            return "wardrobe_essentials";
        }

        if (containsAny(text,
                "minimal fashion",
                "minimalist fashion")) {

            return "minimal_fashion";
        }

        if (containsAny(text,
                "white shirt",
                "white top")) {

            if (containsAny(text, "jeans", "denim")) {
                return "white_shirt_jeans";
            }
        }

        if (containsAny(text,
                "black trousers",
                "black pants")) {

            return "black_trousers";
        }

        if (containsAny(text,
                "denim jacket",
                "jeans jacket")) {

            return "denim_jacket";
        }

        if (containsAny(text,
                "beige trousers",
                "beige pants")) {

            return "beige_trousers";
        }

        return null;
    }

    private String getTopicResponse(String topic) {

        switch (topic) {

            case "wardrobe_essentials":

                return isRomanUrdu
                        ? "A useful wardrobe mein basic shirts, comfortable trousers, jeans, neutral tops aur versatile shoes shamil ho sakte hain."
                        : "Useful wardrobe essentials include basic shirts, comfortable trousers, jeans, neutral tops and versatile shoes.";

            case "minimal_fashion":

                return isRomanUrdu
                        ? "Minimal fashion mein simple designs, neutral colors aur coordinated outfits ko preference di jati hai."
                        : "Minimal fashion focuses on simple designs, neutral colors and coordinated outfits.";

            case "white_shirt_jeans":

                return isRomanUrdu
                        ? "White shirt aur blue jeans aik classic combination hai. White sneakers ya simple accessories is look ke saath achay lagte hain."
                        : "A white shirt with blue jeans is a classic combination. White sneakers and simple accessories complement this look.";

            case "black_trousers":

                return isRomanUrdu
                        ? "Black trousers ke saath white, beige, light blue aur pastel tops achay combinations bana sakte hain."
                        : "Black trousers pair well with white, beige, light blue and pastel-colored tops.";

            case "denim_jacket":

                return isRomanUrdu
                        ? "Denim jacket ko basic T-shirt, casual top aur comfortable trousers ke saath style kiya ja sakta hai."
                        : "A denim jacket can be styled with a basic T-shirt, casual top and comfortable trousers.";

            case "beige_trousers":

                return isRomanUrdu
                        ? "Beige trousers ke saath white, black, brown aur blue tops achay combinations hain."
                        : "Beige trousers pair nicely with white, black, brown and blue tops.";

            default:

                return isRomanUrdu
                        ? "Main aapki fashion styling mein help kar sakti hoon."
                        : "I can help you with fashion styling.";
        }
    }

    // -----------------------------------------
    // COLOR MATCHING
    // -----------------------------------------

    private String getColorMatchingResponse() {

        return isRomanUrdu
                ? "Color matching ke liye neutral shades jaise black, white aur beige versatile hain. Blue ke saath white aur beige bhi achay combinations hain. Aap kis color ke saath matching chahti hain?"
                : "Neutral shades such as black, white and beige are versatile. Blue also pairs well with white and beige. Which color would you like to match?";
    }

    // -----------------------------------------
    // CLOTHING COMBINATIONS
    // -----------------------------------------

    private String getCombinationResponse() {

        return isRomanUrdu
                ? "Clothing combinations mein colors, patterns aur overall balance important hain. Neutral bottoms ke saath different tops easily coordinate ho sakte hain."
                : "Good clothing combinations balance colors, patterns and overall coordination. Neutral bottoms can work well with many different tops.";
    }

    // -----------------------------------------
    // FOLLOW-UP DETECTION
    // -----------------------------------------

    private boolean isFollowUp(String text) {

        return containsAny(text,

                "another outfit",
                "different outfit",
                "more options",
                "other options",
                "another one",
                "different color",
                "another color",
                "why",
                "explain",
                "explain more",
                "tell me more",
                "aur batao",
                "mazeed batao",
                "koi aur",
                "dusra outfit",
                "different suggest karo",
                "koi aur color",
                "kyun",
                "wajah"
        );
    }

    private String handleFollowUp(String text) {

        if (lastIntent == null) {

            return isRomanUrdu
                    ? "Aap kis cheez ke bare mein mazeed jan'na chahti hain?"
                    : "What would you like to know more about?";
        }

        if (containsAny(text,
                "why", "explain",
                "explain more", "wajah", "kyun")) {

            return isRomanUrdu
                    ? "Maine ye suggestion style aur occasion ko madde nazar rakh kar diya hai. Aap apni wardrobe ke items aur preferences ke mutabiq outfit select kar sakti hain."
                    : "This suggestion considers the requested style and occasion. The outfit is selected from your saved wardrobe.";
        }

        if (lastIntent.equals("outfit_recommendation")
                || lastIntent.equals("occasion_styling")) {

            String response = wardrobeEngine.recommendOutfit(
                    context,
                    lastRequestedStyle,
                    lastOccasion
            );

            return localizeWardrobeResponse(response);
        }

        if (lastIntent.equals("weather_styling")) {

            String weather = detectWeather(text);

            if (weather != null) {
                return getWeatherResponse(weather);
            }

            return isRomanUrdu
                    ? "Aap kis mausam ke liye styling chahti hain?"
                    : "Which weather condition would you like outfit advice for?";
        }

        if (lastIntent.equals("color_matching")) {
            return getColorMatchingResponse();
        }

        return isRomanUrdu
                ? "Aap apna sawal thora detail mein batayein."
                : "Could you explain what you would like to know a little more?";
    }

    // -----------------------------------------
    // WARDROBE RESPONSE LOCALIZATION
    // -----------------------------------------

    private String localizeWardrobeResponse(String response) {

        if (!isRomanUrdu) {
            return response;
        }

        if (response.contains("Your wardrobe is currently empty")) {

            return "Aapki wardrobe abhi empty hai. Pehle kuch clothing items add karein!";
        }

        if (response.contains("I couldn't find suitable outfits")) {

            return "Aapki wardrobe mein suitable outfit nahi mila. Mazeed tops, bottoms ya dresses add karein.";
        }

        if (response.contains("Based on your saved wardrobe")) {

            return response
                    .replace(
                            "Based on your saved wardrobe, here is an outfit suggestion:",
                            "Aapki saved wardrobe ke mutabiq ye outfit suggestion hai:"
                    )
                    .replace("Requested Style:", "Requested Style:")
                    .replace("Occasion:", "Occasion:")
                    .replace(
                            "This suggestion uses items from your saved wardrobe.",
                            "Ye suggestion aapki saved wardrobe ke items use karti hai."
                    );
        }

        if (response.contains("Here is your wardrobe summary:")) {

            return response.replace(
                    "Here is your wardrobe summary:",
                    "Aapki wardrobe ki summary:"
            );
        }

        return response;
    }

    // -----------------------------------------
    // COMMON TEXT MATCHING
    // -----------------------------------------

    private boolean containsAny(
            String text,
            String... words
    ) {

        for (String word : words) {

            if (text.contains(word)) {
                return true;
            }
        }

        return false;
    }

    public boolean isModelLoaded() {
        return nlpEngine.isLoaded();
    }
}