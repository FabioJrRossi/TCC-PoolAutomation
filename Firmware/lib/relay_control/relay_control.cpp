/*
 * File:   relay_control.cpp
 * Author: Fabio Jr. Rossi.
 *
 * File with implementations of the relay control class
 */

#include "relay_control.h"

RelayControl::RelayControl(uint8_t pinFall, uint8_t pinFilter, uint8_t pinHydro, uint8_t pinHot) {
  relayPins[FALL]   = pinFall;
  relayPins[FILTER] = pinFilter;
  relayPins[HYDRO]  = pinHydro;
  relayPins[HOT]    = pinHot;
}

void RelayControl::begin() {
  for (int i = 0; i < NUM_RELAYS; ++i) {
    pinMode(relayPins[i], OUTPUT);
    digitalWrite(relayPins[i], HIGH);
    tasks[i].active = false;
  }
}

void RelayControl::update(bool relayFall, bool relayFilter, bool relayHydro, bool relayHot) {
  bool states[NUM_RELAYS] = { relayFall, relayFilter, relayHydro, relayHot };
  for (int i = 0; i < NUM_RELAYS; ++i) {
    applyRelayState(static_cast<RelayID>(i), states[i]);
  }
}

void RelayControl::applyRelayState(RelayID relay, bool state) {
  digitalWrite(relayPins[relay], state ? LOW : HIGH);
}

void RelayControl::scheduleRelay(RelayID relay, bool state, unsigned long delayMillis) {
  tasks[relay] = { relay, state, millis() + delayMillis, true };
}

void RelayControl::loopScheduler() {
  unsigned long now = millis();
  for (int i = 0; i < NUM_RELAYS; ++i) {
    if (tasks[i].active && (long)(now - tasks[i].triggerTime) >= 0) {
      applyRelayState(tasks[i].relay, tasks[i].targetState);
      tasks[i].active = false;
    }
  }
}

bool RelayControl::getState(RelayID relay) {
  if (relay >= NUM_RELAYS) return false; 
  return digitalRead(relayPins[relay]) == LOW;
}