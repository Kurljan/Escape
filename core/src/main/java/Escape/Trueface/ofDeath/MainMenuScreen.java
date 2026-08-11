package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.graphics.GL20;

public class MainMenuScreen implements Screen {

    public Escape game;
    private Stage stage;
    private Skin skin;
    private Texture background;
    
    // The screen to return to if we are Paused
    private Screen parentScreen;

    // Default Constructor (Main Menu)
    public MainMenuScreen(Escape game) {
        this(game, null);
    }

    // Pause Menu Constructor (Pass the running GameScreen here)
    public MainMenuScreen(Escape game, Screen parentScreen) {
        this.game = game;
        this.parentScreen = parentScreen;
        
        // 1. FIX: Reverted filename to the correct "MenuScreen.png"
        try {
            background = new Texture(Gdx.files.internal("MenuBackground.png")); 
        } catch (Exception e) {
            background = new Texture("DEMO/DemoError.png"); 
        }
        
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        skin = new Skin();
        skin.add("default", new BitmapFont());

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = skin.getFont("default");
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.downFontColor = Color.GRAY;
        buttonStyle.overFontColor = Color.YELLOW;
        skin.add("default", buttonStyle);

        Table table = new Table();
        table.setFillParent(true);
        table.bottom(); 

        // Define Buttons
        TextButton resumeBtn = new TextButton("RESUME (P)", buttonStyle);
        TextButton newGameBtn = new TextButton("NEW GAME", buttonStyle);
        TextButton exitBtn = new TextButton("EXIT", buttonStyle);

        // --- BUTTON LISTENERS ---

        // Resume Logic
        resumeBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                resumeGame();
            }
        });

        // New Game Logic (Works for both Main Menu and Pause)
        newGameBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                // If we are in pause, dispose the old game screen first
                if (parentScreen != null) {
                    parentScreen.dispose();
                }
                game.setScreen(new StoryScreen(game)); 
                dispose();
            }
        });

        // Exit Logic
        exitBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        // --- LAYOUT LOGIC ---
        if (this.parentScreen != null) {
            // PAUSE MODE: Show Resume, New Game, and Exit
            table.add(resumeBtn).padBottom(10).width(250).height(50).row();
            table.add(newGameBtn).padBottom(10).width(250).height(50).row();
            table.add(exitBtn).width(250).height(50).padBottom(50);
        } else {
            // MAIN MENU MODE: Show New Game (N) and Exit (ESC)
            // Update text for main menu specific context
            newGameBtn.setText("NEW GAME (N)");
            exitBtn.setText("EXIT (ESC)");
            
            table.add(newGameBtn).padBottom(20).width(250).height(60).row();
            table.add(exitBtn).width(250).height(60).padBottom(100); 
        }

        stage.addActor(table);
    }
    
    private void resumeGame() {
        if (parentScreen != null) {
            game.setScreen(parentScreen); // Go back to the frozen game
            dispose(); // Destroy the menu
        }
    }

    @Override
    public void render(float delta) {
        // --- INPUT HANDLING ---
        if (parentScreen != null) {
            // If Paused: 'P' or 'ESC' Resumes
            if (Gdx.input.isKeyJustPressed(Input.Keys.P) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                resumeGame();
            }
        } else {
            // If Main Menu: 'N' Starts, 'ESC' Exits
            if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
                game.setScreen(new StoryScreen(game)); 
                dispose();
            }
            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                Gdx.app.exit();
            }
        }

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.getBatch().begin();
        stage.getBatch().draw(background, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        stage.getBatch().end();
        stage.draw();
    }

    @Override public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }
    @Override public void dispose() {
        stage.dispose();
        skin.dispose();
        background.dispose();
    }
    
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void show() {}
}