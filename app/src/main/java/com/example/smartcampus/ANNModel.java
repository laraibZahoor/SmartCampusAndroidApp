package com.example.smartcampus;
import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import org.tensorflow.lite.Interpreter;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ANNModel {

    private Interpreter interpreter;

    private final Map<String, Integer> vocabulary = new HashMap<>();

    private float[] idf;
    private String[] labels;

    private int vocabSize;

    public ANNModel(Context context) throws Exception {

        loadVectorizer(context);
        loadLabels(context);
        loadModel(context);

        if (labels.length != interpreter.getOutputTensor(0).shape()[1]) {
            throw new Exception("Model output and labels do not match.");
        }

        if (vocabSize != interpreter.getInputTensor(0).shape()[1]) {
            throw new Exception("Model input and vocabulary do not match.");
        }
    }

    private void loadModel(Context context) throws Exception {

        InputStream input = context.getAssets()
                .open("smartcampus_model.tflite");

        byte[] modelBytes = new byte[input.available()];

        int totalRead = 0;

        while (totalRead < modelBytes.length) {

            int count = input.read(
                    modelBytes,
                    totalRead,
                    modelBytes.length - totalRead
            );

            if (count == -1) break;

            totalRead += count;
        }

        input.close();

        ByteBuffer modelBuffer =
                ByteBuffer.allocateDirect(totalRead);

        modelBuffer.order(ByteOrder.nativeOrder());
        modelBuffer.put(modelBytes);
        modelBuffer.rewind();

        interpreter = new Interpreter(modelBuffer);
    }

    private void loadVectorizer(Context context) throws Exception {

        StringBuilder jsonText = new StringBuilder();

        InputStream input = context.getAssets()
                .open("smartcampus_vectorizer.json");

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(input)
        );

        String line;

        while ((line = reader.readLine()) != null) {
            jsonText.append(line);
        }

        reader.close();

        JSONObject json = new JSONObject(jsonText.toString());

        JSONObject vocabularyObject =
                json.getJSONObject("vocabulary");

        java.util.Iterator<String> keys =
                vocabularyObject.keys();

        while (keys.hasNext()) {

            String word = keys.next();

            vocabulary.put(
                    word,
                    vocabularyObject.getInt(word)
            );
        }

        JSONArray idfArray = json.getJSONArray("idf");

        idf = new float[idfArray.length()];

        for (int i = 0; i < idfArray.length(); i++) {
            idf[i] = (float) idfArray.getDouble(i);
        }

        vocabSize = json.getInt("vocab_size");

        if (vocabulary.size() != vocabSize ||
                idf.length != vocabSize) {
            throw new Exception("Vectorizer data is invalid.");
        }
    }

    private void loadLabels(Context context) throws Exception {

        InputStream input = context.getAssets()
                .open("smartcampus_labels.json");

        StringBuilder text = new StringBuilder();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(input)
        );

        String line;

        while ((line = reader.readLine()) != null) {
            text.append(line);
        }

        reader.close();

        JSONArray array = new JSONArray(text.toString());

        labels = new String[array.length()];

        for (int i = 0; i < array.length(); i++) {
            labels[i] = array.getString(i);
        }
    }

    private float[][] convertToVector(String question) {

        float[] vector = new float[vocabSize];

        String text = question.toLowerCase(Locale.ROOT);

        // Match Python TfidfVectorizer token pattern
        Pattern pattern = Pattern.compile(
                "\\b\\w\\w+\\b",
                Pattern.UNICODE_CHARACTER_CLASS
        );

        Matcher matcher = pattern.matcher(text);

        java.util.List<String> tokens = new java.util.ArrayList<>();

        while (matcher.find()) {
            tokens.add(matcher.group());
        }

        // Unigrams
        for (String token : tokens) {

            Integer index = vocabulary.get(token);

            if (index != null) {
                vector[index] += idf[index];
            }
        }

        // Bigrams
        for (int i = 0; i < tokens.size() - 1; i++) {

            String bigram =
                    tokens.get(i) + " " + tokens.get(i + 1);

            Integer index = vocabulary.get(bigram);

            if (index != null) {
                vector[index] += idf[index];
            }
        }

        // L2 normalization
        double squaredSum = 0;

        for (float value : vector) {
            squaredSum += value * value;
        }

        double norm = Math.sqrt(squaredSum);

        if (norm > 0) {

            for (int i = 0; i < vector.length; i++) {
                vector[i] /= (float) norm;
            }
        }

        return new float[][]{vector};
    }

    public String predictIntent(String question) {

        if (interpreter == null || question == null ||
                question.trim().isEmpty()) {
            return "unknown";
        }

        try {

            float[][] input = convertToVector(question);

            int[] outputShape =
                    interpreter.getOutputTensor(0).shape();

            float[][] output =
                    new float[outputShape[0]][outputShape[1]];

            interpreter.run(input, output);

            int bestIndex = 0;

            float highestConfidence = output[0][0];

            for (int i = 1; i < output[0].length; i++) {

                if (output[0][i] > highestConfidence) {

                    highestConfidence = output[0][i];
                    bestIndex = i;
                }
            }

            if (highestConfidence < 0.50f ||
                    bestIndex >= labels.length) {
                return "unknown";
            }

            return labels[bestIndex];

        } catch (Exception e) {

            e.printStackTrace();

            return "unknown";
        }
    }

    public void close() {

        if (interpreter != null) {
            interpreter.close();
            interpreter = null;
        }
    }
}
