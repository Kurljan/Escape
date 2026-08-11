package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Array;
import java.util.Random;

public class SoundManager {

    private final Random random;
    private final Array<Sound> footstepSounds;
    private final Array<Sound> pickupItemSounds;
    private final Array<Sound> openDoorSounds;
    private final Array<Sound> monsterGrowlSounds;
    private final Array<Sound> monsterAttackSounds;
    private final Array<Sound> playerHurtSounds;
    private final Array<Sound> playerHealSounds;
    private final Array<Sound> unlockAttemptSounds; 

    public SoundManager() {
        random = new Random();
        footstepSounds = new Array<>();
        pickupItemSounds = new Array<>();
        openDoorSounds = new Array<>();
        monsterGrowlSounds = new Array<>();
        monsterAttackSounds = new Array<>();
        playerHurtSounds = new Array<>();
        playerHealSounds = new Array<>();
        unlockAttemptSounds = new Array<>();
        
        loadSounds();
    }

    private void loadSounds() {
        loadSoundVariations(footstepSounds, "SFX/Player/footstep", 9);
        loadSoundVariations(pickupItemSounds, "SFX/Player/grabMedkit", 2);
        loadSoundVariations(playerHurtSounds, "SFX/Player/Hurt", 2); 
        loadSoundVariations(playerHealSounds, "SFX/Player/heal", 4); 
        loadSoundVariations(openDoorSounds, "SFX/Player/doorOpen", 3);
        loadSoundVariations(unlockAttemptSounds, "SFX/Door/LockedAttempt", 2); 
        loadSoundVariations(monsterGrowlSounds, "SFX/Monster/Growl", 3);
        loadSoundVariations(monsterAttackSounds, "SFX/Monster/Attack", 2);
    }
    
    private void loadSoundVariations(Array<Sound> soundArray, String pathBase, int count) {
        for (int i = 1; i <= count; i++) {
            String path = pathBase + i + ".mp3";
            try {
                soundArray.add(Gdx.audio.newSound(Gdx.files.internal(path)));
            } catch (Exception e) {
                // Ignore missing sounds
            }
        }
    }
    
    private void playRandom(Array<Sound> soundArray, float volume) {
        if (soundArray.size == 0) return;
        int index = random.nextInt(soundArray.size);
        soundArray.get(index).play(volume);
    }

    public void playPlayerPickup() { playRandom(pickupItemSounds, 0.8f); }
    public void playDoorOpen() { playRandom(openDoorSounds, 1.0f); }
    public void playDoorLockedAttempt() { playRandom(unlockAttemptSounds, 1.0f); }
    public void playPlayerFootstep() { playRandom(footstepSounds, 0.5f); }
    public void playMonsterGrowl() { playRandom(monsterGrowlSounds, 0.7f); }
    public void playMonsterAttack() { playRandom(monsterAttackSounds, 1.0f); }
    public void playPlayerHurt() { playRandom(playerHurtSounds, 0.9f); }
    public void playPlayerHeal() { playRandom(playerHealSounds, 0.9f); }

    public void dispose() {
        for (Sound sound : footstepSounds) if (sound != null) sound.dispose();
        for (Sound sound : pickupItemSounds) if (sound != null) sound.dispose();
        for (Sound sound : openDoorSounds) if (sound != null) sound.dispose();
        for (Sound sound : monsterGrowlSounds) if (sound != null) sound.dispose();
        for (Sound sound : monsterAttackSounds) if (sound != null) sound.dispose();
        for (Sound sound : playerHurtSounds) if (sound != null) sound.dispose();
        for (Sound sound : playerHealSounds) if (sound != null) sound.dispose();
        for (Sound sound : unlockAttemptSounds) if (sound != null) sound.dispose();
    }
}