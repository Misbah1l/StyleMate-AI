package com.example.stylemate;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StyleMateNlpClassifier {

    private static final String MODEL_FILE = "stylemate_nlp_model.json";

    private final Map<String, Integer> wordVocabulary = new HashMap<>();
    private final Map<String, Integer> charVocabulary = new HashMap<>();

    private double[] wordIdf;
    private double[] charIdf;

    private double[][] coefficients;
    private double[] intercepts;

    private String[] classes;

    private static final Pattern TOKEN_PATTERN =
            Pattern.compile("(?U)\\b\\w\\w+\\b");

    public StyleMateNlpClassifier(Context context) throws Exception {

        loadModel(context);
    }

    private void loadModel(Context context) throws Exception {

        StringBuilder jsonBuilder = new StringBuilder();

        try (
                InputStream input =
                        context.getAssets().open(MODEL_FILE);

                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        input,
                                        StandardCharsets.UTF_8
                                )
                        )
        ) {

            String line;

            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }
        }

        JSONObject root = new JSONObject(jsonBuilder.toString());

        JSONObject wordData =
                root.getJSONObject("word_vectorizer");

        JSONObject charData =
                root.getJSONObject("character_vectorizer");

        JSONObject classifier =
                root.getJSONObject("classifier");

        loadVocabulary(
                wordData.getJSONArray("vocabulary"),
                wordVocabulary
        );

        loadVocabulary(
                charData.getJSONArray("vocabulary"),
                charVocabulary
        );

        wordIdf = jsonToDoubleArray(
                wordData.getJSONArray("idf")
        );

        charIdf = jsonToDoubleArray(
                charData.getJSONArray("idf")
        );

        classes = jsonToStringArray(
                classifier.getJSONArray("classes")
        );

        intercepts = jsonToDoubleArray(
                classifier.getJSONArray("intercepts")
        );

        JSONArray coefficientArray =
                classifier.getJSONArray("coefficients");

        coefficients = new double[coefficientArray.length()][];

        for (int i = 0; i < coefficientArray.length(); i++) {

            coefficients[i] =
                    jsonToDoubleArray(
                            coefficientArray.getJSONArray(i)
                    );
        }

        if (wordVocabulary.size() != wordIdf.length
                || charVocabulary.size() != charIdf.length) {

            throw new IllegalStateException(
                    "Vocabulary and IDF dimensions do not match."
            );
        }

        if (coefficients.length != classes.length
                || intercepts.length != classes.length) {

            throw new IllegalStateException(
                    "Classifier dimensions do not match."
            );
        }

        int totalFeatures = wordIdf.length + charIdf.length;

        for (double[] row : coefficients) {

            if (row.length != totalFeatures) {

                throw new IllegalStateException(
                        "Coefficient dimensions do not match."
                );
            }
        }
    }

    private void loadVocabulary(
            JSONArray array,
            Map<String, Integer> vocabulary
    ) throws Exception {

        for (int i = 0; i < array.length(); i++) {

            vocabulary.put(
                    array.getString(i),
                    i
            );
        }
    }

    private double[] jsonToDoubleArray(JSONArray array)
            throws Exception {

        double[] result = new double[array.length()];

        for (int i = 0; i < array.length(); i++) {

            result[i] = array.getDouble(i);
        }

        return result;
    }

    private String[] jsonToStringArray(JSONArray array)
            throws Exception {

        String[] result = new String[array.length()];

        for (int i = 0; i < array.length(); i++) {

            result[i] = array.getString(i);
        }

        return result;
    }

    public Prediction predict(String message) {

        if (message == null || message.trim().isEmpty()) {

            return new Prediction(
                    "unknown",
                    new double[classes.length],
                    classes
            );
        }

        String text = message.toLowerCase(Locale.ROOT);

        Map<Integer, Integer> wordCounts =
                new HashMap<>();

        Map<Integer, Integer> charCounts =
                new HashMap<>();

        extractWordFeatures(text, wordCounts);

        extractCharacterFeatures(text, charCounts);

        Map<Integer, Double> features =
                new HashMap<>();

        normalizeFeatures(
                wordCounts,
                wordIdf,
                features,
                0
        );

        normalizeFeatures(
                charCounts,
                charIdf,
                features,
                wordIdf.length
        );

        double[] scores = new double[classes.length];

        for (int c = 0; c < classes.length; c++) {

            double score = intercepts[c];

            for (Map.Entry<Integer, Double> entry
                    : features.entrySet()) {

                int index = entry.getKey();

                score += coefficients[c][index]
                        * entry.getValue();
            }

            scores[c] = score;
        }

        double[] probabilities = softmax(scores);

        int bestIndex = 0;

        for (int i = 1; i < probabilities.length; i++) {

            if (probabilities[i] > probabilities[bestIndex]) {
                bestIndex = i;
            }
        }

        return new Prediction(
                classes[bestIndex],
                probabilities,
                classes
        );
    }

    private void extractWordFeatures(
            String text,
            Map<Integer, Integer> counts
    ) {

        Matcher matcher = TOKEN_PATTERN.matcher(text);

        String previousToken = null;

        while (matcher.find()) {

            String token = matcher.group();

            addCount(
                    wordVocabulary.get(token),
                    counts
            );

            if (previousToken != null) {

                String bigram =
                        previousToken + " " + token;

                addCount(
                        wordVocabulary.get(bigram),
                        counts
                );
            }

            previousToken = token;
        }
    }

    private void extractCharacterFeatures(
            String text,
            Map<Integer, Integer> counts
    ) {

        String trimmed = text.trim();

        if (trimmed.isEmpty()) {
            return;
        }

        String[] words = trimmed.split("(?U)\\s+");

        for (String word : words) {

            String padded = " " + word + " ";

            for (int n = 2; n <= 5; n++) {

                for (int i = 0; i <= padded.length() - n; i++) {

                    String gram =
                            padded.substring(i, i + n);

                    addCount(
                            charVocabulary.get(gram),
                            counts
                    );
                }
            }
        }
    }

    private void addCount(
            Integer index,
            Map<Integer, Integer> counts
    ) {

        if (index != null) {

            counts.put(
                    index,
                    counts.getOrDefault(index, 0) + 1
            );
        }
    }

    private void normalizeFeatures(
            Map<Integer, Integer> counts,
            double[] idf,
            Map<Integer, Double> output,
            int offset
    ) {

        Map<Integer, Double> weighted =
                new HashMap<>();

        double squaredSum = 0.0;

        for (Map.Entry<Integer, Integer> entry
                : counts.entrySet()) {

            int index = entry.getKey();

            int frequency = entry.getValue();

            double tf = 1.0 + Math.log(frequency);

            double value = tf * idf[index];

            weighted.put(index, value);

            squaredSum += value * value;
        }

        if (squaredSum == 0.0) {
            return;
        }

        double norm = Math.sqrt(squaredSum);

        for (Map.Entry<Integer, Double> entry
                : weighted.entrySet()) {

            output.put(
                    entry.getKey() + offset,
                    entry.getValue() / norm
            );
        }
    }

    private double[] softmax(double[] scores) {

        double maximum = scores[0];

        for (double score : scores) {

            maximum = Math.max(maximum, score);
        }

        double sum = 0.0;

        double[] probabilities =
                new double[scores.length];

        for (int i = 0; i < scores.length; i++) {

            probabilities[i] =
                    Math.exp(scores[i] - maximum);

            sum += probabilities[i];
        }

        for (int i = 0; i < probabilities.length; i++) {

            probabilities[i] /= sum;
        }

        return probabilities;
    }

    public static class Prediction {

        public final String intent;

        public final double[] probabilities;

        public final String[] classes;

        public Prediction(
                String intent,
                double[] probabilities,
                String[] classes
        ) {

            this.intent = intent;

            this.probabilities = probabilities;

            this.classes = classes;
        }

        public double getConfidence() {

            double maximum = 0.0;

            for (double probability : probabilities) {

                maximum = Math.max(maximum, probability);
            }

            return maximum;
        }
    }
}