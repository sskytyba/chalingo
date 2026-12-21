import assert from "node:assert/strict";
import type { AddressInfo } from "node:net";
import { after, before, test } from "node:test";
import { Client } from "@modelcontextprotocol/sdk/client/index.js";
import { StreamableHTTPClientTransport } from "@modelcontextprotocol/sdk/client/streamableHttp.js";
import { createHttpServer } from "../src/server.ts";

const server = createHttpServer();
const client = new Client({ name: "smoke-test", version: "0.0.1" });

before(async () => {
  await new Promise<void>((resolve) => server.listen(0, "127.0.0.1", resolve));
  const { port } = server.address() as AddressInfo;
  await client.connect(new StreamableHTTPClientTransport(new URL(`http://127.0.0.1:${port}/mcp`)));
});

after(async () => {
  await client.close();
  server.closeAllConnections();
  server.close();
});

test("client sees exactly one tool, ping", async () => {
  const { tools } = await client.listTools();

  assert.deepEqual(tools.map((tool) => tool.name), ["ping"]);
});

test("ping answers pong", async () => {
  const result = await client.callTool({ name: "ping" });

  assert.deepEqual(result.content, [{ type: "text", text: "pong" }]);
});
