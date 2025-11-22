/*
 * File:   websocket_controller.h
 * Author: Fabio Jr. Rossi.
 *
 * Header file for websocket controller
 * 
 */

#ifndef WEBSOCKET_CONTROLLER_H
#define WEBSOCKET_CONTROLLER_H

#include <Arduino.h>
#include <ESP8266WiFi.h>
#include <ArduinoWebsockets.h> 
#include <WebSocketsServer.h>   

#include "relay_control.h"
#include "json_messenger.h"
#include "sb70_sensor.h"
#include "rgb_led.h"
#include "timer.h"

using namespace websockets;

class WebSocketController {
public:
    WebSocketController(const char* ssid, const char* password, uint8_t cloudStatusPin, RelayControl* relayControl, RGBLed* rgbLed, SB70Sensor* sb70sensor);
    
    void begin();
    void loop(); 

private:
    void handleAutoHeat();
    void processJsonMessage(const String& json);
    void sendStatusUpdate();
    
    void onCloudMessage(WebsocketsMessage msg);
    void onCloudEvent(WebsocketsEvent e, String d);

    void onLocalEvent(uint8_t num, WStype_t type, uint8_t * payload, size_t length);

    const char* _ssid;
    const char* _password;
    uint8_t _cloudStatusPin;
    bool _isClientMode = false;
    bool _autoHeatEnabled = true;

    WebsocketsClient _clientCloud;       
    WebSocketsServer _serverLocal = WebSocketsServer(80); 

    RelayControl* _relayControl;
    RGBLed* _rgbLed;
    SB70Sensor* _sensor;
    
    JsonMessenger _jsonMessenger; 

    Timer _sendTimer;
    Timer _autoHeatTimer;
};

#endif