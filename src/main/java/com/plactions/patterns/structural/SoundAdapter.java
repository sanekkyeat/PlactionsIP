package com.plactions.patterns.structural;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public class SoundAdapter implements SoundPlayer {
    private int soundVolume = 100;
    private int musicVolume = 50;

    public int getSoundVolume() { return soundVolume; }
    public void setSoundVolume(int volume) {
        this.soundVolume = Math.max(0, Math.min(100, volume));
    }

    public int getMusicVolume() { return musicVolume; }
    public void setMusicVolume(int volume) {
        this.musicVolume = Math.max(0, Math.min(100, volume));
    }

    @Override
    public void playStep() {
        playToneAsync(220, 260, 25, 0.25);
    }

    @Override
    public void playAction() {
        playToneAsync(380, 780, 95, 0.6);
    }

    @Override
    public void playDeath() {
        playToneAsync(340, 85, 240, 0.8);
    }

    @Override
    public void playWin() {
        if (soundVolume <= 0) return;
        new Thread(() -> {
            playToneSync(523, 523, 80, 0.7);
            playToneSync(659, 659, 80, 0.7);
            playToneSync(784, 1046, 160, 0.8);
        }).start();
    }

    private void playToneAsync(double startFreq, double endFreq, int durationMs, double gain) {
        if (soundVolume <= 0) return;
        new Thread(() -> playToneSync(startFreq, endFreq, durationMs, gain)).start();
    }

    private void playToneSync(double startFreq, double endFreq, int durationMs, double gain) {
        float sampleRate = 22050f;
        int samples = (int) (sampleRate * durationMs / 1000.0);
        byte[] buffer = new byte[samples];

        double volumeFactor = (soundVolume / 100.0) * gain * 127.0;
        double phase = 0.0;

        for (int i = 0; i < samples; i++) {
            double progress = (double) i / samples;
            double currentFreq = startFreq + (endFreq - startFreq) * progress;
            double envelope = 1.0 - (progress * 0.7);

            double wave = Math.sin(phase) >= 0 ? 0.7 : -0.7;
            buffer[i] = (byte) (wave * volumeFactor * envelope);

            phase += 2.0 * Math.PI * currentFreq / sampleRate;
        }

        try {
            AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                line.write(buffer, 0, buffer.length);
                line.drain();
            }
        } catch (Exception ignored) {
        }
    }
}