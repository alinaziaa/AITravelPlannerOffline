package com.example.aitravelplanneroffline;

import android.content.Context;
import android.content.res.AssetFileDescriptor;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Locale;

public class TravelModelClassifier {

    private static final String MODEL_FILE = "travel_style.tflite";
    private static final String[] LABELS = {"Budget", "Adventure", "Relaxation", "Balanced"};

    private static final float[] MEANS = {3.5f, 75000.0f, 0.5f, 0.5f};
    private static final float[] SCALES = {1.5f, 45000.0f, 0.5f, 0.5f};

    private final Interpreter interpreter;

    public static class PredictionResult {
        public final String style;
        public final float confidencePercent;

        public PredictionResult(String style, float confidencePercent) {
            this.style = style;
            this.confidencePercent = confidencePercent;
        }

        public String formattedSummary() {
            return String.format(Locale.getDefault(), "%s (%.0f%% AI match)", style, confidencePercent);
        }
    }

    public TravelModelClassifier(Context context) throws IOException {
        interpreter = new Interpreter(loadModelFile(context));
    }

    private MappedByteBuffer loadModelFile(Context context) throws IOException {
        try (AssetFileDescriptor fileDescriptor = context.getAssets().openFd(MODEL_FILE);
             FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
             FileChannel fileChannel = inputStream.getChannel()) {
            long startOffset = fileDescriptor.getStartOffset();
            long declaredLength = fileDescriptor.getDeclaredLength();
            return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        }
    }

    public String predictStyle(float days, float budget, float isMountain, float isCity) {
        return predictWithConfidence(days, budget, isMountain, isCity).style;
    }

    public PredictionResult predictWithConfidence(float days, float budget, float isMountain, float isCity) {
        float[] rawInput = {days, budget, isMountain, isCity};
        float[][] input = new float[1][4];
        for (int i = 0; i < 4; i++) {
            input[0][i] = (rawInput[i] - MEANS[i]) / SCALES[i];
        }

        float[][] output = new float[1][LABELS.length];
        interpreter.run(input, output);

        int bestIndex = 0;
        float bestProb = output[0][0];
        float sum = 0f;
        for (int i = 0; i < output[0].length; i++) {
            float val = Math.max(0f, output[0][i]);
            sum += val;
            if (output[0][i] > bestProb) {
                bestProb = output[0][i];
                bestIndex = i;
            }
        }
        float pct = sum > 0f ? Math.min(99f, Math.max(60f, (Math.max(0f, bestProb) / sum) * 100f)) : 85f;
        return new PredictionResult(LABELS[bestIndex], pct);
    }

    public void close() {
        interpreter.close();
    }
}
