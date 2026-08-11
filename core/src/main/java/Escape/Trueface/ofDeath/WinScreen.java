package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class WinScreen implements Screen {

    final Escape game;
    private Stage stage;
    private Skin skin;

    public WinScreen(final Escape game) {
        this.game = game;
        
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        createBasicSkin();

        Label.LabelStyle titleStyle = new Label.LabelStyle(skin.getFont("default"), Color.LIME);
        Label.LabelStyle quoteStyle = new Label.LabelStyle(skin.getFont("default"), Color.WHITE);
        
        titleStyle.font.getData().setScale(3.0f);
        quoteStyle.font.getData().setScale(1.2f); 

        TextButton.TextButtonStyle buttonStyle = skin.get("default", TextButton.TextButtonStyle.class);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // --- RANDOM SAYINGS LOGIC ---
        String[] sayings = {
            "Freedom is the oxygen of the soul.",
            "The best way to predict the future is to create it.",
            "Every second is a chance to turn your life around.",
            "Life is 10% what happens to us and 90% how we react to it.",
            "You have survived the darkness to see the beauty of the light.",
            "Happiness is not something ready made. It comes from your own actions."
        };

        String randomQuote = sayings[MathUtils.random(sayings.length - 1)];

        // --- UI CONTENT ---
        Label title = new Label("ESCAPED!", titleStyle);
        
        Label message = new Label(randomQuote, quoteStyle);
        message.setWrap(true); 
        message.setAlignment(Align.center); 

        TextButton menuBtn = new TextButton("MAIN MENU", buttonStyle);
        TextButton exitBtn = new TextButton("EXIT GAME", buttonStyle);

        menuBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MainMenuScreen(game));
                dispose();
            }
        });

        exitBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        // --- LAYOUT ---
        table.add(title).padBottom(30).row();
        table.add(message).width(600).padBottom(80).row(); 
        table.add(menuBtn).width(200).height(50).padBottom(20).row();
        table.add(exitBtn).width(200).height(50).row();
    }

    private void createBasicSkin() {
        skin = new Skin();
        
        // Generate a 1x1 white texture for button backgrounds
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture whiteTexture = new Texture(pixmap);
        
        // FIX: Add it as a TextureRegion, not just a Texture
        skin.add("white", new TextureRegion(whiteTexture));
        
        // Add default font
        BitmapFont defaultFont = new BitmapFont();
        skin.add("default", defaultFont);

        // Configure Button Style
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        // Now "white" is correctly registered as a region, so this won't crash
        textButtonStyle.up = new TextureRegionDrawable(skin.getRegion("white")).tint(Color.DARK_GRAY);
        textButtonStyle.down = new TextureRegionDrawable(skin.getRegion("white")).tint(Color.GRAY);
        textButtonStyle.over = new TextureRegionDrawable(skin.getRegion("white")).tint(Color.LIGHT_GRAY);
        textButtonStyle.font = skin.getFont("default");
        skin.add("default", textButtonStyle);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void dispose() { stage.dispose(); skin.dispose(); }
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}