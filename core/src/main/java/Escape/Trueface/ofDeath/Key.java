package Escape.Trueface.ofDeath;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Array;

public class Key extends Item {
    String password;
    String textureSuffix; // New field to remember the image name

    public Key(float x, float y, float width, float height, String id, String name, int maxStack, boolean consumable, String password, String textureSuffix) {
        super(x, y, width, height, id, name, maxStack, consumable);
        this.password = password;
        this.textureSuffix = textureSuffix; // Save it here
        
        try {
            this.texture = new Texture("Items/Key/" + textureSuffix + ".png");
        } catch (Exception e) {
             this.texture = new Texture("DEMO/DemoError.png");
        }
    }
    
    public String getTextureSuffix() { return textureSuffix; }

    @Override
    public boolean use(Player player) {
        Array<Door> doorObjs = player.getDoors();
        
        for(Door door : doorObjs) {
            if(door.overlaps(player.bounds)) {
                
                if (door.password.equals(this.password)) {
                    player.keyCodes.add(this.password);
                    
                    // --- SAVE THE UNLOCKED STATE ---
                    door.isLocked = false; 
                    if (player.getAdminManager() != null) {
                        // Door ID is now a unique String (MapName + # + ID)
                        player.getAdminManager().unlockedDoors.add(door.id);
                    }
                    // -------------------------------

                    if(player.getSoundManager() != null) player.getSoundManager().playDoorOpen(); 
                    return true;
                } else {
                    if(player.getSoundManager() != null) player.getSoundManager().playDoorLockedAttempt(); 
                }
            }
        }
        return false;
    }
}