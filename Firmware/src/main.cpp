/*
 * File:   main.cpp
 * Author: Fabio Jr. Rossi.
 *
 * Main file of the firmware project.
 * 
 * This file call the user libraries and configure the instances.
 * Configure the wi-fi network.
 * Listen the websocket requests.
 */
#include <esp8266wifi.h>

/*** My libraries ***/
#include "../lib/websocket_contoller/websocket_controller.h"
#include "../lib/json_messenger/json_messenger.h"
#include "../lib/relay_control/relay_control.h"
#include "../lib/sb70_sensor/sb70_sensor.h"
#include "../lib/rgb_led/rgb_led.h"
#include "../lib/timer/timer.h"

/*** Network settings ***/
IPAddress localIP(192, 168, 0, 199); // Fixed local IP
IPAddress gateway(192, 168, 0, 1);   // IP of your router (gateway)
IPAddress subnet(255, 255, 255, 0);  // Sub-rede mask
IPAddress primaryDns(8, 8, 8, 8);    // DNS server 1 (google)
IPAddress secondaryDns(8, 8, 4, 4);  // DNS server 2 (google)

/*** Wi-Fi settings ***/
const char *ssid =  "Nadir";
const char *password = "maisomenos";   
int currentColor = 2;

/*** Instances ***/
RGBLed ledRGB(D3, D7, D8); 
Timer timerLed(5000);
RelayControl relayControl(D6, D5, D2, D1);
SB70Sensor sensor(D4, A0); 
WebSocketController controller(ssid, password, D0, &relayControl, &ledRGB, &sensor);

void setup() {
  Serial.begin(115200);
  delay(2000);
  WiFi.config(localIP, gateway, subnet, primaryDns, secondaryDns);
  
  analogWrite(D3, 255);
  delay(1000);
  analogWrite(D3, 0);

  analogWrite(D7, 255);
  delay(1000);
  analogWrite(D7, 0);

  analogWrite(D8, 255);
  delay(1000);
  analogWrite(D8, 0);

  relayControl.begin();
  controller.begin();
  delay(2000);
}

void loop() {
  controller.loop();
}
