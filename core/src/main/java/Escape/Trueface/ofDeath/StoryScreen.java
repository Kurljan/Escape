package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class StoryScreen implements Screen {

    private final Escape game;
    private Stage stage;
    private Label storyLabel;
    private Label continueLabel;
    
    private String[] storyLines = {
        "I woke up in darkness...",
        "The air smells of rust and old blood.",
        "I don't remember how I got here...",
        "But I can hear them... something is roaming the halls.",
        "I need to find a way out.",
        "I must escape... before I see the true face of death."
    };
    
    private int lineIndex = 0;

    public StoryScreen(Escape game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle style = new Label.LabelStyle(new BitmapFont(), Color.WHITE);
        
        storyLabel = new Label(storyLines[0], style);
        storyLabel.setFontScale(2.0f);
        storyLabel.setWrap(true);
        storyLabel.setAlignment(Align.center);

        continueLabel = new Label("(Click to Continue)", style);
        continueLabel.setFontScale(1.0f);
        continueLabel.setColor(Color.GRAY);

        table.add(storyLabel).width(600).padBottom(50);
        table.row();
        table.add(continueLabel);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (Gdx.input.justTouched()) {
            lineIndex++;
            if (lineIndex < storyLines.length) {
                storyLabel.setText(storyLines[lineIndex]);
            } else {
                game.setScreen(new GameScreen(game));
                dispose();
            }
        }

        stage.act();
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}