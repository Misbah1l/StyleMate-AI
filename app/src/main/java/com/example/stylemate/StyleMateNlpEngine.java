package com.example.stylemate;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StyleMateNlpEngine {

    private static final String MODEL_FILE = "stylemate_nlp_model.json";

    private final Map<String, Integer> wordVocabulary = new HashMap<>();
    private final Map<String, Integer> charVocabulary = new HashMap<>();

    private double[] wordIdf;
    private double[] charIdf;

    private double[][] coefficients;
    private double[] intercepts;
    private String[] classes;

    private int wordFeatureCount;
    private int charFeatureCount;

    private boolean isLoaded = false;

    private static final Pattern WORD_PATTERN =
            Pattern.compile("[\\p{L}\\p{N}_]{2,}");

    public static class Prediction {

        public final String intent;
        public final double confidence;

        public Prediction(String intent, double confidence) {
            this.intent = intent;
            this.confidence = confidence;
        }
    }

    public StyleMateNlpEngine(Context context) throws Exception {
        loadModel(context);
    }

    private void loadModel(Context context) throws Exception {

        StringBuilder jsonBuilder = new StringBuilder();

        try (InputStream input =
                     context.getAssets().open(MODEL_FILE);

             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(
                             input,
                             StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }
        }

        JSONObject root = new JSONObject(jsonBuilder.toString());

        JSONObject wordData = root.getJSONObject("word_vectorizer");
        JSONObject charData = root.getJSONObject("character_vectorizer");
        JSONObject classifier = root.getJSONObject("classifier");

        JSONArray wordTerms = wordData.getJSONArray("vocabulary");
        JSONArray charTerms = charData.getJSONArray("vocabulary");

        JSONArray wordIdfArray = wordData.getJSONArray("idf");
        JSONArray charIdfArray = charData.getJSONArray("idf");

        wordFeatureCount = wordTerms.length();
        charFeatureCount = charTerms.length();

        wordIdf = new double[wordFeatureCount];
        charIdf = new double[charFeatureCount];

        for (int i = 0; i < wordFeatureCount; i++) {
            wordVocabulary.put(wordTerms.getString(i), i);
            wordIdf[i] = wordIdfArray.getDouble(i);
        }

        for (int i = 0; i < charFeatureCount; i++) {
            charVocabulary.put(charTerms.getString(i), i);
            charIdf[i] = charIdfArray.getDouble(i);
        }

        JSONArray classArray = classifier.getJSONArray("classes");
        JSONArray coefficientArray =
                classifier.getJSONArray("coefficients");

        JSONArray interceptArray =
                classifier.getJSONArray("intercepts");

        int classCount = classArray.length();

        classes = new String[classCount];
        coefficients = new double[classCount][];
        intercepts = new double[classCount];

        for (int i = 0; i < classCount; i++) {

            classes[i] = classArray.getString(i);

            intercepts[i] = interceptArray.getDouble(i);

            JSONArray row = coefficientArray.getJSONArray(i);

            coefficients[i] = new double[row.length()];

            for (int j = 0; j < row.length(); j++) {
                coefficients[i][j] = row.getDouble(j);
            }
        }

        if (coefficients.length != classes.length) {
            throw new Exception("Invalid classifier dimensions.");
        }

        for (double[] row : coefficients) {
            if (row.length != wordFeatureCount + charFeatureCount) {
                throw new Exception("Invalid feature dimensions.");
            }
        }

        isLoaded = true;
    }

    public boolean isLoaded() {
        return isLoaded;
    }

    public Prediction predict(String input) {

        if (!isLoaded) {
            throw new IllegalStateException("NLP model is not loaded.");
        }

        if (input == null || input.trim().isEmpty()) {
            return new Prediction("unknown", 0.0);
        }

        String text = input.toLowerCase(Locale.ROOT);

        Map<Integer, Double> wordFeatures =
                createWordFeatures(text);

        Map<Integer, Double> charFeatures =
                createCharacterFeatures(text);

        double[] scores = new double[classes.length];

        for (int c = 0; c < classes.length; c++) {

            double score = intercepts[c];

            for (Map.Entry<Integer, Double> entry :
                    wordFeatures.entrySet()) {

                int index = entry.getKey();

                score += coefficients[c][index] *
                        entry.getValue();
            }

            for (Map.Entry<Integer, Double> entry :
                    charFeatures.entrySet()) {

                int index = wordFeatureCount + entry.getKey();

                score += coefficients[c][index] *
                        entry.getValue();
            }

            scores[c] = score;
        }

        return calculatePrediction(scores);
    }

    private Map<Integer, Double> createWordFeatures(String text) {

        Map<String, Integer> counts = new HashMap<>();

        ArrayList<String> tokens = new ArrayList<>();

        Matcher matcher = WORD_PATTERN.matcher(text);

        while (matcher.find()) {
            tokens.add(matcher.group());
        }

        // Unigrams
        for (String token : tokens) {
            counts.merge(token, 1, Integer::sum);
        }

        // Bigrams
        for (int i = 0; i < tokens.size() - 1; i++) {

            String bigram =
                    tokens.get(i) + " " + tokens.get(i + 1);

            counts.merge(bigram, 1, Integer::sum);
        }

        Map<Integer, Double> features = new HashMap<>();

        for (Map.Entry<String, Integer> entry :
                counts.entrySet()) {

            Integer index = wordVocabulary.get(entry.getKey());

            if (index == null) {
                continue;
            }

            int frequency = entry.getValue();

            double tf = 1.0 + Math.log(frequency);

            double value = tf * wordIdf[index];

            features.put(index, value);
        }

        normalize(features);

        return features;
    }

    private Map<Integer, Double> createCharacterFeatures(
            String text) {

        Map<String, Integer> counts = new HashMap<>();

        // char_wb analyzer: process whitespace-separated words
        String trimmed = text.trim();

        if (trimmed.isEmpty()) {
            return new HashMap<>();
        }

        String[] words = trimmed.split("\\s+");

        for (String word : words) {

            if (word.isEmpty()) {
                continue;
            }

            String padded = " " + word + " ";

            for (int n = 2; n <= 5; n++) {

                for (int i = 0; i <= padded.length() - n; i++) {

                    String gram = padded.substring(i, i + n);

                    counts.merge(gram, 1, Integer::sum);
                }
            }
        }

        Map<Integer, Double> features = new HashMap<>();

        for (Map.Entry<String, Integer> entry :
                counts.entrySet()) {

            Integer index = charVocabulary.get(entry.getKey());

            if (index == null) {
                continue;
            }

            int frequency = entry.getValue();

            double tf = 1.0 + Math.log(frequency);

            double value = tf * charIdf[index];

            features.put(index, value);
        }

        normalize(features);

        return features;
    }

    private void normalize(Map<Integer, Double> features) {

        double squaredSum = 0.0;

        for (double value : features.values()) {
            squaredSum += value * value;
        }

        double norm = Math.sqrt(squaredSum);

        if (norm == 0.0) {
            return;
        }

        for (Map.Entry<Integer, Double> entry :
                new ArrayList<>(features.entrySet())) {

            features.put(
                    entry.getKey(),
                    entry.getValue() / norm
            );
        }
    }

    private Prediction calculatePrediction(double[] scores) {

        double maxScore = scores[0];

        int bestIndex = 0;

        for (int i = 1; i < scores.length; i++) {

            if (scores[i] > maxScore) {
                maxScore = scores[i];
                bestIndex = i;
            }
        }

        // Stable softmax
        double total = 0.0;

        double[] probabilities = new double[scores.length];

        for (int i = 0; i < scores.length; i++) {

            probabilities[i] = Math.exp(scores[i] - maxScore);

            total += probabilities[i];
        }

        double confidence = probabilities[bestIndex] / total;

        return new Prediction(
                classes[bestIndex],
                confidence
        );
    }
}
