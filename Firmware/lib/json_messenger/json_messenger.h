/*
 * File:   json_messenger.h
 * Author: Fabio Jr. Rossi.
 *
 * Header file for manipulation of Json data.
 */

#ifndef JSON_MESSENGER_H
#define JSON_MESSENGER_H

#include <ArduinoJson.h>
#include <ArduinoWebsockets.h>

class JsonMessenger {
public:
  JsonMessenger();
  void setClient(websockets::WebsocketsClient* client);
  void sendJson(const JsonDocument& doc);

private:
  websockets::WebsocketsClient* _client = nullptr;
};

#endif  
