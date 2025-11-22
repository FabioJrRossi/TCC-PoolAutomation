/*
 * File:   rgb_led.cpp
 * Author: Fabio Jr. Rossi.
 *
 * File with implementations of the rgb_led class
 */

#include "rgb_led.h"

const int LOOP_SPEED_MS = 5000;
const int STROBE_SPEED_MS = 1000;

RGBLed::RGBLed(int pinR, int pinG, int pinB)
  : _pinR(pinR), _pinG(pinG), _pinB(pinB), 
    _currentColor(0), _strobeActive(false), _colorLoopActive(false), 
    _loopTimer(LOOP_SPEED_MS), _strobeTimer(STROBE_SPEED_MS) {
  pinMode(_pinR, OUTPUT);
  pinMode(_pinG, OUTPUT);
  pinMode(_pinB, OUTPUT);
  _turnOff();
}

void RGBLed::changeColor(int color) {
  if (color == 1) {
    if (!_colorLoopActive) {
        _colorLoopActive = true;
        _loopTimer.reset();
    }
  } else {
    _colorLoopActive = false;
    _currentColor = color;
    if (!_strobeActive) {
      _applyColor(_currentColor);
    }
  }
}

void RGBLed::strobeEffect(bool enable) {
  if (enable && !_strobeActive) {
      _strobeTimer.reset();
  }
  
  _strobeActive = enable;
  
  if (!enable) {
    _applyColor(_currentColor);
  }
}

void RGBLed::update() {
  if (_colorLoopActive && _loopTimer.isReady()) {
    _currentColor++;
    if (_currentColor > 7) _currentColor = 2;
    _loopTimer.reset();
    if (!_strobeActive) _applyColor(_currentColor);
  }

  if (_strobeActive && _strobeTimer.isReady()) {
    static bool on = false;
    if (on) _applyColor(_currentColor);
    else _turnOff();
    on = !on;
    _strobeTimer.reset();
  }
}

int RGBLed::getCurrentColor() {
  return _currentColor;
}

bool RGBLed::isStrobeActive() const {
  return _strobeActive;
}

bool RGBLed::isLoopActive() const {
  return _colorLoopActive;
}

void RGBLed::_turnOff() {
  analogWrite(_pinR, 0); analogWrite(_pinG, 0); analogWrite(_pinB, 0);
}

void RGBLed::_applyColor(int color) {
  switch (color) {
    case 2: _turnOff(); analogWrite(_pinR, 255); break;
    case 3: _turnOff(); analogWrite(_pinG, 255); break;
    case 4: _turnOff(); analogWrite(_pinB, 255); break;
    case 5: _turnOff(); analogWrite(_pinG, 255); analogWrite(_pinB, 150); break;
    case 6: _turnOff(); analogWrite(_pinR, 255); analogWrite(_pinG, 150); break;
    case 7: _turnOff(); analogWrite(_pinR, 150); analogWrite(_pinB, 255); break;
    default: _turnOff(); break;
  }
}