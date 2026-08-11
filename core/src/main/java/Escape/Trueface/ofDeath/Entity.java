package Escape.Trueface.ofDeath;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public abstract class Entity {
    protected Vector2 position;
    protected float speed;
    protected Texture texture;
    protected Rectangle bounds;

    public Entity(Texture texture, float x, float y, float speed) {
        this.texture = texture;
        this.position = new Vector2(x, y);
        this.speed = speed;
        
        this.bounds = new Rectangle(x, y, texture.getWidth(), texture.getHeight());
    }

    public abstract void update(float deltaTime);

    public void draw(SpriteBatch batch) {
        batch.draw(texture, position.x, position.y);
    }
    
    protected void updateBounds() {
        bounds.setPosition(position.x, position.y);
    }
    
    public Rectangle getBounds() {
        return bounds;
    }

    public void dispose() {
        // Texture disposal handled elsewhere for shared assets
    }
}