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

public class BadEndingScreen implements Screen {

    final Escape game;
    private Stage stage;

    public BadEndingScreen(final Escape game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle style = new Label.LabelStyle(new BitmapFont(), Color.RED);
        
        Label title = new Label("TRUE DEATH", style);
        title.setFontScale(4);
        
        Label desc = new Label("Your mind has collapsed. The heart failed.\nThere is no escape from what you did.", style);
        desc.setAlignment(Align.center);
        
        table.add(title).padBottom(50);
        table.row();
        table.add(desc);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.draw();
        
        if (Gdx.input.justTouched()) {
            Gdx.app.exit();
        }
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void dispose() { stage.dispose(); }
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}