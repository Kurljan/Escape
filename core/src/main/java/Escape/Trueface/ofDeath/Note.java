package Escape.Trueface.ofDeath;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;

public class Note extends Rectangle {
    public String id;
    public String content;
    public String puzzleAnswer; // Null if just lore
    public boolean isSolved;
    public Texture texture;

    public Note(float x, float y, float width, float height, String id, String content, String puzzleAnswer, Texture texture) {
        super(x, y, width, height);
        this.id = id;
        this.content = content;
        this.puzzleAnswer = puzzleAnswer;
        this.texture = texture;
        this.isSolved = false;
    }

    public boolean checkAnswer(String input) {
        if (puzzleAnswer == null) return true; // Just reading counts as solved/success
        if (input.trim().equalsIgnoreCase(puzzleAnswer)) {
            isSolved = true;
            return true;
        }
        return false;
    }
}