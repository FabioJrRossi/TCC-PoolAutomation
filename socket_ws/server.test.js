/*
 * File:   server.js
 * Author: Fabio Jr. Rossi.
 *
 * Jest tests.
 */
const request = require("supertest");
const app = require("./server");

describe("Testes da API", () => {
  it('Deve retornar 200 e "OK" na rota /health-check', async () => {
    const response = await request(app).get("/health-check");
    expect(response.statusCode).toBe(200);
    expect(response.text).toBe("OK");
  });

  it("Deve retornar 200 na rota raiz /", async () => {
    const response = await request(app).get("/");
    expect(response.statusCode).toBe(200);
    expect(response.text).toBe("Server is running");
  });
});
