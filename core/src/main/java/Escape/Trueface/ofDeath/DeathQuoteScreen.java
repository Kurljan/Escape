package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class DeathQuoteScreen implements Screen {

    final Escape game;
    private Stage stage;
    private AdminManager adminManager;
    private float timer = 0f;

    public DeathQuoteScreen(final Escape game, AdminManager adminManager) {
        this.game = game;
        this.adminManager = adminManager;
        stage = new Stage(new ScreenViewport());
        
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle style = new Label.LabelStyle(new BitmapFont(), Color.WHITE);
        Label.LabelStyle redStyle = new Label.LabelStyle(new BitmapFont(), Color.RED);
        Label.LabelStyle grayStyle = new Label.LabelStyle(new BitmapFont(), Color.GRAY);
        
        int remaining = adminManager.getRemainingLives();
        
        if (remaining == 2) {
            // --- QUOTE 1: Ancient Greek (First Death) ---
            // Row 1: Broken into pieces to highlight "soul" in red
            table.add(new Label("Death frees the ", style));
            table.add(new Label("soul", redStyle));
            table.add(new Label(" from the weight of the body,", style));
            table.row();
            
            // Row 2
            Label l2 = new Label("allowing the truth to be seen clearly", style);
            l2.setAlignment(Align.center);
            table.add(l2).colspan(3).padTop(10);
            table.row();
            
            // Author
            Label l3 = new Label("- Ancient Greek Philosophy", grayStyle);
            table.add(l3).colspan(3).padTop(20);
            
        } else if (remaining == 1) {
            // --- QUOTE 2: Humanist (Second Death) ---
            Label l = new Label("\"When life ends, what remains is the imprint\nof our own kindness on the world\"", style);
            l.setAlignment(Align.center);
            table.add(l);
            table.row();
            
            Label author = new Label("- Humanist", grayStyle);
            table.add(author).padTop(20);
            
        } else {
            // --- QUOTE 3: Hinduism (Third Death / Game Over) ---
            Label l = new Label("\"Death is not escape - only the turning of a wheel\nthat remembers every shadow a soul has carried.\"", style);
            l.setAlignment(Align.center);
            table.add(l);
            table.row();
            
            Label author = new Label("- Hinduism", grayStyle);
            table.add(author).padTop(20);
        }
        
        // Add a small "Continue" hint at the bottom
        Label continueLabel = new Label("(Click to Continue)", grayStyle);
        continueLabel.setFontScale(0.8f);
        table.row();
        table.add(continueLabel).colspan(3).padTop(100);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        stage.draw();
        
        timer += delta;
        // Wait 1 second before allowing click, to prevent accidental skips
        if (timer > 1.0f && Gdx.input.justTouched()) {
            if (adminManager.getRemainingLives() <= 0) {
                // If no lives left, go to Game Over screen
                game.setScreen(new BadEndingScreen(game));
            } else {
                // If lives remain, respawn (Reload GameScreen with existing data)
                game.setScreen(new GameScreen(game, adminManager));
            }
            dispose();
        }
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void dispose() { stage.dispose(); }
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
