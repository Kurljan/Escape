package Escape.Trueface.ofDeath;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import java.util.HashMap;
import java.util.Random;
import com.badlogic.gdx.audio.Music;

public class MapManager {

    final Escape game;
    private final Player player;
    private final AdminManager adminManager;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;
    private String currentMapName;

    // Arrays
    private final Array<Key> keys;
    private final Array<Medkit> medkits;
    private final Array<Backpack> backpacks;
    private final Array<Note> notes;
    private final Array<Rectangle> walls;
    private final Array<Rectangle> spawnItems;
    private final Array<Array<Rectangle>> objectLayers;
    private final Array<Rectangle> doors; 
    private final Array<Door> doorObjs;
    private final Array<RectangleMapObject> doorMapObjects;

    // Trigger Lists 
    private final Array<Rectangle> door3Triggers = new Array<>();
    private final Array<Rectangle> kitchenTriggers = new Array<>();
    private final Array<Rectangle> morgueTriggers = new Array<>();
    private final Array<Rectangle> isolationTriggers = new Array<>();
    private final Array<Rectangle> treatmentTriggers = new Array<>();
    private final Array<Rectangle> nurseQTriggers = new Array<>();
    private final Array<Rectangle> nurseOfficeTriggers = new Array<>();

    private Monster monster;
    private String monsterLocation = "Asylum1.tmx";
    
    // FIX: Reduced initial timer so monster appears quickly after game start
    private float monsterRoomTimer = 2.0f; 

    // --- MONSTER TERRITORIES ---
    private final Array<String> screamerRooms;
    private final Array<String> deathRooms; 
    
    private boolean monsterIsChasing = false;

    private float mapSwitchTimer = 0;

    private final HashMap<String, Vector2> monsterPositions;
    private float nextSpawnX = -1;
    private float nextSpawnY = -1;

    private Music[] ambienceTracks = new Music[5];
    private Music currentBGM;
    private final Random random;
    private boolean isBGMInitialized = false;
    private SoundManager sfx;

    private Texture noteTexture;

    public MapManager(Escape game, Player player, AdminManager adminManager) {
        this.game = game;
        this.player = player;
        this.adminManager = adminManager;
        
        this.player.setAdminManager(adminManager); 

        this.keys = new Array<>();
        this.medkits = new Array<>();
        this.backpacks = new Array<>();
        this.notes = new Array<>();

        this.walls = new Array<>();
        this.spawnItems = new Array<>();
        this.doors = new Array<>();
        this.doorObjs = new Array<>();
        this.doorMapObjects = new Array<>();

        this.objectLayers = new Array<>();
        objectLayers.add(walls);
        objectLayers.add(spawnItems);

        this.monsterPositions = new HashMap<>();

        // --- 1. SCREAMER ROOMS ---
        this.screamerRooms = new Array<>();
        screamerRooms.add("Kitchen.tmx");
        screamerRooms.add("Morgue.tmx");
        screamerRooms.add("Treatment Room.tmx");
        screamerRooms.add("Nurse Quarters.tmx");
        screamerRooms.add("NurseOffice.tmx");

        // --- 2. DEATH ROOMS ---
        this.deathRooms = new Array<>();
        deathRooms.add("Asylum3.tmx");
        deathRooms.add("4.tmx");
        deathRooms.add("5.tmx");
        deathRooms.add("3.tmx");
        deathRooms.add("deatt.tmx");
        deathRooms.add("Isolationcamp.tmx");
        
        this.random = new Random();
        this.sfx = new SoundManager();
        initializeBGM();
        startBGM();

        try {
            noteTexture = new Texture(Gdx.files.internal("Notes.png"));
        } catch (Exception e) {
            noteTexture = null;
            Gdx.app.error("MapManager", "Could not load Notes/note.png: " + e.getMessage());
        }
    }

    public SoundManager getSoundManager() { return this.sfx; }
    public Array<Backpack> getBackpacks() { return backpacks; }
    public Array<Note> getNotes() { return notes; }
    public String getCurrentMapName() { return currentMapName; } 

    private void initializeBGM() {
        if (isBGMInitialized) return;
        for (int i = 0; i < ambienceTracks.length; i++) {
            String path = "SFX/BGM/BGMAmbience" + (i + 1) + ".mp3";
            try {
                ambienceTracks[i] = Gdx.audio.newMusic(Gdx.files.internal(path));
            } catch (Exception e) {
                Gdx.app.error("MapManager", "Failed to load BGM: " + path + " -> " + e.getMessage());
                ambienceTracks[i] = null;
            }
        }
        isBGMInitialized = true;
    }

    private void startBGM() {
        if (!isBGMInitialized || ambienceTracks.length == 0) return;
        if (currentBGM != null) currentBGM.stop();
        Music nextTrack = null;
        int maxAttempts = ambienceTracks.length;
        for (int i = 0; i < maxAttempts; i++) {
            int index = random.nextInt(ambienceTracks.length);
            nextTrack = ambienceTracks[index];
            if (nextTrack != null) break;
        }
        if (nextTrack == null) return;
        currentBGM = nextTrack;
        currentBGM.setOnCompletionListener(music -> startBGM());
        currentBGM.setLooping(false);
        currentBGM.setVolume(0.7f);
        currentBGM.play();
    }

    public Monster getMonster() { return monster; }
    public Array<Array<Rectangle>> getObjectLayers() { return objectLayers; }
    public Array<Medkit> getMedkits() { return medkits; }
    public Array<Key> getKeys() { return keys; }

    public void update(float deltaTime, boolean interactPressed) {
        if (mapSwitchTimer > 0) mapSwitchTimer -= deltaTime;
        checkMapTransitions(interactPressed);
        simulateMonsterMovement(deltaTime);
    }

    public void render(OrthographicCamera camera) {
        if (mapRenderer != null) {
            mapRenderer.setView(camera);
            mapRenderer.render();
        }
    }

    private void simulateMonsterMovement(float delta) {
        if (currentMapName == null) return;

        // --- GHOST LOGIC (Asylum 2) ---
        if ("Asylum2.tmx".equals(currentMapName)) {
            if (monster == null) spawnMonster();
            updateMonsterChasing();
            return;
        }

        // --- DEATH LOGIC (New Maps) ---
        if (deathRooms.contains(currentMapName, false)) {
            if (monster == null && monsterLocation.equals(currentMapName)) {
                spawnMonster();
            }
            // Cycle: 30s Roaming Side Rooms <-> 20s Staying in Base (Asylum3)
            updateMonsterWander(delta, deathRooms, "Asylum3.tmx", 30.0f, 20.0f); 
            return;
        }

        // --- SCREAMER LOGIC (Default/Asylum 1) ---
        updateMonsterWander(delta, screamerRooms, "Asylum1.tmx", 90.0f, 40.0f);
    }

    private void updateMonsterWander(float delta, Array<String> roomList, String hubMap, float roamTime, float baseTime) {
        if (monster != null) {
            updateMonsterChasing();
            checkMonsterDoorCollisions();

            if (monster == null) return;
            if (monsterIsChasing) return;
        }

        monsterRoomTimer -= delta;

        if (monsterRoomTimer <= 0) {
            String newLocation;
            
            // Logic: If currently at the Hub...
            if (hubMap.equals(monsterLocation)) {
                // Move to a RANDOM side room (that isn't the hub)
                do {
                    newLocation = roomList.random();
                } while (newLocation.equals(hubMap));
                
                // Set timer for how long it stays roaming (e.g. 30s for Death)
                monsterRoomTimer = roamTime; 
            } else {
                // If in a side room, RETURN to Hub
                newLocation = hubMap;
                
                // Set timer for how long it stays at base (e.g. 20s for Death)
                monsterRoomTimer = baseTime; 
            }
            
            monsterLocation = newLocation;

            // Spawn monster if it moved into our current room
            if (monsterLocation.equals(currentMapName)) {
                spawnMonster();
            } else if (monster != null) {
                // Despawn monster if it moved away
                monsterPositions.put(currentMapName, new Vector2(monster.position.x, monster.position.y));
                monster.dispose();
                monster = null;
            }
        }
    }

    private void updateMonsterChasing() {
        if (monster == null) return;
        boolean canSee = false;
        if (monster.position.dst(player.position) < monster.detectionRange) {
            if (monster.canSeePlayer(player.position, walls)) canSee = true;
        }

        if (monster.isAttacking || canSee) {
            monsterIsChasing = true;
        } else {
            monsterIsChasing = false;
        }
    }

    private void checkMonsterDoorCollisions() {
        if (monster == null) return;
        if (monsterIsChasing) return;

        for (RectangleMapObject obj : doorMapObjects) {
            if (obj == null) continue;
            Rectangle r = obj.getRectangle();
            if (r == null) continue;
            if (monster.getBounds().overlaps(r)) {
                Object destObj = obj.getProperties().get("destinationMap");
                String dest = destObj == null ? null : destObj.toString();
                if (dest != null) {
                    monsterLocation = dest;
                    monsterPositions.put(currentMapName, new Vector2(monster.position.x, monster.position.y));
                    monster.dispose();
                    monster = null;
                    return;
                }
            }
        }
    }

    public void changeMap(String mapName, float targetX, float targetY) {
        this.nextSpawnX = targetX;
        this.nextSpawnY = targetY;
        changeMap(mapName);
    }

    public void changeMap(String mapName) {
    	
    	// --- FIX: CHECK FOR WIN CONDITION FIRST ---
        if (mapName.equalsIgnoreCase("WIN")) {
            game.setScreen(new WinScreen(game));
            return; // Stop here! Do not try to load a map.
        }
        // ------------------------------------------
        mapSwitchTimer = 1.0f;

        if (monster != null && currentMapName != null) {
            monsterPositions.put(currentMapName, new Vector2(monster.position.x, monster.position.y));
            monster.dispose();
            monster = null;
        }

        currentMapName = mapName;

        if (map != null) map.dispose();
        if (mapRenderer != null) mapRenderer.dispose();

        TmxMapLoader mapLoader = new TmxMapLoader();
        String fullPath = "Maps/" + mapName;
        try {
            map = mapLoader.load(fullPath);
        } catch (Exception e) {
            try {
                map = mapLoader.load(mapName);
            } catch (Exception ex) {
                Gdx.app.error("CRASH PREVENTED", "Could not load map: " + mapName + " -> " + ex.getMessage());
                return;
            }
        }
        mapRenderer = new OrthogonalTiledMapRenderer(map);

        // CLEAR ALL OBJECTS
        walls.clear(); spawnItems.clear(); doors.clear();
        doorMapObjects.clear(); doorObjs.clear();
        door3Triggers.clear(); kitchenTriggers.clear(); morgueTriggers.clear();
        isolationTriggers.clear(); treatmentTriggers.clear();
        nurseQTriggers.clear(); nurseOfficeTriggers.clear();
        medkits.clear(); keys.clear(); backpacks.clear();
        notes.clear();

        loadMapObjects();

        // Pass new arrays to Player
        player.setMedkits(medkits);
        player.setKeys(keys);
        player.setBackpacks(backpacks);
        player.setDoors(doorObjs);
        player.setWorldObjects(objectLayers);

        spawnPlayer();
        
        adminManager.setCheckpoint(currentMapName, player.position.x, player.position.y);

        // --- SPAWN CORRECT MONSTER TYPE ---
        if ("Asylum2.tmx".equals(currentMapName)) {
            spawnMonster(); // Ghost
        } 
        else if (deathRooms.contains(currentMapName, false)) {
            if (monsterLocation.equals(currentMapName)) {
                spawnMonster(); // Death
            }
        }
        else if (monsterLocation.equals(currentMapName)) {
            spawnMonster(); // Screamer
        }
    }

    private void loadMapObjects() {
        // ... (Standard loading code) ...
        // 1. Load Walls
        MapLayer wallLayer = map.getLayers().get("Wall");
        if (wallLayer == null) wallLayer = map.getLayers().get("Collision");
        if (wallLayer != null) {
            for (MapObject object : wallLayer.getObjects()) {
                if (object instanceof RectangleMapObject) walls.add(((RectangleMapObject) object).getRectangle());
            }
        }

        // 2. Load Backpacks
        if (!player.hasBackpack) {
            MapLayer backpackLayer = map.getLayers().get("Backpack");
            if (backpackLayer != null) {
                for (MapObject object : backpackLayer.getObjects()) {
                    if (object instanceof RectangleMapObject) {
                        Rectangle rect = ((RectangleMapObject) object).getRectangle();
                        try {
                            String id = "backpack";
                            if (!adminManager.collectedItems.contains(id)) { 
                                backpacks.add(new Backpack(rect.x, rect.y, rect.width, rect.height, id));
                            }
                        } catch (Exception e) { Gdx.app.error("MapManager","Failed to create Backpack: " + e.getMessage()); }
                    }
                }
            }
        }

        // 3. Load Notes
        MapLayer noteLayer = map.getLayers().get("Notes");
        if (noteLayer != null) {
            for (MapObject object : noteLayer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    Object noteIDObj = object.getProperties().get("AdminManager");
                    String noteID = noteIDObj == null ? null : noteIDObj.toString();
                    if (noteID != null && adminManager.collectedItems.contains(noteID)) continue; 

                    AdminManager.NoteData data = null;
                    if (noteID != null) data = adminManager.getNoteData(noteID);
                    if (data != null) {
                        Note n = new Note(rect.x, rect.y, rect.width, rect.height, noteID, data.content, data.answer, noteTexture);
                        notes.add(n);
                    }
                }
            }
        }
        
        // 4. Load Medkits
        MapLayer medkitLayer = map.getLayers().get("Medkit");
        if (medkitLayer != null) {
            for (MapObject object : medkitLayer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    String id = "medkit_" + rect.x; 
                    if (!adminManager.collectedItems.contains(id)) { 
                        medkits.add(new Medkit(rect.x, rect.y, rect.width, rect.height, id, "Medkit", 5, true, 20));
                    }
                }
            }
        }

        // 5. Load SpawnItems
        MapLayer spawnLayer = map.getLayers().get("SpawnItems");
        if (spawnLayer != null) {
            for (MapObject object : spawnLayer.getObjects()) {
                Object idObj = object.getProperties().get("id");
                Object typeObj = object.getProperties().get("type");
                Object keycodeObj = object.getProperties().get("keyCode");
                Object textureObj = object.getProperties().get("texture");

                String id = idObj == null ? null : idObj.toString();
                String type = typeObj == null ? null : typeObj.toString();
                String keycode = keycodeObj == null ? null : keycodeObj.toString();
                String texture = textureObj == null ? null : textureObj.toString();
                
                if (id == null) id = "unknown_" + object.getName(); 
                if (adminManager.collectedItems.contains(id)) continue;

                if (object instanceof RectangleMapObject) {
                    Rectangle rectangle = ((RectangleMapObject) object).getRectangle();
                    if ("medkit".equalsIgnoreCase(type)) {
                        medkits.add(new Medkit(rectangle.x, rectangle.y, rectangle.width, rectangle.height, id, "Medkit", 5, true, 15));
                    } else if ("key".equalsIgnoreCase(type)) {
                        if (keycode != null && texture != null) {
                            keys.add(new Key(rectangle.x, rectangle.y, rectangle.width, rectangle.height, id, "Key", 1, true, keycode, texture));
                        }
                    }
                    spawnItems.add(rectangle);
                }
            }
        }

        // 6. Load Door Layers
        loadLayer("Door3", door3Triggers);
        loadLayer("Doors", doors); 
        loadLayer("Kitchen", kitchenTriggers);
        loadLayer("Morgue", morgueTriggers);
        loadLayer("IsolationRoom", isolationTriggers);
        loadLayer("Treatment Room", treatmentTriggers);
        loadLayer("Nurse Quarters", nurseQTriggers);
        loadLayer("NurseOffice", nurseOfficeTriggers);
    }
    

    // FIND THE "loadLayer" method and replace it with this updated version:
    
    private void loadLayer(String layerName, Array<Rectangle> targetList) {
        MapLayer layer = map.getLayers().get(layerName);
        if (layer != null) {
            for (MapObject object : layer.getObjects()) {
                if (object instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) object).getRectangle();
                    targetList.add(rect);
                    doors.add(rect);
                    doorMapObjects.add((RectangleMapObject) object);
                    
                    Object passwordObj = object.getProperties().get("password");
                    String password = passwordObj == null ? null : passwordObj.toString();
                    
                    // --- UNIQUE ID FIX ---
                    // Combine MapName + ID to ensure uniqueness across different maps
                    Object rawId = object.getProperties().get("id");
                    String uniqueId = currentMapName + "#" + (rawId != null ? rawId.toString() : "-1");
                    
                    Object isLockedObj = object.getProperties().get("isLocked");
                    boolean isLocked = false;
                    if (isLockedObj instanceof Boolean) isLocked = (Boolean)isLockedObj;
                    
                    // Check if this specific map-door combo is unlocked
                    if (adminManager.unlockedDoors.contains(uniqueId)) {
                        isLocked = false;
                    }

                    doorObjs.add(new Door(rect.x, rect.y, rect.width, rect.height, uniqueId, password, isLocked));
                }
            }
        }
    }
    private void spawnPlayer() {
        if (nextSpawnX != -1 && nextSpawnY != -1) {
            player.position.set(nextSpawnX, nextSpawnY);
            nextSpawnX = -1;
            nextSpawnY = -1;
        }
        else {
            boolean spawnFound = false;
            MapLayer setupLayer = map.getLayers().get("Setup");
            if (setupLayer != null && setupLayer.getObjects().getCount() > 0) {
                MapObject spawnObj = setupLayer.getObjects().get(0);
                if (spawnObj instanceof RectangleMapObject) {
                    Rectangle rect = ((RectangleMapObject) spawnObj).getRectangle();
                    player.position.set(rect.x, rect.y);
                    spawnFound = true;
                }
            }
            if (!spawnFound) player.position.set(100, 100);
        }
        player.bounds.setPosition(player.position.x, player.position.y);
    }

    private void spawnMonster() {
        if ("Room1.tmx".equals(currentMapName)) {
            monster = null;
            return;
        }

        float x = 300, y = 300;

        if (monsterPositions.containsKey(currentMapName)) {
            Vector2 savedPos = monsterPositions.get(currentMapName);
            x = savedPos.x;
            y = savedPos.y;
        } else {
            // FIX: Explicit spawn coords for Asylum3.tmx to ensure it's in bounds
            if ("Asylum1.tmx".equals(currentMapName)) { x = 300; y = 300; }
            else if ("Asylum3.tmx".equals(currentMapName)) { x = 200; y = 200; } 
            else if ("deatt.tmx".equals(currentMapName)) { x = 300; y = 300; }
            else { x = 100; y = 100; }
        }

        if ("Asylum2.tmx".equals(currentMapName)) {
            monster = new Ghost(x, y);
        } 
        else if (deathRooms.contains(currentMapName, false)) {
            monster = new Death(x, y); 
        } 
        else {
            monster = new Screamer(x, y); 
        }

        if (monsterIsChasing) {
            float mx = player.position.x - 50;
            float my = player.position.y - 50;
            boolean insideWall = false;
            for (Rectangle w : walls) {
                if (w.contains(mx, my)) { insideWall = true; break; }
            }
            if (insideWall) {
                mx = player.position.x + 60;
                my = player.position.y + 60;
            }
            monster.position.set(mx, my);
        }
    }

    private void checkMapTransitions(boolean interactPressed) {
        if (currentMapName == null) return;
        if (mapSwitchTimer > 0) return;
        if (!interactPressed) return;

        Rectangle playerBounds = player.getBounds();

        for (RectangleMapObject obj : doorMapObjects) {
            if (playerBounds.overlaps(obj.getRectangle())) {

                Object destObj = obj.getProperties().get("destinationMap");
                String destMap = destObj == null ? null : destObj.toString();
                if (destMap == null) continue;

                // --- UNIQUE ID FIX ---
                Object rawId = obj.getProperties().get("id");
                String uniqueId = currentMapName + "#" + (rawId != null ? rawId.toString() : "-1");
                
                boolean isLocked = false;

                // 1. Check AdminManager with Unique ID
                if (adminManager.unlockedDoors.contains(uniqueId)) {
                    isLocked = false;
                } else {
                    // 2. Check Map Property
                    Object isLockedObj = obj.getProperties().get("isLocked");
                    if (isLockedObj instanceof Boolean) isLocked = (Boolean)isLockedObj;
                    else if (isLockedObj != null) {
                        try { isLocked = Boolean.parseBoolean(isLockedObj.toString()); } catch (Exception ignored) {}
                    }
                }

                Object passwordObj = obj.getProperties().get("password");
                String password = passwordObj == null ? null : passwordObj.toString();

                if (isLocked) {
                    if (password != null && player.keyCodes.contains(password)) {
                        sfx.playDoorOpen();
                        // Save using Unique ID
                        adminManager.unlockedDoors.add(uniqueId);
                    } else {
                        sfx.playDoorLockedAttempt();
                        player.notificationMessage = "Locked. I can not access the room yet.";
                        player.notificationTimer = 3.0f;
                        return;
                    }
                } else {
                    sfx.playDoorOpen();
                }

                Float exitX = null; 
                Float exitY = null;
                try {
                    Object exObj = obj.getProperties().get("exitPositionX");
                    Object eyObj = obj.getProperties().get("exitPositionY");
                    if (exObj instanceof Number) exitX = ((Number)exObj).floatValue();
                    else if (exObj != null) exitX = Float.parseFloat(exObj.toString());
                    if (eyObj instanceof Number) exitY = ((Number)eyObj).floatValue();
                    else if (eyObj != null) exitY = Float.parseFloat(eyObj.toString());
                } catch (Exception ignored) {}

                if (exitX != null && exitY != null) {
                    changeMap(destMap, exitX, exitY);
                } else {
                    changeMap(destMap);
                }
                return;
            }
        }
    }

    public void dispose() {
        if (map != null) map.dispose();
        if (mapRenderer != null) mapRenderer.dispose();
        if (monster != null) monster.dispose();
        for (Music track : ambienceTracks) {
            try { if (track != null) track.dispose(); } catch (Exception ignored) {}
        }
        if (sfx != null) sfx.dispose();
        try { if (noteTexture != null) noteTexture.dispose(); } catch (Exception ignored) {}
    }
}