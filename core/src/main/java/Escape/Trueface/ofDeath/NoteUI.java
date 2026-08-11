package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;

public class NoteUI {

    private Escape game; // Added to allow switching screens
    private Stage stage;
    private Table rootTable;
    private Label contentLabel;
    private TextField answerField;
    private TextButton actionButton;
    private TextButton closeButton;
    private Label feedbackLabel;
    
    private Note currentNote;
    private boolean isVisible = false;

    private AdminManager adminManager;
    private MapManager mapManager;
    private final float COOLDOWN_TIME = 15.0f;

    // UPDATED CONSTRUCTOR: Now accepts 'Escape game'
    public NoteUI(Escape game, Stage stage, Skin skin, AdminManager adminManager, MapManager mapManager) {
        this.game = game;
        this.adminManager = adminManager;
        this.mapManager = mapManager;
        this.stage = stage;

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.setVisible(false);
        
        // Dim the background
        Image screenDimmer = new Image(skin.newDrawable("white", new Color(0, 0, 0, 0.9f)));
        screenDimmer.setFillParent(true);
        rootTable.addActor(screenDimmer);
        
        // --- NOTE CONTAINER WITH BACKGROUND ---
        Table noteContainer = new Table();
        try {
            noteContainer.setBackground(new Image(new Texture(Gdx.files.internal("Notes.png"))).getDrawable());
        } catch (Exception e) {
            // Fallback if texture missing
        }
        
        // --- CONTENT TABLE ---
        Table contentTable = new Table();
        
        // --- 1. NOTE CONTENT (TOP) ---
        BitmapFont bigFont = new BitmapFont();
        bigFont.getData().setScale(1.4f); 
        Label.LabelStyle labelStyle = new Label.LabelStyle(bigFont, Color.BLACK);
        
        contentLabel = new Label("", labelStyle);
        contentLabel.setWrap(true);
        contentLabel.setAlignment(Align.topLeft); 
        
        contentTable.add(contentLabel)
            .width(680)
            .height(240)
            .padTop(170) 
            .padLeft(40)
            .padRight(40)
            .top()
            .row();

        // --- 2. ANSWER FIELD (MIDDLE) ---
        TextField.TextFieldStyle tfStyle = new TextField.TextFieldStyle();
        tfStyle.font = new BitmapFont();
        tfStyle.fontColor = Color.BLACK; 
        tfStyle.cursor = null;    
        tfStyle.selection = null; 
        tfStyle.background = null; 
        
        answerField = new TextField("", tfStyle);
        
        contentTable.add(answerField)
            .width(390)
            .height(30)
            .left()
            .padLeft(310) 
            .padTop(75)   
            .row();

        // --- 3. FEEDBACK LABEL (MIDDLE-BOTTOM) ---
        Label.LabelStyle feedbackStyle = new Label.LabelStyle(new BitmapFont(), Color.RED);
        feedbackLabel = new Label("", feedbackStyle);
        contentTable.add(feedbackLabel).padTop(10).row();

        // --- 4. BUTTONS (BOTTOM) ---
        TextButton.TextButtonStyle btnStyle = new TextButton.TextButtonStyle();
        btnStyle.font = new BitmapFont();
        btnStyle.fontColor = null; 
        btnStyle.downFontColor = null;
        btnStyle.overFontColor = null;
        btnStyle.up = null; 
        btnStyle.down = null;
        btnStyle.over = null;
        
        Table buttonTable = new Table();

        actionButton = new TextButton("", btnStyle);
        actionButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                handleButtonClick();
            }
        });
        
        closeButton = new TextButton("", btnStyle);
        closeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hide();
            }
        });

        buttonTable.add(actionButton).width(200).height(50).padRight(20);
        buttonTable.add(closeButton).width(200).height(50).padLeft(20); 
        
        contentTable.add(buttonTable).padTop(200).padBottom(30);
        
        noteContainer.add(contentTable).expand().fill();
        rootTable.add(noteContainer).size(800, 800); 
        stage.addActor(rootTable);
    }

    public void show(Note note) {
        this.currentNote = note;
        this.isVisible = true;
        this.rootTable.setVisible(true);
        
        contentLabel.setText(note.content);
        feedbackLabel.setText("");
        answerField.setText("");

        if (note.puzzleAnswer != null && !note.isSolved) {
            answerField.setVisible(true);
            actionButton.setVisible(true);
            closeButton.setVisible(true);
            stage.setKeyboardFocus(answerField); 
        } else {
            answerField.setVisible(false);
            actionButton.setVisible(false);
            closeButton.setVisible(true);
            stage.setKeyboardFocus(null);
        }
    }

    private void handleButtonClick() {
        if (currentNote.puzzleAnswer != null && !currentNote.isSolved) {
            
            // CHECK ANSWER (Includes Cheat Code "WIN")
            boolean isCorrect = currentNote.checkAnswer(answerField.getText());
            boolean isCheat = "WIN".equalsIgnoreCase(answerField.getText());

            if (isCorrect || isCheat) {
                
                // --- CHEAT CODE: Instantly win ---
                if (isCheat) {
                    game.setScreen(new WinScreen(game));
                    return;
                }
                
                // --- NORMAL SUCCESS (including Note3) ---
                // Mark note as collected FIRST so the key gate check passes
                if (adminManager != null) adminManager.collectedItems.add(currentNote.id);
                if (mapManager != null) mapManager.getNotes().removeValue(currentNote, true);
                
                // Show appropriate feedback message
                if ("Note3".equals(currentNote.id)) {
                    feedbackLabel.setText("TRUTH REVEALED.\nGet the final key and escape.");
                } else {
                    feedbackLabel.setText("CORRECT. TRUTH REVEALED.\nYou can now get the key to the next floor.");
                }
                feedbackLabel.setColor(Color.GREEN);
                actionButton.setVisible(false);
                answerField.setVisible(false);
                
            } else {
                // --- FAILURE ---
                feedbackLabel.setText("INCORRECT. THE LIE REMAINS.");
                feedbackLabel.setColor(Color.RED);
                
                if (adminManager != null) adminManager.notesOnCooldown.put(currentNote.id, COOLDOWN_TIME);
            }
        } else {
            hide();
        }
    }

    public void hide() {
        isVisible = false;
        rootTable.setVisible(false);
        Gdx.input.setOnscreenKeyboardVisible(false);
        stage.setKeyboardFocus(null);
    }

    public boolean isVisible() {
        return isVisible;
    }
}