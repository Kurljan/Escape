package Escape.Trueface.ofDeath;

public class Death extends Monster {

    public Death(float x, float y) {
        super(x, y); // FIX: Match the 2-argument constructor from Monster.java
        
        // Custom stats for Death
        this.detectionRange = 200f; 
        this.speed = 55f;  
        this.attackThreshold = 50f; 
        this.attackCooldown = 2.0f;
        
        // Adjust hitbox size for a taller monster
        this.bounds.width = 30;
        this.bounds.height = 45;
        
        initAnimations();
    }

    @Override
    protected void initAnimations() {
        // --- WALKING ANIMATIONS ---
        walkAnimation = loadAnimationSafe("Monster/Death/Walk/Side/", 6, 0.15f);
        upAnimation   = loadAnimationSafe("Monster/Death/Walk/Back/", 6, 0.15f);
        downAnimation = loadAnimationSafe("Monster/Death/Walk/Forward/", 5, 0.15f);

        // --- ATTACK ANIMATIONS ---
        attackAnimation     = loadAnimationSafe("Monster/Death/Attack/Side/", 6, 0.1f);
        downAttackAnimation = loadAnimationSafe("Monster/Death/Attack/Forward/", 4, 0.1f);
        upAttackAnimation   = loadAnimationSafe("Monster/Death/Attack/Back/", 5, 0.1f);
    }
}