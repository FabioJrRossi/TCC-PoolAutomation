/*
 * File:   sb70_sensor.h
 * Author: Fabio Jr. Rossi.
 *
 * Header file for sb70 sensor
 * 
 */

#ifndef SB70SENSOR_H
#define SB70SENSOR_H

#include <Arduino.h>
#include "Timer.h"

class SB70Sensor {
public:
  SB70Sensor(uint8_t selectPin, uint8_t analogPin, float vcc = 3.3, int fixedResistor = 10000);
  void begin(unsigned long intervalMs = 5000);
  void update();
  float getSensorOne() const;
  float getSensorTwo() const;

private:
  uint8_t _selectPin;
  uint8_t _analogPin;
  float _vcc;
  int _fixedResistor;

  float _sensorOne = 30;//-273.15;
  float _sensorTwo = 28;//-273.15;

  float _readAnalog();
  float _convertResistanceToTemperature(float resistance);
  float _readTemperature(bool sensorSelect);

  // Steinhart-Hart coefficients for NTC 10k
  const float A = 1.129148e-3;
  const float B = 2.34125e-4;
  const float C = 8.76741e-8;

  Timer _timer;
};

#endif
