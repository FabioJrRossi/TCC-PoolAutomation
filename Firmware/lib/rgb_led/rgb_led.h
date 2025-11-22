/*
 * File:   rgb_led.h
 * Author: Fabio Jr. Rossi.
 *
 * Header file for implementations of the rgb_led class
 */

 #ifndef RGB_LED_H
#define RGB_LED_H

#include <Arduino.h>
#include "Timer.h"

class RGBLed {
public:
  RGBLed(int pinR, int pinG, int pinB);
  void strobeEffect(bool enable);
  void changeColor(int color);
  void update(); 
  int getCurrentColor();
  bool isStrobeActive() const;
  bool isLoopActive() const; 

private:
  int _pinR, _pinG, _pinB;
  int _currentColor;
  bool _strobeActive;
  bool _colorLoopActive;
  
  Timer _loopTimer;
  Timer _strobeTimer;

  void _applyColor(int color);
  void _turnOff();
};

#endif