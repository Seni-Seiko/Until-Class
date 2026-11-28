package com.DiceGoddess.UntilClass.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

import java.util.EnumMap;
import java.util.EnumSet;

// Loads every sound once and plays them.
//
// One-shot sounds:  soundManager.play(SoundEffect.CAR_HORN);
// Held sounds:      call soundManager.requestLoop(LoopSound.WATER) every frame you want it playing
//                   (looping or play-once, see LoopSound).
//                   When nothing asks for it, it fades out by itself (so pause menus etc. go quiet).
// Call update(delta) once per frame, at the start of render().
// Missing files are skipped, so the game still runs before all the sounds exist.
public class SoundManager {

    private static final float FADE_SPEED = 3f;   // volume change per second for loops (3 = about 1/3 s fade)

    // the two Options sliders (0..1), saved between runs
    private static final String PREFS_NAME = "UntilClass";
    private static final float DEFAULT_VOLUME = 0.5f;   // both sliders on the very first run
    private final Preferences prefs;
    private float musicVolume;
    private float sfxVolume;

    private final EnumMap<SoundEffect, Sound> sounds = new EnumMap<>(SoundEffect.class);
    private final EnumMap<SoundEffect, Float> cooldowns = new EnumMap<>(SoundEffect.class);
    private final EnumMap<SoundEffect, Long> lastPlayId = new EnumMap<>(SoundEffect.class);
    private final EnumMap<SoundEffect, Float> fadeLeft = new EnumMap<>(SoundEffect.class);   // one-shots fading out: 1 = full, 0 = silent
    private final EnumMap<SoundEffect, Float> fadeTime = new EnumMap<>(SoundEffect.class);   // ...over this many seconds

    private final EnumMap<LoopSound, Music> loops = new EnumMap<>(LoopSound.class);
    private final EnumMap<LoopSound, Float> loopFade = new EnumMap<>(LoopSound.class);  // 0 = silent, 1 = full
    private final EnumMap<LoopSound, Float> loopScale = new EnumMap<>(LoopSound.class); // extra volume from requestLoop
    private final EnumSet<LoopSound> requested = EnumSet.noneOf(LoopSound.class);
    private final EnumSet<LoopSound> started = EnumSet.noneOf(LoopSound.class);   // already played since it was last silent

    // the game's one SoundManager, so menu screens can play UI sounds without being handed it
    private static SoundManager instance;

    // plays a menu sound (hover, button) from any screen
    public static void playUi(SoundEffect effect) {
        if (instance != null) instance.play(effect);
    }

    public SoundManager() {
        instance = this;
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        // first run: start at half volume, so new players aren't blasted (they can turn it up in Options)
        musicVolume = clamp(prefs.getFloat("musicVolume", DEFAULT_VOLUME));
        sfxVolume = clamp(prefs.getFloat("sfxVolume", DEFAULT_VOLUME));
        for (SoundEffect effect : SoundEffect.values()) {
            String path = findFile(effect.getPath());
            if (path != null) {
                try {
                    sounds.put(effect, Gdx.audio.newSound(Gdx.files.internal(path)));
                } catch (Exception e) {   // e.g. a 24-bit .wav: skip it instead of crashing the game
                    Gdx.app.error("Sound", "can't play " + path + ", skipped: " + e.getMessage());
                }
            }
            cooldowns.put(effect, 0f);
        }
        for (LoopSound loop : LoopSound.values()) {
            String path = findFile(loop.getPath());
            if (path != null) {
                try {
                    Music music = Gdx.audio.newMusic(Gdx.files.internal(path));
                    music.setLooping(loop.isRepeat());
                    music.setVolume(0f);
                    loops.put(loop, music);
                } catch (Exception e) {   // e.g. a 24-bit .wav: skip it instead of crashing the game
                    Gdx.app.error("Sound", "can't play " + path + ", skipped: " + e.getMessage());
                }
            }
            loopFade.put(loop, 0f);
        }
        Gdx.app.log("Sound", "Loaded " + sounds.size() + " sound effects, " + loops.size() + " loops");
    }

    // the file to load: the path as written, or the same name as .ogg / .mp3 / .wav
    // (so a sound can be swapped for a smaller format without changing the code), also with spaces
    // instead of underscores in the file name ("day2_loading screen.mp3"). null if none exists.
    private static String findFile(String path) {
        if (Gdx.files.internal(path).exists()) return path;
        int dot = path.lastIndexOf('.');
        String base = dot > 0 ? path.substring(0, dot) : path;
        int slash = base.lastIndexOf('/');
        String spaced = base.substring(0, slash + 1) + base.substring(slash + 1).replace('_', ' ');
        // "day2_loading_screen" -> also try "day2_loading screen" (only the last underscore)
        int last = base.lastIndexOf('_');
        String lastSpaced = last > slash ? base.substring(0, last) + " " + base.substring(last + 1) : base;
        for (String b : new String[]{base, lastSpaced, spaced}) {
            for (String ext : new String[]{".ogg", ".mp3", ".wav"}) {
                if (Gdx.files.internal(b + ext).exists()) return b + ext;
            }
        }
        Gdx.app.log("Sound", "missing file, skipped: " + path);
        return null;
    }

    // plays a one-shot sound, unless it played less than its cooldown ago
    public void play(SoundEffect effect) {
        Sound sound = sounds.get(effect);
        if (sound == null || cooldowns.get(effect) > 0f) return;

        Long previous = lastPlayId.get(effect);
        if (previous != null) sound.stop(previous);   // don't stack the same sound on top of itself
        fadeLeft.remove(effect);                      // a fresh play is at full volume

        lastPlayId.put(effect, sound.play(effect.getVolume() * sfxVolume));
        cooldowns.put(effect, effect.getCooldown());
    }

    // stops a one-shot sound that is still playing (e.g. a voice when its line is done)
    public void stop(SoundEffect effect) {
        Sound sound = sounds.get(effect);
        Long id = lastPlayId.get(effect);
        if (sound != null && id != null) sound.stop(id);
        lastPlayId.remove(effect);
        fadeLeft.remove(effect);
    }

    // turns a one-shot sound that is still playing down to silence over this many seconds, then stops it
    public void fadeOut(SoundEffect effect, float seconds) {
        if (!lastPlayId.containsKey(effect) || fadeLeft.containsKey(effect)) return;   // not playing, or already fading
        fadeLeft.put(effect, 1f);
        fadeTime.put(effect, Math.max(0.01f, seconds));
    }

    // fadeOut() from any screen
    public static void fadeOutUi(SoundEffect effect, float seconds) {
        if (instance != null) instance.fadeOut(effect, seconds);
    }

    // stop() from any screen
    public static void stopUi(SoundEffect effect) {
        if (instance != null) instance.stop(effect);
    }

    // keep this loop playing this frame
    public void requestLoop(LoopSound loop) {
        requestLoop(loop, 1f);
    }

    // keep this loop playing this frame, at this part of its usual volume (0.5 = half as loud)
    public void requestLoop(LoopSound loop, float volumeScale) {
        requested.add(loop);
        loopScale.put(loop, volumeScale);
    }

    // true once a play-once sound has played to the end (until it fades out and resets)
    public boolean isFinished(LoopSound loop) {
        Music music = loops.get(loop);
        if (music == null) return true;   // missing file: treat as done so whatever comes next still plays
        return started.contains(loop) && !music.isPlaying();
    }

    // call once per frame: runs cooldowns, and fades loops in/out depending on last frame's requests
    public void update(float delta) {
        for (SoundEffect effect : SoundEffect.values()) {
            cooldowns.put(effect, Math.max(0f, cooldowns.get(effect) - delta));
            Float left = fadeLeft.get(effect);
            if (left != null) {
                left -= delta / fadeTime.get(effect);
                Sound sound = sounds.get(effect);
                Long id = lastPlayId.get(effect);
                if (left <= 0f || sound == null || id == null) {
                    stop(effect);   // faded all the way out
                } else {
                    sound.setVolume(id, left * effect.getVolume() * sfxVolume);
                    fadeLeft.put(effect, left);
                }
            }
        }

        for (LoopSound loop : LoopSound.values()) {
            Music music = loops.get(loop);
            if (music == null) continue;

            float target = requested.contains(loop) ? 1f : 0f;
            float fade = loopFade.get(loop);
            fade = fade < target ? Math.min(target, fade + FADE_SPEED * delta)
                                 : Math.max(target, fade - FADE_SPEED * delta);
            loopFade.put(loop, fade);

            if (fade > 0f) {
                // start it once; a non-repeating sound that already finished stays quiet
                if (!started.contains(loop)) {
                    music.play();
                    started.add(loop);
                }
                music.setVolume(fade * loop.getVolume() * loopScale.getOrDefault(loop, 1f)
                    * (loop.isMusic() ? musicVolume : sfxVolume));
            } else if (started.contains(loop)) {
                music.stop();    // fully faded out: next time it starts again from the beginning
                started.remove(loop);
            }
        }
        requested.clear();
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    // music and map loops (playing loops pick it up on the next update)
    public void setMusicVolume(float volume) {
        musicVolume = clamp(volume);
    }

    // one-shot sounds and the other loops (water, rain)
    public void setSfxVolume(float volume) {
        sfxVolume = clamp(volume);
    }

    // writes both sliders to disk, so they are the same next time the game starts
    public void saveVolumes() {
        prefs.putFloat("musicVolume", musicVolume);
        prefs.putFloat("sfxVolume", sfxVolume);
        prefs.flush();
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    public void dispose() {
        for (Sound s : sounds.values()) s.dispose();
        for (Music m : loops.values()) m.dispose();
    }
}
