package Escape.Trueface.ofDeath;

import com.badlogic.gdx.math.Rectangle;

public class Door extends Rectangle {
    
    public String id; // Added ID to track specific doors
    public String password;
    public boolean isLocked;

    public Door(float x, float y, float width, float height, String id, String password, boolean isLocked) {
        super(x, y, width, height);
        this.id = id;
        this.password = password;
        this.isLocked = isLocked;
    }
    
    public boolean overlaps(Rectangle other) {
        return super.overlaps(other);
    }
}