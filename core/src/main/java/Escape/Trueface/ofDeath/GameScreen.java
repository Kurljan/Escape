package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input; 
import com.badlogic.gdx.Screen; 
import com.badlogic.gdx.graphics.Color; 
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera; 
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture; 
import com.badlogic.gdx.graphics.g2d.BitmapFont; 
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.Iterator;
import java.util.Map;

public class GameScreen implements Screen {

    final Escape game; 
    private OrthographicCamera camera;
    private Viewport viewport;
    private OrthographicCamera hudCamera;
    private Viewport hudViewport;

    private Player player;
    private MapManager mapManager;
    private AdminManager adminManager; 
    private NoteUI noteUI; 
    private Stage uiStage; 

    private Texture profileTexture;
    private ShapeRenderer shapeRenderer;
    
    // --- LIGHTING SYSTEM ---
    private FrameBuffer lightBuffer;
    private TextureRegion lightTexture;
    
    public GameScreen(final Escape game) {
        this(game, null);
    }

    public GameScreen(final Escape game, AdminManager existingAdmin) {
        this.game = game;
        
        camera = new OrthographicCamera();
        viewport = new FitViewport(400, 300, camera);

        hudCamera = new OrthographicCamera();
        hudViewport = new FitViewport(800, 600, hudCamera);

        shapeRenderer = new ShapeRenderer();
        
        try { profileTexture = new Texture("HUD/Profile.png"); } 
        catch (Exception e) { profileTexture = new Texture("DEMO/DemoError.png"); }
        
        if (existingAdmin != null) {
            this.adminManager = existingAdmin;
        } else {
            this.adminManager = new AdminManager();
        }

        player = new Player(0, 0, null); 
        player.setAdminManager(this.adminManager); 
        mapManager = new MapManager(game, player, adminManager); 
        
        mapManager.changeMap(adminManager.checkpointMap, adminManager.checkpointX, adminManager.checkpointY);
        
        if (existingAdmin != null) {
            adminManager.restoreInventory(player);
        }
        
        player.setSoundManager(mapManager.getSoundManager());

        uiStage = new Stage(new ScreenViewport());
        Skin skin = new Skin(); 
        skin.add("default", new BitmapFont());
        try {
            skin.add("white", new Texture(Gdx.files.internal("DEMO/WhitePixel.png"))); 
        } catch (Exception e) {
             skin.add("white", new Texture(Gdx.files.internal("DEMO/DemoError.png")));
        }
        noteUI = new NoteUI(game, uiStage, skin, adminManager, mapManager);
        
        // --- CREATE LIGHT TEXTURE ---
        lightTexture = new TextureRegion(createLightTexture());
        
        Gdx.input.setInputProcessor(null); 
    }
    
    private Texture createLightTexture() {
        int size = 128;
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pixmap.setColor(1, 1, 1, 1);
        pixmap.fillCircle(size/2, size/2, size/2 - 2); 
        Texture t = new Texture(pixmap);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return t;
    }


    @Override
    public void render(float delta) {
        // --- PAUSE CHECK ---
        if (Gdx.input.isKeyJustPressed(Input.Keys.P) && !noteUI.isVisible()) {
            game.setScreen(new MainMenuScreen(game, this));
            return; 
        }

        ScreenUtils.clear(0, 0, 0, 1);

        if (noteUI.isVisible()) {
            uiStage.act(delta);
            uiStage.draw();
            return; 
        } else {
             Gdx.input.setInputProcessor(null);
        }

        Iterator<Map.Entry<String, Float>> iterator = adminManager.notesOnCooldown.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Float> entry = iterator.next();
            float newTimer = entry.getValue() - delta;
            
            if (newTimer <= 0) {
                iterator.remove(); 
            } else {
                entry.setValue(newTimer);
            }
        }

        boolean interactPressed = player.control(delta); 
        mapManager.update(delta, interactPressed); 

        Monster monster = mapManager.getMonster();
        if (monster != null) {
            monster.update(delta, player.position, mapManager.getObjectLayers().get(0)); 
            if (monster.tryAttack()) {
                player.takeDamage(10);
            }
        }
        
        // --- UPDATED DEATH LOGIC ---
        if (player.health <= 0) {
            adminManager.saveInventory(player);
            adminManager.recordDeath(); // Decrease lives
            
            // Check if player has run out of lives
            if (adminManager.getRemainingLives() <= 0) {
                // GAME OVER: Go to Game Over Screen
                game.setScreen(new GameOverScreen(game));
            } else {
                // RESPAWN: Go to Death Quote Screen
                game.setScreen(new DeathQuoteScreen(game, adminManager));
            }
            
            dispose();
            return; 
        }
        
        Array<Note> notes = mapManager.getNotes();
        for(int i = notes.size - 1; i >= 0; i--) { 
            Note note = notes.get(i);
            if (adminManager.notesOnCooldown.containsKey(note.id)) continue; 

            if (player.getBounds().overlaps(note) && Gdx.input.isKeyJustPressed(Input.Keys.F)) {
                noteUI.show(note);
                Gdx.input.setInputProcessor(uiStage); 
                return;
            }
        }
        
        // --- RENDER WORLD ---
        camera.position.set(player.position.x + 25, player.position.y + 15, 0);
        camera.update();
        viewport.apply();
        mapManager.render(camera);

        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();

        for(Medkit medkit : mapManager.getMedkits()) {
            game.batch.draw(medkit.getTexture(), medkit.x, medkit.y, medkit.getWidth(), medkit.getHeight());
        }
        for(Key key : mapManager.getKeys()) {
            game.batch.draw(key.getTexture(), key.x, key.y, key.getWidth(), key.getHeight());
        }
        for(Backpack bp : mapManager.getBackpacks()) {
            game.batch.draw(bp.getTexture(), bp.x, bp.y, bp.getWidth(), bp.getHeight());
        }
        for(Note n : notes) {
            if (adminManager.notesOnCooldown.containsKey(n.id)) continue;
            game.batch.draw(n.texture, n.x, n.y, n.width, n.height);
        }

        player.draw(game.batch);
        if (monster != null) monster.draw(game.batch);
        game.batch.end();
        
        // --- RENDER LIGHTING ---
        renderLights();

        // --- RENDER HUD ---
        drawHUD();
    }
    
    private void renderLights() {
        if (lightBuffer == null) {
            lightBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), false);
        }

        lightBuffer.begin();
        
        Gdx.gl.glClearColor(0, 0, 0, 0.95f); 
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        
        game.batch.setBlendFunction(GL20.GL_ZERO, GL20.GL_ONE_MINUS_SRC_ALPHA);
        
        float playerCX = player.position.x + 20; 
        float playerCY = player.position.y + 15;

        float lightSize = 125f; 
        game.batch.draw(lightTexture, playerCX - lightSize/2, playerCY - lightSize/2, lightSize, lightSize);
        
        game.batch.end();
        lightBuffer.end();
        
        game.batch.setProjectionMatrix(game.batch.getProjectionMatrix().setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight()));
        game.batch.begin();
        game.batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA); 
        
        game.batch.draw(lightBuffer.getColorBufferTexture(), 0, Gdx.graphics.getHeight(), Gdx.graphics.getWidth(), -Gdx.graphics.getHeight());
        
        game.batch.end();
    }
    
    private void drawHUD() {
        hudCamera.update();
        hudViewport.apply();
        game.batch.setProjectionMatrix(hudCamera.combined);

        Inventory inventory = player.inventory;
        float slotSize = 70;
        float slotStartX = 10;
        float slotStartY = 10;
        float slotSpacing = 10; 

        game.batch.begin();
        if (profileTexture != null) game.batch.draw(profileTexture, 10, 540, 70, 70);
        
        for (int i = 0; i < 6; i++ ) {
            InventorySlot slot = inventory.getSlot(i);
            ItemStack stack = slot.getStack();
            
            float x = slotStartX + (i * (slotSize + slotSpacing));
            float y = slotStartY;

            if(stack != null) {
                int count = stack.count;
                game.batch.draw(stack.getItem().getTexture(), x, y, slotSize, slotSize);
                
                if (count > 1 && game.font != null) { 
                    game.font.setColor(Color.WHITE);
                    game.font.draw(game.batch, String.valueOf(count), x + slotSize - 20, y + 20); 
                }
            }
        }
        
        if (game.font != null) {
             game.font.setColor(Color.RED);
             game.font.draw(game.batch, "LIVES: " + adminManager.getRemainingLives(), 100, 500);
             
             if (player.notificationTimer > 0) {
                 game.font.setColor(Color.YELLOW);
                 game.font.draw(game.batch, player.notificationMessage, 220, 300);
             }
        }
        
        game.batch.end();

        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        
        int activeSlotIndex = player.activeSlot; 
        float activeX = slotStartX + (activeSlotIndex * (slotSize + slotSpacing));
        float activeY = slotStartY;
        
        shapeRenderer.setColor(Color.YELLOW); 
        shapeRenderer.rectLine(activeX - 2, activeY - 2, activeX + slotSize + 2, activeY - 2, 4);
        shapeRenderer.rectLine(activeX + slotSize + 2, activeY - 2, activeX + slotSize + 2, activeY + slotSize + 2, 4);
        shapeRenderer.rectLine(activeX + slotSize + 2, activeY + slotSize + 2, activeX - 2, activeY + slotSize + 2, 4);
        shapeRenderer.rectLine(activeX - 2, activeY + slotSize + 2, activeX - 2, activeY - 2, 4);

        shapeRenderer.setColor(Color.FIREBRICK);
        shapeRenderer.rect(84, 560, 200, 20);
        shapeRenderer.setColor(Color.GREEN);
        float hpPercent = (float)player.health / player.maxHealth;
        if (hpPercent < 0) hpPercent = 0;
        shapeRenderer.rect(84, 560, 200 * hpPercent, 20);

        shapeRenderer.setColor(Color.ORANGE);
        shapeRenderer.rect(84, 545, 180, 10);
        shapeRenderer.setColor(Color.YELLOW);
        float staminaPercent = player.stamina / player.maxStamina;
        if (staminaPercent < 0) staminaPercent = 0;
        shapeRenderer.rect(84, 545, 180 * staminaPercent, 10);

        shapeRenderer.end();
        
        viewport.apply(); 
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        hudViewport.update(width, height, true);
        uiStage.getViewport().update(width, height, true);
        if (lightBuffer != null) lightBuffer.dispose();
        lightBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, width, height, false);
    }

    @Override public void dispose() {
        if (mapManager != null) mapManager.dispose(); 
        if (player != null) player.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (profileTexture != null) profileTexture.dispose();
        if (uiStage != null) uiStage.dispose();
        if (lightBuffer != null) lightBuffer.dispose();
        if (lightTexture != null) lightTexture.getTexture().dispose();
    }

    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}