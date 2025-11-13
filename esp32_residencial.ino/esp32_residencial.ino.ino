#include <WiFi.h>
#include <WebServer.h>

const char* ssid = "NOME_DA_REDE";
const char* password = "SENHA_DA_REDE";

WebServer server(80);

#define Cozinha  5

bool lamp1State = false; // false = off, true = on

void setup() {
  Serial.begin(115200);
  pinMode(Cozinha, OUTPUT);
  digitalWrite(Cozinha, LOW);

  WiFi.begin(ssid, password);
  Serial.println("Conectando...");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }

  Serial.println();
  Serial.print("IP do ESP32: ");
  Serial.println(WiFi.localIP());

  server.on("/lamp1/on", []() {
    digitalWrite(Cozinha, HIGH);
    lamp1State = true;
    server.send(200, "application/json", "{\"state\":\"on\"}");
  });

  server.on("/lamp1/off", []() {
    digitalWrite(Cozinha, LOW);
    lamp1State = false;
    server.send(200, "application/json", "{\"state\":\"off\"}");
  });

  server.on("/lamp1/state", []() {
    String state = lamp1State ? "on" : "off";
    server.send(200, "application/json", "{\"state\":\"" + state + "\"}");
  });

  server.begin();
  Serial.println("Servidor iniciado");
}

void loop() {
  server.handleClient();
}
