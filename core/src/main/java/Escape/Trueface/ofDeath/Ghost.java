package Escape.Trueface.ofDeath;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Ghost extends Monster {

    private float ghostRoamTimer = 0f;
    private int ghostRoamState = 0;

    public Ghost(float x, float y) {
        super(x, y);
        
        this.bounds.width = 30f;
        this.bounds.height = 30f;
        
        this.speed = 45f;           
        this.detectionRange = 250f; 
        this.attackThreshold = 35f; 
        this.attackCooldown = 2.0f; 
        
        initAnimations();
    }

    @Override
    protected void initAnimations() {
        downAnimation = loadAnimationSafe("Monster/Ghost/Forward/", 6, 0.25f);
        walkAnimation = loadAnimationSafe("Monster/Ghost/Sidewar/", 5, 0.25f); 
        upAnimation = loadAnimationSafe("Monster/Ghost/Back/", 6, 0.25f);

        attackAnimation = loadAnimationSafe("Monster/Ghost/AttackSide/", 5, 0.2f);
        downAttackAnimation = loadAnimationSafe("Monster/Ghost/AttackForward/", 7, 0.2f);
        upAttackAnimation = loadAnimationSafe("Monster/Ghost/AttackBack/", 7, 0.2f);
    }

    @Override
    public void update(float deltaTime, Vector2 playerPosition, Array<Rectangle> walls) {
        stateTime += deltaTime;
        if (attackTimer > 0) attackTimer -= deltaTime;
        
        float distance = position.dst(playerPosition);
        boolean canSee = false;

        // --- MODIFIED SENSING LOGIC ---
        // Ghost can "sense" player through walls. 
        // We skip canSeePlayer() check and just check distance.
        if (distance <= detectionRange) {
            canSee = true; 
        }

        if (canSee) {
            // --- CHASE MODE (Pass through walls) ---
            if (distance <= attackThreshold) {
                isAttacking = true;
                float diffX = playerPosition.x - position.x;
                float diffY = playerPosition.y - position.y;
                if (Math.abs(diffY) > Math.abs(diffX)) {
                    moveDirection = (diffY < 0) ? 0 : 1; 
                } else {
                    moveDirection = 2; 
                    facingRight = (diffX > 0);
                }
            } 
            else {
                isAttacking = false;
                moveTowardsPlayer(deltaTime, playerPosition, walls);
            }
        } 
        else {
            // --- ROAM MODE (Smart Collision) ---
            isAttacking = false;
            ghostRoam(deltaTime, walls); 
        }
        
        bounds.setPosition(position.x, position.y);
    }

    // Override Chase to ignore walls
    @Override
    protected void moveTowardsPlayer(float deltaTime, Vector2 playerPosition, Array<Rectangle> walls) {
        float diffX = playerPosition.x - position.x;
        float diffY = playerPosition.y - position.y;
        
        if (Math.abs(diffY) > Math.abs(diffX)) {
            moveDirection = (diffY < 0) ? 0 : 1; 
        } else {
            moveDirection = 2; 
        }

        if (Math.abs(diffX) > 5) {
            if (diffX > 0) { position.x += speed * deltaTime; facingRight = true; }
            else           { position.x -= speed * deltaTime; facingRight = false; }
        }
        
        if (Math.abs(diffY) > 5) {
            if (diffY > 0) position.y += speed * deltaTime;
            else           position.y -= speed * deltaTime;
        }
        
        bounds.x = position.x;
        bounds.y = position.y;
    }

    // Custom Roam Logic that handles being "Stuck"
    private void ghostRoam(float deltaTime, Array<Rectangle> walls) {
        ghostRoamTimer -= deltaTime;
        if (ghostRoamTimer <= 0) {
            ghostRoamTimer = MathUtils.random(1f, 3f);
            ghostRoamState = MathUtils.random(0, 5);
        }

        float roamSpeed = speed * 0.5f; 
        float velX = 0, velY = 0;

        switch (ghostRoamState) {
            case 0: break; 
            case 1: velY = roamSpeed * deltaTime; moveDirection = 1; break; // Up
            case 2: velY = -roamSpeed * deltaTime; moveDirection = 0; break; // Down
            case 3: velX = -roamSpeed * deltaTime; moveDirection = 2; facingRight = false; break; // Left
            case 4: velX = roamSpeed * deltaTime; moveDirection = 2; facingRight = true; break; // Right
        }

        // --- SMART COLLISION ---
        bounds.setPosition(position.x, position.y);
        boolean stuckInWall = false;
        for (Rectangle wall : walls) {
            if (bounds.overlaps(wall)) {
                stuckInWall = true;
                break;
            }
        }

        float oldX = position.x;
        float oldY = position.y;
        
        position.x += velX;
        position.y += velY;
        bounds.setPosition(position.x, position.y);

        if (!stuckInWall) {
            for (Rectangle wall : walls) {
                if (bounds.overlaps(wall)) {
                    position.set(oldX, oldY);
                    ghostRoamTimer = 0; 
                    break;
                }
            }
        }
    }
}