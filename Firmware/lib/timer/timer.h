/*
 * File:   timer.h
 * Author: Fabio Jr. Rossi.
 *
 * Header file for timer
 * 
 */

#ifndef TIMER_H
#define TIMER_H

#include <Arduino.h>

class Timer {
public:
  Timer(unsigned long interval = 1000);  

  void setInterval(unsigned long interval);
  bool isReady();                        
  void reset();                         
  unsigned long elapsed();             

private:
  unsigned long _interval;
  unsigned long _lastTime;
};

#endif
