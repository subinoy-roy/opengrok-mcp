package com.roy.opengrokmcp.tools;

import java.net.URI;
import java.net.URISyntaxException;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class OpenGrokMcpTools {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(OpenGrokMcpTools.class);

    @Value("${opengrok.base-url}")
    private String baseUrl;

    private final RestClient restClient = RestClient.create();

    @Tool(description = "Search OpenGrok for code, symbols, or file names")
    public String searchCode(
            @ToolParam(description = "Search query") String query,
            @ToolParam(description = "Project/repo to search (optional)") String project,
            @ToolParam(description = "Search type: full, def, symbol, file, path") String type)
            throws URISyntaxException {

        logger.info("Searching OpenGrok for: {} in {} Search Type: {} ",
                query, (project != null) ? project : "all projects", (type != null) ? type : "full");

        String searchType = (type == null) ? "full" : type;
        UriComponentsBuilder uri = UriComponentsBuilder
                .fromUri(new URI(baseUrl + "/api/v1/search"))
                .queryParam(searchType, query);

        if (project != null && !project.isBlank()) {
            uri.queryParam("project", project);
        }

        String response = restClient.get()
                .uri(uri.toUriString())
                .retrieve()
                .body(String.class);

        logger.info("Search results: {}", response);

        return response;
    }

    @Tool(description = "Retrieve file contents from OpenGrok")
    public String getFile(
            @ToolParam(description = "File path within the project") String path,
            @ToolParam(description = "Project name") String project) {

        String url = baseUrl + "/api/v1/file/content"
                + "?path=" + path + "&project=" + project;

        logger.info("Retrieving file contents from: {} Path: {} ", project, url);

        String response = restClient.get()
                .uri(url)
                .retrieve()
                .body(String.class);

        logger.info("File contents: {}", response);

        return response;
    }

    @Tool(description = "List all projects/repositories in OpenGrok")
    public String listProjects() {
        String response = restClient.get()
                .uri(baseUrl + "/api/v1/projects")
                .retrieve()
                .body(String.class);
        logger.info("Available projects: {}", response);
        return response;
    }
}
