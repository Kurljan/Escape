package Escape.Trueface.ofDeath;

public class Screamer extends Monster {

    public Screamer(float x, float y) {
        super(x, y);
        this.speed = 60f;
        this.detectionRange = 150f;
        this.attackThreshold = 40f; 
        this.attackCooldown = 1.5f;
        
        initAnimations();
    }

    @Override
    protected void initAnimations() {
        walkAnimation = loadAnimationSafe("Monster/Screamer/Walk/side/", 4, 0.15f);
        downAnimation = loadAnimationSafe("Monster/Screamer/Walk/Forward/", 4, 0.15f);
        upAnimation   = loadAnimationSafe("Monster/Screamer/Walk/Backward/", 4, 0.15f);

        attackAnimation     = loadAnimationSafe("Monster/Screamer/Attack/side/", 8, 0.1f);
        downAttackAnimation = loadAnimationSafe("Monster/Screamer/Attack/Forward/", 5, 0.1f);
        upAttackAnimation   = loadAnimationSafe("Monster/Screamer/Attack/backward/", 5, 0.1f);
    }
}