import { createHttpServer } from "./server.ts";

const port = 3001;

// This machine only: there is no authorization yet.
createHttpServer().listen(port, "127.0.0.1", () => {
  console.log(`MCP: http://localhost:${port}/mcp`);
});
