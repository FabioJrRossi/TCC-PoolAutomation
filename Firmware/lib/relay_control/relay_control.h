/*
 * File:   relay_control.h
 * Author: Fabio Jr. Rossi.
 *
 * Header file of the relay control class
 */

#ifndef RELAY_CONTROL_H
#define RELAY_CONTROL_H

#include <Arduino.h>

enum RelayID { FALL = 0, FILTER, HYDRO, HOT, NUM_RELAYS };

class RelayControl {
public:
  RelayControl(uint8_t pinFall, uint8_t pinFilter, uint8_t pinHydro, uint8_t pinHot);
  
  void begin();
  void update(bool relayFall, bool relayFilter, bool relayHydro, bool relayHot);
  void scheduleRelay(RelayID relay, bool state, unsigned long delayMillis);
  void loopScheduler();
  bool getState(RelayID relay);

private:
  struct RelayTask {
    RelayID relay;
    bool targetState;
    unsigned long triggerTime;
    bool active;
  };

  RelayTask tasks[NUM_RELAYS];
  
  uint8_t relayPins[NUM_RELAYS]; 
  
  void applyRelayState(RelayID relay, bool state);
};

#endif