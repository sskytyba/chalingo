package com.chalingo.mcp;

import io.modelcontextprotocol.server.McpStatelessServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import io.modelcontextprotocol.spec.McpSchema.Tool;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Checks that the server responds; the first real tools replace it. */
@Configuration(proxyBeanMethods = false)
class PingTool {

    @Bean
    SyncToolSpecification ping() {
        var tool = Tool.builder("ping", Map.of("type", "object"))
                .description("Checks that the server responds.")
                .build();
        return new SyncToolSpecification(tool, (context, request) ->
                CallToolResult.builder(List.of(new TextContent("pong"))).build());
    }
}
