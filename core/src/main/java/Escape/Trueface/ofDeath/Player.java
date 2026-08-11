package Escape.Trueface.ofDeath;

import java.util.Stack;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Player {

    public Vector2 position;
    public Rectangle bounds;

    // --- HEALTH ---
    public int health = 100;
    public int maxHealth = 100;
    private float immunityTimer = 0;
    private float hurtTimer = 0f;
    private final float hurtDuration = 0.3f;
    
    // --- STAMINA ---
    public float stamina = 100f;
    public float maxStamina = 100f;
    private float staminaDrain = 30f; 
    private float staminaRegen = 15f; 
    
    // --- MOVEMENT SPEEDS ---
    private float walkSpeed = 100f;
    private float runSpeed = 160f; 
    private float speed = 100f;
    private float footstepTimer = 0f; 

    // --- ANIMATIONS ---
    private Animation<TextureRegion> sideAnimation; 
    private Animation<TextureRegion> upAnimation;   
    private Animation<TextureRegion> downAnimation; 
    private Animation<TextureRegion> currentAnimation; 
    
    private float stateTime;
    private Array<Texture> allTextures; 

    private Array<Array<Rectangle>> worldObjects; 
    private Array<Medkit> medkits;
    private Array<Key> keys;
    private Array<Door> doorObjs;
    private Array<Backpack> backpacks;
    
    // --- STATES ---
    private boolean isMoving = false;
    private int direction = 0; 
    private boolean facingRight = true;
    public boolean hasBackpack = false; 

    private boolean interactPressed = false; 
    public Inventory inventory;
    public int activeSlot = 0; 
    public Stack<String> keyCodes; 
    
    // --- NOTIFICATIONS ---
    public String notificationMessage = "";
    public float notificationTimer = 0f;
    
    private SoundManager sfx;
    private AdminManager adminManager; 

    public Player(float x, float y, Array<Array<Rectangle>> worldObjects) {
        this.worldObjects = worldObjects;
        position = new Vector2(x, y);
        bounds = new Rectangle(x + 10, y, 24, 30); 
        
        allTextures = new Array<>();
        keyCodes = new Stack<String>();
        inventory = new Inventory();

        sideAnimation = loadAnimation("Player/WalkingNoBag/", 4);
        downAnimation = loadAnimation("Player/WalkingForwardNoBag/", 3);
        upAnimation = downAnimation;
        
        currentAnimation = sideAnimation;
        stateTime = 0f;
    }
    
    public void setSoundManager(SoundManager sfx) {
        this.sfx = sfx;
    }
    
    public SoundManager getSoundManager() {
        return this.sfx;
    }

    public void setAdminManager(AdminManager adminManager) {
        this.adminManager = adminManager;
    }

    // --- NEW GETTER FOR KEY PERSISTENCE ---
    public AdminManager getAdminManager() {
        return this.adminManager;
    }

    private Animation<TextureRegion> loadAnimation(String folderPath, int count) {
        Array<TextureRegion> frames = new Array<>();
        boolean errorLogged = false;

        for (int i = 1; i <= count; i++) {
            String fullPath = folderPath + i + ".png";
            try {
                if (!Gdx.files.internal(fullPath).exists()) {
                     if (!errorLogged) {
                        System.err.println("[ERROR] Missing File: " + fullPath);
                        errorLogged = true;
                     }
                     continue; 
                }
                Texture t = new Texture(fullPath);
                allTextures.add(t);
                frames.add(new TextureRegion(t));
            } catch (Exception e) {
                System.err.println("Failed to load: " + fullPath);
            }
        }

        if (frames.size == 0) {
            try {
                Texture t = new Texture("DEMO/DemoError.png"); 
                allTextures.add(t);
                frames.add(new TextureRegion(t));
            } catch (Exception e) { }
        }
        
        return new Animation<>(0.15f, frames, Animation.PlayMode.LOOP);
    }
    
    public void equipBackpack() {
        if (!hasBackpack) {
            hasBackpack = true;
            if(sfx != null) sfx.playPlayerPickup(); 
            
            dispose(); 
            allTextures.clear(); 

            sideAnimation = loadAnimation("Player/Walking/", 4); 
            downAnimation = loadAnimation("Player/Walking Forward/", 3); 
            upAnimation = loadAnimation("Player/Walking Back/", 2); 
            
            System.out.println("Backpack Equipped!");
        }
    }
    
    public void setWorldObjects(Array<Array<Rectangle>> newWorldObjects) { this.worldObjects = newWorldObjects; }
    public void setMedkits(Array<Medkit> newMedkits) { this.medkits = newMedkits; }
    public void setKeys(Array<Key> newKeys) { this.keys = newKeys; }
    public void setDoors(Array<Door> newDoors) { this.doorObjs= newDoors; }
    public void setBackpacks(Array<Backpack> newBackpacks) { this.backpacks = newBackpacks; } 

    public Array<Door> getDoors() { return this.doorObjs; }
    public Rectangle getBounds() { return bounds; }
    
    public boolean control(float delta) {
        if (worldObjects == null || worldObjects.size < 1) return false;
        Array<Rectangle> walls = worldObjects.get(0);
        
        if (notificationTimer > 0) {
            notificationTimer -= delta;
        }
        
        if (backpacks != null) {
            for (int i = backpacks.size - 1; i >= 0; i--) {
                Backpack bp = backpacks.get(i);
                if (this.bounds.overlaps(bp)) {
                    if (Gdx.input.isKeyJustPressed(Input.Keys.F)) {
                        equipBackpack();      
                        if (adminManager != null) adminManager.collectedItems.add(bp.getID()); 
                        backpacks.removeIndex(i); 
                    }
                    break;
                }
            }
        }

        if (medkits != null) {
            for(int i = medkits.size - 1; i >= 0; i--) {
                Medkit medkit = medkits.get(i);
                if(this.bounds.overlaps(medkit)) {
                    if (hasBackpack) { 
                        ItemStack itemStack = new ItemStack(medkit, 1);
                        if(Gdx.input.isKeyJustPressed(Input.Keys.F)) {
                            if (inventory.addStack(itemStack)) {
                                if(sfx != null) sfx.playPlayerPickup(); 
                                if (adminManager != null) adminManager.collectedItems.add(medkit.getID()); 
                                medkits.removeIndex(i);
                            }
                        }
                    }
                    break; 
                }
            }
        }
        
        if (keys != null) {
            for(int i = keys.size - 1; i >= 0; i--) {
                Key key = keys.get(i);
                if(this.bounds.overlaps(key)) {
                    if (hasBackpack) {
                        ItemStack itemStack = new ItemStack(key, 1);
                        if(Gdx.input.isKeyJustPressed(Input.Keys.F)) {
                            
                            // --- PUZZLE RESTRICTIONS ---
                            // Check Note1 for Key 10
                            if ("9".equals(key.getID())) {
                                if (adminManager != null && !adminManager.collectedItems.contains("Note1")) {
                                    notificationMessage = "I need to solve the 'Surgery' riddle first.";
                                    notificationTimer = 3.0f;
                                    return true;
                                }
                            }
                            // Check Note2 for Key 25
                            if ("25".equals(key.getID())) {
                                if (adminManager != null && !adminManager.collectedItems.contains("Note2")) {
                                    notificationMessage = "I need to solve the 'Apathy' riddle first.";
                                    notificationTimer = 3.0f;
                                    return true;
                                }
                            }
                            // Check Note3 for Key 12
                            if ("11".equals(key.getID())) {
                                if (adminManager != null && !adminManager.collectedItems.contains("Note3")) {
                                    notificationMessage = "I need to solve the final riddle first.";
                                    notificationTimer = 3.0f;
                                    return true;
                                }
                            }
                            // ---------------------------

                            if (inventory.addStack(itemStack)) {
                                if(sfx != null) sfx.playPlayerPickup(); 
                                if (adminManager != null) adminManager.collectedItems.add(key.getID()); 
                                keys.removeIndex(i);
                            }
                        }
                    }
                    break; 
                }
            }
        }

        boolean isSprinting = Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT);
        if (isSprinting && stamina > 0) {
            speed = runSpeed;
            stamina -= staminaDrain * delta;
        } else if (isSprinting && stamina <= 0) {
            speed = walkSpeed;
        } else {
            speed = walkSpeed;
            if (stamina < maxStamina) stamina += staminaRegen * delta;
        }
        if (stamina < 0) stamina = 0;
        if (stamina > maxStamina) stamina = maxStamina;

        isMoving = false;
        if (Gdx.input.isKeyPressed(Input.Keys.W)) { isMoving = true; direction = 1; }
        else if (Gdx.input.isKeyPressed(Input.Keys.S)) { isMoving = true; direction = 0; }
        else if (Gdx.input.isKeyPressed(Input.Keys.A)) { isMoving = true; direction = 2; facingRight = false; }
        else if (Gdx.input.isKeyPressed(Input.Keys.D)) { isMoving = true; direction = 2; facingRight = true; }

        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_1)) activeSlot = 0;
        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_2)) activeSlot = 1;
        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_3)) activeSlot = 2;
        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_4)) activeSlot = 3;
        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_5)) activeSlot = 4;
        if(Gdx.input.isKeyJustPressed(Input.Keys.NUM_6)) activeSlot = 5;
        
        interactPressed = Gdx.input.isKeyJustPressed(Input.Keys.F);
        boolean useInventory = Gdx.input.isKeyJustPressed(Input.Keys.E);

        if (isMoving) {
            move(delta, walls);
            float animSpeed = (speed == runSpeed) ? 1.5f : 1.0f;
            stateTime += delta * animSpeed;
            
            footstepTimer -= delta;
            if (footstepTimer <= 0) {
                if(sfx != null) sfx.playPlayerFootstep();
                footstepTimer = (speed == runSpeed) ? 0.3f : 0.45f; 
            }
        } else {
            stateTime = 0;
            footstepTimer = 0; 
        }

        if (useInventory) useItem();
        if (immunityTimer > 0) immunityTimer -= delta;
        if (hurtTimer > 0) hurtTimer -= delta;
        
        return interactPressed;
    }

    private void move(float deltaTime, Array<Rectangle> walls) {
        float prevX = position.x;
        float prevY = position.y;
        float boundsOffsetX = 16; 
        
        if (Gdx.input.isKeyPressed(Input.Keys.A)) position.x -= speed * deltaTime;
        if (Gdx.input.isKeyPressed(Input.Keys.D)) position.x += speed * deltaTime;

        bounds.x = position.x + boundsOffsetX;
        for (Rectangle wall : walls) {
            if (bounds.overlaps(wall)) {
                position.x = prevX;
                bounds.x = position.x + boundsOffsetX;
                break;
            }
        }

        if (Gdx.input.isKeyPressed(Input.Keys.W)) position.y += speed * deltaTime;
        if (Gdx.input.isKeyPressed(Input.Keys.S)) position.y -= speed * deltaTime;

        bounds.y = position.y;
        for (Rectangle wall : walls) {
            if (bounds.overlaps(wall)) {
                position.y = prevY;
                bounds.y = position.y;
                break;
            }
        }
    }

    private void useItem() {
        if (activeSlot < 0 || activeSlot >= inventory.slots.length) return;
        InventorySlot slot = inventory.getSlot(activeSlot);
        if (slot == null || slot.isEmpty()) return;
        ItemStack stack = slot.getStack();
        
        boolean consumed = stack.getItem().use(this);
        if (consumed) inventory.removeStack(activeSlot, 1); 
    }
    
    public void heal(int amount) {
        this.health += amount;
        if (this.health > this.maxHealth) this.health = this.maxHealth;
        if (sfx != null) sfx.playPlayerHeal();
    }
    
    public void takeDamage(int amount) {
        if (immunityTimer <= 0) {
            health -= amount;
            if (health < 0) health = 0;
            immunityTimer = 1.0f;
            hurtTimer = hurtDuration;
            if (sfx != null) sfx.playPlayerHurt();
            System.out.println("Ouch! Player Health: " + health);
        }
    }

    public void draw(SpriteBatch batch) {
        if (direction == 1) currentAnimation = upAnimation;
        else if (direction == 0) currentAnimation = downAnimation;
        else currentAnimation = sideAnimation;

        if (currentAnimation == null) return;

        TextureRegion currentFrame = currentAnimation.getKeyFrame(stateTime, true);

        if (currentAnimation == sideAnimation) {
            if (!facingRight && !currentFrame.isFlipX()) currentFrame.flip(true, false);
            else if (facingRight && currentFrame.isFlipX()) currentFrame.flip(true, false);
        } else {
            if (currentFrame.isFlipX()) currentFrame.flip(true, false);
        }

        if (hurtTimer > 0) batch.setColor(1, 0, 0, 0.5f);
        else batch.setColor(1, 1, 1, 1);

        batch.draw(currentFrame, position.x, position.y, 50, 30);
        batch.setColor(1, 1, 1, 1);
    }

    public void drawBounds(ShapeRenderer shapeRenderer) {
        shapeRenderer.setColor(Color.LIME); 
        shapeRenderer.rect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    public void dispose() {
        if (allTextures != null) {
            for (Texture t : allTextures) t.dispose();
        }
    }

    public int getDirection() {
        return direction;
    }

    public boolean isFacingRight() {
        return facingRight;
    }
}