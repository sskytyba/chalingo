package com.chalingo.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import io.modelcontextprotocol.spec.McpSchema.Tool;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

/** A real MCP client talks to the server over Streamable HTTP. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class McpServerTest {

    @LocalServerPort
    int port;

    McpSyncClient client;

    @BeforeEach
    void connect() {
        var transport = HttpClientStreamableHttpTransport.builder("http://127.0.0.1:" + port)
                .endpoint(McpServerConfig.ENDPOINT)
                .build();
        client = McpClient.sync(transport).build();
        client.initialize();
    }

    @AfterEach
    void close() {
        client.closeGracefully();
    }

    @Test
    void clientSeesExactlyOneToolPing() {
        var tools = client.listTools().tools();

        assertThat(tools).extracting(Tool::name).containsExactly("ping");
    }

    @Test
    void pingAnswersPong() {
        var result = client.callTool(new CallToolRequest("ping", Map.of()));

        assertThat(result.content()).containsExactly(new TextContent("pong"));
    }
}
