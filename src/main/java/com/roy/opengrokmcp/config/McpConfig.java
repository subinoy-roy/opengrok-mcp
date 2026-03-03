package com.roy.opengrokmcp.config;

import com.roy.opengrokmcp.tools.OpenGrokMcpTools;
import java.util.List;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpConfig {
    @Bean
    public List<ToolCallback> openGrokTools(OpenGrokMcpTools tools) {
        return List.of(ToolCallbacks.from(tools));
    }
}
