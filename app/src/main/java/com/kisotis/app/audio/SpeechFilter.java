
package com.kisotis.app.audio;

public class SpeechFilter {

    private static final double MIN_RMS = 180.0;
    private static final double MAX_RMS = 12000.0;

    private static final double MIN_ZERO_CROSSING = 0.005;
    private static final double MAX_ZERO_CROSSING = 0.45;

    private static final double NOISE_MARGIN = 2.0;

    private double noiseLevel = 100.0;

    public synchronized boolean mayContainSpeech(short[] audio) {

        if (audio == null || audio.length == 0) {
            return false;
        }

        double rms = calculateRms(audio);
        double zeroCrossing = calculateZeroCrossing(audio);

        if (rms < MIN_RMS) {
            updateNoiseLevel(rms);
            return false;
        }

        if (rms > MAX_RMS) {
            return false;
        }

        if (rms < noiseLevel * NOISE_MARGIN) {
            updateNoiseLevel(rms);
            return false;
        }

        updateNoiseLevel(rms);

        return zeroCrossing >= MIN_ZERO_CROSSING
                && zeroCrossing <= MAX_ZERO_CROSSING;
    }

    private double calculateRms(short[] audio) {

        double sum = 0;

        for (short sample : audio) {
            sum += (double) sample * sample;
        }

        return Math.sqrt(sum / audio.length);
    }

    private double calculateZeroCrossing(short[] audio) {

        int crossings = 0;

        for (int i = 1; i < audio.length; i++) {
            if ((audio[i - 1] < 0 && audio[i] >= 0)
                    || (audio[i - 1] >= 0 && audio[i] < 0)) {
                crossings++;
            }
        }

        return (double) crossings / audio.length;
    }

    private void updateNoiseLevel(double rms) {

        if (rms < noiseLevel * 3.0) {
            noiseLevel = (noiseLevel * 0.95)
                    + (rms * 0.05);
        }
    }

    public synchronized void reset() {
        noiseLevel = 100.0;
    }
}
