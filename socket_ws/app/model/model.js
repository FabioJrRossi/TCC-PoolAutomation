/*
 * File:   model.js
 * Author: Fabio Jr. Rossi.
 *
 * File with data model for the project without database.
 */

let controlSchema = {
  clientId: "Root",
  relayFall: false,
  relayFilter: false,
  relayHydro: false,
  relayHot: false,
  autoHeat: false,
  rgbColor: 0,
  rgbStrobe: false,
  sensorOne: 0,
  sensorTwo: 0,
};

module.exports = controlSchema;
