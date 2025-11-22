/*
 * File:   server.js
 * Author: Fabio Jr. Rossi.
 *
 * Main file of the project.
 */
const express = require("express");
const { Server } = require("ws");
const http = require("http");
const boardController = require("./app/controller/controller");

const port = process.env.PORT || 1988;

const app = express();
const server = http.createServer(app);
const wss = new Server({ server });

// --- Rotas ---
app.get("/health-check", (req, res) => res.status(200).send("OK"));
app.get("/", (req, res) => res.status(200).send("Server is running"));

function heartbeat() {
  this.isAlive = true;
}

// --- Websocket ---
const broadcastData = () => {
  const dataStr = JSON.stringify(boardController.findAll());
  wss.clients.forEach((client) => {
    if (client.readyState === 1) {
      client.send(dataStr);
    }
  });
};

wss.on("connection", (ws) => {
  console.log("Client connected");

  ws.isAlive = true;
  ws.on("pong", heartbeat);

  ws.send(JSON.stringify(boardController.findAll()));

  ws.on("message", function message(data) {
    console.log("msg received: %s", data);
    boardController.convertJson(data);
    broadcastData();
  });

  ws.on("close", () => console.log("Client disconnected"));
  ws.on("error", (e) => console.error("WS Error:", e));
});

const interval = setInterval(function ping() {
  wss.clients.forEach(function each(ws) {
    if (ws.isAlive === false) return ws.terminate();
    ws.isAlive = false;
    ws.ping();
  });
}, 30000);

wss.on("close", function close() {
  clearInterval(interval);
});

if (require.main === module) {
  server.listen(port, () => {
    console.log(`Listening on ${port}`);
  });
}

module.exports = app;
