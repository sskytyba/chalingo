import { createServer, type Server } from "node:http";
import { McpServer } from "@modelcontextprotocol/sdk/server/mcp.js";
import { StreamableHTTPServerTransport } from "@modelcontextprotocol/sdk/server/streamableHttp.js";

function createMcpServer(): McpServer {
  const server = new McpServer({ name: "chalingo", version: "0.0.1" });
  server.registerTool("ping", { description: "Checks that the server responds." }, () => ({
    content: [{ type: "text", text: "pong" }],
  }));
  return server;
}

/** MCP over Streamable HTTP at /mcp, stateless: core holds the game state. */
export function createHttpServer(): Server {
  return createServer(async (request, response) => {
    if (request.url !== "/mcp") {
      response.writeHead(404).end();
      return;
    }
    const mcp = createMcpServer();
    const transport = new StreamableHTTPServerTransport({ sessionIdGenerator: undefined });
    response.on("close", () => void mcp.close());
    try {
      await mcp.connect(transport);
      await transport.handleRequest(request, response);
    } catch (error) {
      console.error(error);
      if (!response.headersSent) response.writeHead(500);
      response.end();
    }
  });
}
