import assert from "node:assert/strict";
import { createServer } from "node:http";
import type { AddressInfo } from "node:net";
import { after, before, test } from "node:test";
import next from "next";

// Tests the production build, so `pnpm test` runs `next build` first.
const app = next({ dev: false, dir: new URL("..", import.meta.url).pathname });
const server = createServer((request, response) => app.getRequestHandler()(request, response));

before(async () => {
  await app.prepare();
  await new Promise<void>((resolve) => server.listen(0, "127.0.0.1", resolve));
});

after(async () => {
  server.closeAllConnections();
  server.close();
  await app.close();
});

test("home page returns 200", async () => {
  const { port } = server.address() as AddressInfo;
  const response = await fetch(`http://127.0.0.1:${port}/`);

  assert.equal(response.status, 200);
  assert.match(await response.text(), /Chalingo/);
});
