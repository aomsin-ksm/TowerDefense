package ui;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * เสียงทั้งเกม โหลดจาก resources/sounds/NAME.wav ถ้าไฟล์ไหนหาย/เปิดไม่ได้จะข้ามเงียบๆ (เกมไม่พัง)
 * เพลงพื้นหลัง: วางไฟล์ resources/sounds/bgm.mp3 แล้วจะเล่นวนอัตโนมัติ
 */
public final class SoundManager {

    private static final SoundManager INSTANCE = new SoundManager();

    private final Map<String, AudioClip> clips = new HashMap<>();
    private final Map<String, Long> lastPlayed = new HashMap<>();
    private MediaPlayer music;
    private boolean muted;

    private SoundManager() {}

    public static SoundManager get() { return INSTANCE; }

    public boolean isMuted() { return muted; }

    public void toggleMute() {
        muted = !muted;
        if (music != null) {
            if (muted) music.pause(); else music.play();
        }
    }

    /** เล่นเสียงสั้น ชื่อไฟล์ไม่ต้องมีนามสกุล */
    public void play(String name) {
        play(name, 0);
    }

    /** เล่นเสียง แต่ไม่เล่นซ้ำถี่กว่า minGapMillis (กันเสียงยิงรัว) */
    public void play(String name, long minGapMillis) {
        if (muted) return;
        long now = System.currentTimeMillis();
        Long last = lastPlayed.get(name);
        if (last != null && now - last < minGapMillis) return;
        lastPlayed.put(name, now);
        AudioClip clip = clips.computeIfAbsent(name, SoundManager::load);
        if (clip != null) clip.play();
    }

    private static AudioClip load(String name) {
        try {
            URL url = SoundManager.class.getResource("/sounds/" + name + ".wav");
            return url == null ? null : new AudioClip(url.toExternalForm());
        } catch (RuntimeException e) {
            return null;
        }
    }

    public void startMusic() {
        if (music != null) return;
        try {
            URL url = SoundManager.class.getResource("/sounds/bgm.mp3");
            if (url == null) return;
            music = new MediaPlayer(new Media(url.toExternalForm()));
            music.setCycleCount(MediaPlayer.INDEFINITE);
            music.setVolume(0.35);
            if (!muted) music.play();
        } catch (RuntimeException e) {
            music = null;
        }
    }

    public void stopMusic() {
        if (music != null) music.stop();
        music = null;
    }
}
