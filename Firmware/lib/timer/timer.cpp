/*
 * File:   timer.h
 * Author: Fabio Jr. Rossi.
 *
 * Implementation of the timer
 * 
 */

#include "Timer.h"

Timer::Timer(unsigned long interval) : _interval(interval), _lastTime(millis()) {}

void Timer::setInterval(unsigned long interval) {
  _interval = interval;
}

bool Timer::isReady() {
  unsigned long current = millis();
  if (current - _lastTime >= _interval) {
    _lastTime = current;
    return true;
  }
  return false;
}

void Timer::reset() {
  _lastTime = millis();
}

unsigned long Timer::elapsed() {
  return millis() - _lastTime;
}
