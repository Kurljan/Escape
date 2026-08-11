package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class GameOverScreen implements Screen {

    final Escape game;
    private Stage stage;
    private Skin skin;

    public GameOverScreen(final Escape game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // --- CREATE STYLE ---
        skin = new Skin();
        
        // Create default font (or load your specific font here if you have one)
        skin.add("default", new BitmapFont());

        // 1. MINIMAL TITLE STYLE
        Label.LabelStyle labelStyle = new Label.LabelStyle(skin.getFont("default"), Color.RED);
        
        // 2. MINIMAL BUTTON STYLE (No Boxes)
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.font = skin.getFont("default");
        
        // Normal text color
        textButtonStyle.fontColor = Color.WHITE; 
        // Color when mouse hovers over it (Visual feedback without a box)
        textButtonStyle.overFontColor = Color.RED; 
        // Color when clicked
        textButtonStyle.downFontColor = Color.GRAY; 

        skin.add("default", textButtonStyle);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label title = new Label("YOU DIED", labelStyle);
        title.setFontScale(3);

        TextButton menuBtn = new TextButton("MAIN MENU", textButtonStyle);
        TextButton exitBtn = new TextButton("EXIT GAME", textButtonStyle);

        // --- LISTENERS ---
        menuBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
                dispose();
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        // --- LAYOUT ---
        table.add(title).padBottom(60);
        table.row();
        // Increased padding to space them out nicely
        table.add(menuBtn).padBottom(20); 
        table.row();
        table.add(exitBtn);
    }

    @Override
    public void render(float delta) {
        // Clear screen to BLACK
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        
        stage.act();
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void dispose() { stage.dispose(); skin.dispose(); }
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}