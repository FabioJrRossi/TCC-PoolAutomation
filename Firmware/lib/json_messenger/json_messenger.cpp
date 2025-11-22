/*
 * File:   json_messenger.cpp
 * Author: Fabio Jr. Rossi.
 *
 * File with implementations of the json_messenger class
 */

#include "json_messenger.h"

using namespace websockets;

JsonMessenger::JsonMessenger() {}

void JsonMessenger::setClient(WebsocketsClient* client) {
  _client = client;
}

void JsonMessenger::sendJson(const JsonDocument& doc) { 
  if (_client && _client->available()) {
    String output;
    serializeJson(doc, output);
    _client->send(output);
  }
}
