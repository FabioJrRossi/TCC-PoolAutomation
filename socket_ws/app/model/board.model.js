/*
 * File:   board.model.js
 * Author: Fabio Jr. Rossi.
 *
 * File with data model for the project prepared with mongoose for mongodb.
 * It is not currently in use.
 */

// Import mongoose library.
const mongoose = require("mongoose");

// Creating model to database.
const BoardSchema = mongoose.Schema({
  clientId: String,
  relayFall: Boolean,
  relayFilter: Boolean,
  relayHydro: Boolean,
  relayHot: Boolean,
  rgbColor: Number,
  rgbStrobe: Boolean,
  sensorOne: Number,
  sensorTwo: Number,
});

// Exporting model.
module.exports = mongoose.model("BoardApp", BoardSchema);
