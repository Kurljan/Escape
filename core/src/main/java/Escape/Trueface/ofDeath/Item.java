package Escape.Trueface.ofDeath;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;

public abstract class Item extends Rectangle {

    protected String id;
    protected String name;
    protected int maxStack;
    protected boolean consumable;
    protected Texture texture;

    public Item(float x, float y, float width, float height, String id, String name, int maxStack, boolean consumable) {
        super(x, y, width, height);
        this.id = id;
        this.name = name;
        this.maxStack = maxStack;
        this.consumable = consumable;
    }

    public abstract boolean use(Player player);

    public String getID() { return id; }
    public String getName() { return name; }
    public int getMaxStack() { return maxStack; }
    public boolean isConsumable() { return consumable; }
    public Texture getTexture() { return this.texture; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Item otherItem = (Item) other;
        return id.equals(otherItem.id);
    }
    
    public void dispose() {
        if (texture != null) texture.dispose();
    }
}