#include "sb70_sensor.h"
#include <math.h>

SB70Sensor::SB70Sensor(uint8_t selectPin, uint8_t analogPin, float vcc, int fixedResistor)
  : _selectPin(selectPin), _analogPin(analogPin), _vcc(vcc), _fixedResistor(fixedResistor), _timer(2000) {
  pinMode(_selectPin, OUTPUT);
}

void SB70Sensor::begin(unsigned long intervalMs) {
  _timer.setInterval(intervalMs);
}

void SB70Sensor::update() {
  if (_timer.isReady()) {
    _sensorOne = _readTemperature(false);
    _sensorTwo = _readTemperature(true);
    _timer.reset();
  }
}

float SB70Sensor::getSensorOne() const {
  return _sensorOne;
}

float SB70Sensor::getSensorTwo() const {
  return _sensorTwo;
}

float SB70Sensor::_readAnalog() {
  return analogRead(_analogPin);
}

float SB70Sensor::_convertResistanceToTemperature(float resistance) {
  if (resistance <= 0) return -273.15; 
  float lnR = log(resistance);
  float tempK = 1.0 / (A + B * lnR + C * lnR * lnR * lnR);
  return tempK - 273.15;
}

float SB70Sensor::_readTemperature(bool sensorSelect) {
  digitalWrite(_selectPin, sensorSelect);
  
  delay(15); 

  float rawSum = 0;
  int samples = 5;
  for (int i = 0; i < samples; i++) {
    rawSum += _readAnalog();
    delay(2); 
  }
  
  float analogValue = rawSum / samples;
  float voltage = (analogValue / 1023.0) * _vcc;

  if (voltage <= 0.0 || voltage >= _vcc) return 0.0;

  float resistance = (voltage * _fixedResistor) / (_vcc - voltage);
  return _convertResistanceToTemperature(resistance);
}