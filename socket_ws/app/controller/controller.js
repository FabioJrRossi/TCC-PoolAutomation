/*
 * File:   controller.js
 * Author: Fabio Jr. Rossi.
 *
 * File with controller for the project.
 */
const boardModel = require("../model/model.js");

module.exports = {
  findAll: () => {
    return boardModel;
  },
  convertJson: (data) => {
    try {
      const json = JSON.parse(data);
      for (let key in json) {
        if (Object.prototype.hasOwnProperty.call(boardModel, key)) {
          boardModel[key] = json[key];
        }
      }
    } catch (e) {
      console.error("Invalid JSON:", e.message);
    }
  },
};
