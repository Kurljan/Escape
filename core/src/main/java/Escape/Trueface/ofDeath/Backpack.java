package Escape.Trueface.ofDeath;

import com.badlogic.gdx.graphics.Texture;

public class Backpack extends Item {

    public Backpack(float x, float y, float width, float height, String id) {
        super(x, y, width, height, id, "Backpack", 1, false);
        this.texture = new Texture("Bagpack.png"); 
    }

    @Override
    public boolean use(Player player) {
        return true;
    }
    
    public void dispose() {
        if (texture != null) texture.dispose();
    }
}