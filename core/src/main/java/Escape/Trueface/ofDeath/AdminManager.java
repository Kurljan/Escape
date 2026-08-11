package Escape.Trueface.ofDeath;

import java.util.HashMap;
import java.util.HashSet;
import java.util.ArrayList;

public class AdminManager {

    private int deathCount = 0;
    private final int MAX_LIVES = 3;
    
    public HashSet<String> collectedItems = new HashSet<>(); 
    public HashMap<String, Float> notesOnCooldown = new HashMap<>(); 
    
    // --- FIX: CHANGED TO STRING TO SUPPORT "MapName#ID" ---
    public HashSet<String> unlockedDoors = new HashSet<>(); 
    
    public String checkpointMap = "Room1.tmx";
    public float checkpointX = 100;
    public float checkpointY = 100;
    
    public boolean savedHasBackpack = false;
    public ArrayList<SavedSlotData> savedInventory = new ArrayList<>();

    private HashMap<String, NoteData> storyDatabase;

    public AdminManager() {
        storyDatabase = new HashMap<>();
        initializeStory();
    }

    public void setCheckpoint(String mapName, float x, float y) {
        this.checkpointMap = mapName;
        this.checkpointX = x;
        this.checkpointY = y;
    }

    public void saveInventory(Player player) {
        savedHasBackpack = player.hasBackpack;
        savedInventory.clear();
        
        for (InventorySlot slot : player.inventory.slots) {
            ItemStack stack = slot.getStack();
            if (stack != null) {
                Item item = stack.getItem();
                SavedSlotData data = new SavedSlotData();
                data.id = item.getID();
                data.count = stack.count;
                data.name = item.getName();
                
                if (item instanceof Medkit) {
                    data.type = "Medkit";
                } else if (item instanceof Key) {
                    data.type = "Key";
                    data.keyPassword = ((Key)item).password;
                    // FIX: Save the texture name
                    data.textureSuffix = ((Key)item).getTextureSuffix(); 
                } else if (item instanceof Backpack) {
                    data.type = "Backpack";
                }
                savedInventory.add(data);
            } else {
                savedInventory.add(null); 
            }
        }
    }

    public void restoreInventory(Player player) {
        if (savedHasBackpack) {
            player.equipBackpack();
        }
        
        player.inventory.IDStack.clear();
        
        for (int i = 0; i < savedInventory.size(); i++) {
            SavedSlotData data = savedInventory.get(i);
            if (data != null) {
                Item newItem = null;
                
                if ("Medkit".equals(data.type)) {
                    newItem = new Medkit(0,0,0,0, data.id, data.name, 5, true, 20); 
                } else if ("Key".equals(data.type)) {
                    // FIX: Restore using the saved textureSuffix
                    String tex = (data.textureSuffix != null) ? data.textureSuffix : "1";
                    newItem = new Key(0,0,0,0, data.id, data.name, 1, true, data.keyPassword, tex); 
                } else if ("Backpack".equals(data.type)) {
                    newItem = new Backpack(0,0,0,0, data.id);
                }
                
                if (newItem != null) {
                    player.inventory.slots[i].setStack(new ItemStack(newItem, data.count));
                    player.inventory.IDStack.add(data.id);
                }
            }
        }
    }

    public static class SavedSlotData {
        String type;
        String id;
        String name;
        int count;
        String keyPassword;
        String textureSuffix; // New Field
    }

    private void initializeStory() {
        storyDatabase.put("Note1", new NoteData(
            "I remember the cold table. The doctor wore no mask, only greed that\n" +"shone in the dark\n"+"I brought a heart like one buys meat from a butcher"
            +"It beats inside me, but it is not mine.\n\n"+"What did I truly lose on that table? (Hint: It is not blood)", "SOUL"));
        storyDatabase.put("Note2", new NoteData(
            "They locked them in here to forget...\nSociety turns its eyes away from \n" +"The broken, the poor. They walked past me in the alley when\n"+
        "my chest tightend, They stepped over me.\n\n"+
            "What is the true sickness of this city?", "APATHY"));
        storyDatabase.put("Note3", new NoteData(
        	
            "I hear footsteps. They aren't chasing me. They ARE me.\n\n" +
            "Who is the real monster?", "ME"));
        storyDatabase.put("Diary1", new NoteData(
            "Day 1: The recovery is hard. I feel... heavy.", null));
    }

    public NoteData getNoteData(String id) { return storyDatabase.get(id); }
    public void recordDeath() { deathCount++; }
    public boolean isBadEnding() { return deathCount > MAX_LIVES; }
    public int getRemainingLives() { return MAX_LIVES - deathCount; }

    public class NoteData {
        public String content, answer; 
        public NoteData(String c, String a) { content = c; answer = a; }
    }
}