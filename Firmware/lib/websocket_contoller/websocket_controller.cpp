/*
 * File:   websocket_controller.cpp
 * Author: Fabio Jr. Rossi.
 *
 * File core of the system, manipulate the application logic
 * Provide the connection to the cloud and the local server
 * Send the data to the cloud or to the local server
 * Manage the relay control, led control and sensor
 */

#include "websocket_controller.h"
#include <ArduinoJson.h>

WebSocketController::WebSocketController(const char* ssid, const char* password, uint8_t cloudStatusPin, RelayControl* relayControl, RGBLed* rgbLed, SB70Sensor* sb70sensor)
  : _ssid(ssid), 
    _password(password), 
    _cloudStatusPin(cloudStatusPin), 
    _clientCloud(),  
    _relayControl(relayControl), 
    _rgbLed(rgbLed), 
    _sensor(sb70sensor), 
    _jsonMessenger(),
    _sendTimer(5000),
    _autoHeatTimer(2000) 
    {}

void WebSocketController::begin() {
    pinMode(_cloudStatusPin, INPUT_PULLUP);
    
    WiFi.begin(_ssid, _password);
    Serial.print("Connecting");
    while (WiFi.status() != WL_CONNECTED) {
        delay(500);
        Serial.print(".");
    }
    Serial.println("\nWiFi Connected!");
    Serial.print("IP: "); Serial.println(WiFi.localIP());

    if (digitalRead(_cloudStatusPin) == LOW) {
        _isClientMode = true;
        Serial.println("MODO: NUVEM");
        if (_clientCloud.connect("wss://websocket-server-tcc.onrender.com")) { 
            Serial.println("Conectado a Nuvem!");
            _jsonMessenger.setClient(&_clientCloud);
            _clientCloud.onMessage([this](WebsocketsMessage msg) { this->onCloudMessage(msg); });
            _clientCloud.onEvent([this](WebsocketsEvent e, String d) { this->onCloudEvent(e, d); });
        }
    } else {
        _isClientMode = false;
        Serial.println("MODO: LOCAL (Links2004)");
        _serverLocal.begin();
        _serverLocal.onEvent([this](uint8_t num, WStype_t type, uint8_t * payload, size_t length) {
            this->onLocalEvent(num, type, payload, length);
        });
    }

    _sendTimer.reset();
    _autoHeatTimer.reset();
}

void WebSocketController::handleAutoHeat() {
    if (!_autoHeatTimer.isReady()) return;
    _autoHeatTimer.reset();

    if (!_autoHeatEnabled) return;

    double tPiscina = _sensor->getSensorOne();
    double tColetor = _sensor->getSensorTwo();

    Serial.print("[Auto] P:"); Serial.print(tPiscina);
    Serial.print(" S:"); Serial.print(tColetor);

    if (tPiscina <= 0 || tColetor <= 0) { Serial.println(" (Err)"); return; }

    double diferenca = tColetor - tPiscina;
    Serial.print(" D:"); Serial.println(diferenca);

    bool bombaLigada = _relayControl->getState(HOT);
    bool mudou = false;

    if (!bombaLigada && diferenca >= 4.0) {
        Serial.println(">>> LIGA BOMBA");
        _relayControl->update(_relayControl->getState(FALL), _relayControl->getState(FILTER), _relayControl->getState(HYDRO), true);
        mudou = true;
    } 
    else if (bombaLigada && diferenca <= 2.0) {
        Serial.println(">>> DESLIGA BOMBA");
        _relayControl->update(_relayControl->getState(FALL), _relayControl->getState(FILTER), _relayControl->getState(HYDRO), false);
        mudou = true;
    }

    if (mudou) sendStatusUpdate();
}

void WebSocketController::loop() {
    if (_sensor) _sensor->update();
    if (_rgbLed) _rgbLed->update();
    
    handleAutoHeat();

    if (_isClientMode) {
        if (_clientCloud.available()) {
            _clientCloud.poll();
        } else {
            if (WiFi.status() == WL_CONNECTED && _sendTimer.isReady()) {
                Serial.println("Reconectando Nuvem...");
                if (_clientCloud.connect("wss://websocket-server-tcc.onrender.com")) {
                    Serial.println("Reconectado!");
                    _jsonMessenger.setClient(&_clientCloud);
                    _clientCloud.onMessage([this](WebsocketsMessage msg) { this->onCloudMessage(msg); });
                    _clientCloud.onEvent([this](WebsocketsEvent e, String d) { this->onCloudEvent(e, d); });
                }
                _sendTimer.reset();
            }
        }
    } else {
        _serverLocal.loop();
    }


    if (_sendTimer.isReady()) {
        sendStatusUpdate();
        _sendTimer.reset();
    }
}

void WebSocketController::onCloudMessage(WebsocketsMessage msg) {
    processJsonMessage(msg.data());
}

void WebSocketController::onCloudEvent(WebsocketsEvent e, String d) {
    if (e == WebsocketsEvent::ConnectionClosed) {
        Serial.println("Nuvem desconectada.");
        _jsonMessenger.setClient(nullptr);
    }
}

void WebSocketController::onLocalEvent(uint8_t num, WStype_t type, uint8_t * payload, size_t length) {
    switch(type) {
        case WStype_DISCONNECTED:
            Serial.printf("[%u] Saiu\n", num);
            break;
        case WStype_CONNECTED:
            {
                IPAddress ip = _serverLocal.remoteIP(num);
                Serial.printf("[%u] Conectou: %d.%d.%d.%d\n", num, ip[0], ip[1], ip[2], ip[3]);
                sendStatusUpdate(); 
            }
            break;
        case WStype_TEXT:
            processJsonMessage(String((char *)payload));
            break;
        case WStype_BIN:
        case WStype_ERROR:
        case WStype_FRAGMENT_TEXT_START:
        case WStype_FRAGMENT_BIN_START:
        case WStype_FRAGMENT:
        case WStype_FRAGMENT_FIN:
        case WStype_PING:
        case WStype_PONG:
            break; 
    }
}

void WebSocketController::processJsonMessage(const String& json) {
    JsonDocument doc;
    DeserializationError error = deserializeJson(doc, json);
    if (error) return;

    if (doc["autoHeat"].is<bool>()) {
        _autoHeatEnabled = doc["autoHeat"].as<bool>();
        Serial.print("Cmd AutoHeat: "); Serial.println(_autoHeatEnabled);
    }

    bool nFall = doc["relayFall"].is<bool>() ? doc["relayFall"].as<bool>() : _relayControl->getState(FALL);
    bool nFilter = doc["relayFilter"].is<bool>() ? doc["relayFilter"].as<bool>() : _relayControl->getState(FILTER);
    bool nHydro = doc["relayHydro"].is<bool>() ? doc["relayHydro"].as<bool>() : _relayControl->getState(HYDRO);
    
    bool nHot = _relayControl->getState(HOT);
    if (!_autoHeatEnabled && doc["relayHot"].is<bool>()) {
        nHot = doc["relayHot"].as<bool>();
    }

    _relayControl->update(nFall, nFilter, nHydro, nHot);

    if (doc["rgbColor"].is<int>()) _rgbLed->changeColor(doc["rgbColor"].as<int>());
    if (doc["rgbStrobe"].is<bool>()) _rgbLed->strobeEffect(doc["rgbStrobe"].as<bool>());
    
    if (!_isClientMode) {
        sendStatusUpdate();
    }
}

void WebSocketController::sendStatusUpdate() {
    JsonDocument doc;
    doc["relayFall"] = (bool)_relayControl->getState(FALL);
    doc["relayFilter"] = (bool)_relayControl->getState(FILTER);
    doc["relayHydro"] = (bool)_relayControl->getState(HYDRO);
    doc["relayHot"] = (bool)_relayControl->getState(HOT);
    
    if (_rgbLed->isLoopActive()) doc["rgbColor"] = 1; 
    else doc["rgbColor"] = _rgbLed->getCurrentColor();
    
    doc["rgbStrobe"] = (bool)_rgbLed->isStrobeActive();
    doc["sensorOne"] = (double)_sensor->getSensorOne();
    doc["sensorTwo"] = (double)_sensor->getSensorTwo();
    doc["autoHeat"] = _autoHeatEnabled;
    
    String output;
    serializeJson(doc, output);

    if (_isClientMode) {
        if(_clientCloud.available()) _clientCloud.send(output);
    } else {
        _serverLocal.broadcastTXT(output);
    }
}