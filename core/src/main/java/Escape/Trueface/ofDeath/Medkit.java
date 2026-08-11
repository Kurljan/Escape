package Escape.Trueface.ofDeath;

import com.badlogic.gdx.graphics.Texture;

public class Medkit extends Item {

    private int healValue; 

    public Medkit(float x, float y, float width, float height, String id, String name, int maxStack, boolean consumable, int healValue) {
        super(x, y, width, height, id, name, maxStack, consumable);
        this.healValue = healValue;
        this.texture = new Texture("Items/Medkit/1.png"); 
    }

    public Medkit(String id, String name, int maxStack, boolean consumable, int healValue) {
        this(0, 0, 0, 0, id, name, maxStack, consumable, healValue); 
    }

    @Override
    public boolean use(Player player) {
        if (player.health < player.maxHealth) {
            player.heal(this.healValue);
            System.out.println("Used Medkit. Health: " + player.health);
            return true;
        } 
        System.out.println("Health full!");
        return false;
    }
}