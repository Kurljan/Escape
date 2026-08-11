#include <WiFi.h>
#include <WiFiClientSecure.h>
#include <HTTPClient.h>
#include <Wire.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>


const char* ssid       = "ke";       
const char* password   = "12345678";   
String botToken        = "8553011496:AAGO49bequ44aygYdxOxJQ3FL_phGde1C2c"; 
String chatID          = "7572554736";   

const int sensorPin = 34; 
int dryThreshold = 3000;  
// Timer Settings
unsigned long periodicInterval = 1800000; // 30 Minutes
unsigned long lastPeriodicTime = 0;


#define SCREEN_WIDTH 128
#define SCREEN_HEIGHT 64
Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, -1);

void setup() {
  Serial.begin(115200);
  delay(1000);

  Serial.println("\n--- SYSTEM STARTING ---");

  // 1. Start Screen
  if(!display.begin(SSD1306_SWITCHCAPVCC, 0x3C)) { 
    Serial.println(F("ERROR: SSD1306 allocation failed. Check wiring!"));
    for(;;); 
  }
  display.clearDisplay();
  display.setTextSize(1);
  display.setTextColor(WHITE);
  display.setCursor(0, 10);
  display.println("Booting up...");
  display.display();
  Serial.println("OLED Screen initialized.");

  // 2. Connect to Wi-Fi
  Serial.print("Connecting to Wi-Fi: ");
  Serial.println(ssid);
  WiFi.begin(ssid, password);
  
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  
  Serial.println("\nWiFi Connected!");
  Serial.print("IP Address: ");
  Serial.println(WiFi.localIP());
  
  // Update Screen: Online
  display.clearDisplay();
  display.setCursor(0, 10);
  display.println("WiFi Connected!");
  display.println(WiFi.localIP());
  display.display();
  
  // 3. Read Sensor for First Time
  int startupMoisture = analogRead(sensorPin);
  Serial.print("Initial Sensor Reading: ");
  Serial.println(startupMoisture);
  
  // Determine status string
  String plantStatus = (startupMoisture > dryThreshold) ? "DRY (Needs Water)" : "HAPPY (Moist)";
  
  // 4. Send Detailed Startup Message
  String startupMsg = "🌱 SYSTEM ONLINE!\n\nStatus: " + plantStatus + "\nMoisture: " + String(startupMoisture);
  Serial.println("Sending startup Telegram message...");
  sendTelegramMessage(startupMsg);
  
  Serial.println("Startup complete. Entering main loop...");
  delay(2000); 
}

void loop() {
  int sensorValue = analogRead(sensorPin);
  unsigned long currentTime = millis();

  Serial.print("Sensor Read: ");
  Serial.print(sensorValue);

  // --- UPDATE SCREEN ---
  updateScreen(sensorValue);

  // --- LOGIC: DRY ALERT ---
  if (sensorValue > dryThreshold) {
    Serial.println(" -> STATUS: DRY! Sending Alert...");
    
    // If dry, update screen to show WARNING
    display.clearDisplay();
    display.setTextSize(2); // Big text
    display.setCursor(10, 10);
    display.println("WATER ME!");
    display.setTextSize(1);
    display.setCursor(10, 40);
    display.print("Level: "); display.println(sensorValue);
    display.display();
    
    // Send Telegram
    String alertMsg = "⚠️ ALERT: Plant needs water!\nLevel: " + String(sensorValue);
    sendTelegramMessage(alertMsg);

    Serial.println("Alert sent. Cooling down for 2 minutes...");
    // Wait 2 minutes (Safety Loop)
    for(int i = 0; i < 120; i++) {
      delay(1000); 
    }
    
  // --- LOGIC: NORMAL ---
  } else {
    Serial.println(" -> STATUS: Happy.");
    
    // Check Periodic Update
    if (currentTime - lastPeriodicTime > periodicInterval) {
       Serial.println("Sending periodic update...");
       String statusMsg = "✅ Periodic Update:\nPlant is happy.\nLevel: " + String(sensorValue);
       sendTelegramMessage(statusMsg);
       lastPeriodicTime = currentTime;
    }
    delay(5000); 
  }
}

// Helper to draw the main screen
void updateScreen(int moisture) {
  display.clearDisplay();
  display.setTextSize(1);
  display.setCursor(0, 0);
  display.println("Plant Monitor");
  
  display.drawLine(0, 10, 128, 10, WHITE); // Draw a line
  
  display.setCursor(0, 20);
  display.print("Moisture: ");
  display.println(moisture);
  
  display.setCursor(0, 40);
  display.print("Status: ");
  if(moisture > dryThreshold) {
    display.println("DRY");
  } else {
    display.println("HAPPY");
  }
  
  display.display();
}


String urlEncode(const String& str) {
  String encoded = "";
  char c;
  char buf[4];
  for (size_t i = 0; i < str.length(); i++) {
    c = str[i];
    if ( (c >= '0' && c <= '9') ||
         (c >= 'A' && c <= 'Z') ||
         (c >= 'a' && c <= 'z') ||
         c == '-' || c == '_' || c == '.' || c == '~' ) {
      encoded += c;
    } else {
      sprintf(buf, "%%%02X", (uint8_t)c);
      encoded += buf;
    }
  }
  return encoded;
}

void sendTelegramMessage(String message) {
  if (WiFi.status() == WL_CONNECTED) {
    WiFiClientSecure client;
    client.setInsecure(); 

    HTTPClient https;
    String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";
    
    // Added Serial print to confirm we are trying to send
    // Serial.println("Connecting to Telegram API...");
    
    if (https.begin(client, url)) {
      https.addHeader("Content-Type", "application/x-www-form-urlencoded");
      String postData = "chat_id=" + urlEncode(chatID) + "&text=" + urlEncode(message);
      
      int httpCode = https.POST(postData);
      
      if(httpCode > 0) {
        Serial.print("Message sent! HTTP Code: ");
        Serial.println(httpCode);
      } else {
        Serial.print("Error sending message. HTTP Code: ");
        Serial.println(httpCode);
      }
      
      https.end();
    } else {
      Serial.println("HTTPS begin failed");
    }
  } else {
    Serial.println("Error: No WiFi connection.");
  }
}