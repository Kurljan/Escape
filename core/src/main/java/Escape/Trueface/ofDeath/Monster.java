package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx; 
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import java.util.Random;

public abstract class Monster {
    
    public Vector2 position;
    public Rectangle bounds;
    
    protected Animation<TextureRegion> walkAnimation;       
    protected Animation<TextureRegion> downAnimation;       
    protected Animation<TextureRegion> upAnimation;         
    
    protected Animation<TextureRegion> attackAnimation;     
    protected Animation<TextureRegion> downAttackAnimation; 
    protected Animation<TextureRegion> upAttackAnimation;   
    
    protected float stateTime;
    protected Array<Texture> textures; 
    
    protected float speed; 
    protected float detectionRange; 
    protected float attackThreshold;
    protected float attackCooldown; 
    
    protected boolean facingRight = true;
    protected float attackTimer = 0f;
    protected boolean isAttacking = false;
    
    protected int moveDirection = 2; 

    private Random random;
    private float roamTimer = 0f;
    private int roamState = 0; 

    public Monster(float x, float y) {
        position = new Vector2(x, y);
        bounds = new Rectangle(x, y, 30, 30); // Adjusted size slightly for better navigation
        textures = new Array<>();
        stateTime = 0f;
        
        random = new Random();
        roamTimer = random.nextFloat() * 3 + 1; 
        
        this.speed = 60f;
        this.detectionRange = 150f;
        this.attackThreshold = 60f;
        this.attackCooldown = 1.0f;
    }

    protected abstract void initAnimations();

    protected Animation<TextureRegion> loadAnimationSafe(String folderPath, int count, float frameDuration) {
        Array<TextureRegion> frames = new Array<>();
        boolean errorLogged = false;

        for (int i = 1; i <= count; i++) {
            String fullPath = folderPath + i + ".png";
            try {
                if (!Gdx.files.internal(fullPath).exists()) {
                     if (!errorLogged) {
                        System.err.println("[MONSTER ERROR] Missing File: " + fullPath);
                        errorLogged = true;
                     }
                     continue; 
                }
                Texture t = new Texture(fullPath);
                textures.add(t); 
                frames.add(new TextureRegion(t));
            } catch (Exception e) {
                System.err.println("Failed to load monster texture: " + fullPath);
            }
        }

        if (frames.size == 0) {
            System.err.println("[CRITICAL] No frames for: " + folderPath);
            try {
                Texture t = new Texture("DEMO/DemoError.png"); 
                textures.add(t);
                frames.add(new TextureRegion(t));
            } catch (Exception e) {}
        }
        
        return new Animation<>(frameDuration, frames, Animation.PlayMode.LOOP);
    }

    public void update(float deltaTime, Vector2 playerPosition, Array<Rectangle> walls) {
        stateTime += deltaTime;
        if (attackTimer > 0) attackTimer -= deltaTime;
        
        float distance = position.dst(playerPosition);
        boolean canSee = false;

        if (distance <= detectionRange) {
            canSee = canSeePlayer(playerPosition, walls);
        }

        if (canSee) {
            if (distance <= attackThreshold) {
                isAttacking = true;
                updateDirection(playerPosition); 
            } 
            else {
                isAttacking = false;
                moveTowardsPlayer(deltaTime, playerPosition, walls);
            }
        } 
        else {
            isAttacking = false;
            roam(deltaTime, walls); 
        }
        
        bounds.setPosition(position.x, position.y);
    }

    public boolean canSeePlayer(Vector2 playerPosition, Array<Rectangle> walls) {
        Vector2 monsterCenter = new Vector2(position.x + 15, position.y + 15);
        Vector2 playerCenter = new Vector2(playerPosition.x + 25, playerPosition.y + 15);

        for (Rectangle wall : walls) {
            if (Intersector.intersectSegmentRectangle(monsterCenter, playerCenter, wall)) {
                return false; 
            }
        }
        return true; 
    }

    private void updateDirection(Vector2 target) {
        float diffX = target.x - position.x;
        float diffY = target.y - position.y;
        
        if (Math.abs(diffY) > Math.abs(diffX)) {
            if (diffY < 0) moveDirection = 0; 
            else moveDirection = 1; 
        } else {
            moveDirection = 2; 
            facingRight = (diffX > 0);
        }
    }

    // --- FIX: UPDATED ROAM WITH SLIDING COLLISION ---
    private void roam(float deltaTime, Array<Rectangle> walls) {
        roamTimer -= deltaTime;
        if (roamTimer <= 0) {
            roamTimer = random.nextFloat() * 3 + 1; 
            roamState = random.nextInt(5); 
        }

        float oldX = position.x;
        float oldY = position.y;
        float roamSpeed = speed * 0.5f; 

        // Determine intended velocity
        float velX = 0;
        float velY = 0;

        switch (roamState) {
            case 0: break;
            case 1: velY = roamSpeed * deltaTime; moveDirection = 1; break;
            case 2: velY = -roamSpeed * deltaTime; moveDirection = 0; break;
            case 3: velX = -roamSpeed * deltaTime; moveDirection = 2; facingRight = false; break;
            case 4: velX = roamSpeed * deltaTime; moveDirection = 2; facingRight = true; break;
        }

        // Move X
        position.x += velX;
        bounds.x = position.x;
        boolean hitWallX = false;
        for (Rectangle wall : walls) {
            if (bounds.overlaps(wall)) {
                position.x = oldX; // Revert X
                bounds.x = oldX;
                hitWallX = true;
                break;
            }
        }

        // Move Y
        position.y += velY;
        bounds.y = position.y;
        boolean hitWallY = false;
        for (Rectangle wall : walls) {
            if (bounds.overlaps(wall)) {
                position.y = oldY; // Revert Y
                bounds.y = oldY;
                hitWallY = true;
                break;
            }
        }
        
        // If hitting a wall, force a direction change sooner
        if (hitWallX || hitWallY) {
            roamTimer = 0;
        }
    }

    protected void moveTowardsPlayer(float deltaTime, Vector2 playerPosition, Array<Rectangle> walls) {
        float oldX = position.x;
        float oldY = position.y;
        
        float diffX = playerPosition.x - position.x;
        float diffY = playerPosition.y - position.y;
        
        if (Math.abs(diffY) > Math.abs(diffX)) {
            if (diffY < 0) moveDirection = 0; 
            else moveDirection = 1; 
        } else {
            moveDirection = 2; 
        }

        if (Math.abs(diffX) > 5) {
            if (diffX > 0) { position.x += speed * deltaTime; facingRight = true; }
            else           { position.x -= speed * deltaTime; facingRight = false; }
        }
        
        bounds.x = position.x;
        for (Rectangle wall : walls) {
            if (bounds.overlaps(wall)) {
                position.x = oldX; bounds.x = oldX; break;
            }
        }

        if (Math.abs(diffY) > 5) {
            if (diffY > 0) position.y += speed * deltaTime;
            else           position.y -= speed * deltaTime;
        }
        
        bounds.y = position.y;
        for (Rectangle wall : walls) {
            if (bounds.overlaps(wall)) {
                position.y = oldY; bounds.y = oldY; break;
            }
        }
    }
    
    public boolean tryAttack() {
        if (isAttacking && attackTimer <= 0) {
            attackTimer = attackCooldown;
            return true; 
        }
        return false;
    }

    public void draw(SpriteBatch batch) {
        // Prevent drawing if animation failed to load
        if (walkAnimation == null && attackAnimation == null) return;

        TextureRegion currentFrame = null;
        
        if (isAttacking) {
            if (moveDirection == 0 && downAttackAnimation != null) currentFrame = downAttackAnimation.getKeyFrame(stateTime, true);
            else if (moveDirection == 1 && upAttackAnimation != null) currentFrame = upAttackAnimation.getKeyFrame(stateTime, true);
            else if (attackAnimation != null) currentFrame = attackAnimation.getKeyFrame(stateTime, true);
        } else {
            if (moveDirection == 0 && downAnimation != null) currentFrame = downAnimation.getKeyFrame(stateTime, true);
            else if (moveDirection == 1 && upAnimation != null) currentFrame = upAnimation.getKeyFrame(stateTime, true);
            else if (walkAnimation != null) currentFrame = walkAnimation.getKeyFrame(stateTime, true);
        }

        if (currentFrame == null) {
            // If specific direction missing, fallback to walkAnimation
            if (walkAnimation != null) currentFrame = walkAnimation.getKeyFrame(stateTime, true);
            else return; 
        }

        if (moveDirection == 2) {
            if (!facingRight && !currentFrame.isFlipX()) currentFrame.flip(true, false);
            else if (facingRight && currentFrame.isFlipX()) currentFrame.flip(true, false);
        } else {
            // Reset flip for up/down if reusing side animation
            if (currentFrame.isFlipX()) currentFrame.flip(true, false);
        }

        batch.draw(currentFrame, position.x, position.y, 40, 40);
    }

    public void dispose() {
        for (Texture t : textures) t.dispose();
    }
    
    public Rectangle getBounds() { return bounds; }
}