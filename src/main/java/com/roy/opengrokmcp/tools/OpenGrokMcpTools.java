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

    @Tool(description = """
    Search for source code, class names, method names, SQL table names, 
    or any text across all repositories in OpenGrok.
    Use this when asked to find where something is defined, used, or referenced.
    Examples: finding a Java class, locating a stored procedure, 
    finding all usages of a database table like VEHICLE_STATUS.
    """)
    public String searchCode(
            @ToolParam(description = """
                    The search term. Can be a class name, method name, SQL table/column name,
                    or any keyword. Do NOT include wildcards — OpenGrok handles that automatically.
                    """) String query,
            @ToolParam(description = """
                    Optional. The specific project/repository to search in.
                    Projects should be comma-separated if multiple. For example: 'projectA,projectB'.
                    If not provided, searches all projects.
                    """) String projects,
            @ToolParam(description = """
                    Search type. Use:
                    - 'full'   for general full-text search (default)
                    - 'def'    to find where something is DEFINED (class, method, variable)
                    - 'symbol' to find all USAGES of a symbol
                    - 'path'   to search by FILE PATH
                    """) String type)
            throws URISyntaxException {
        logger.info("Searching OpenGrok for: {} in {} Search Type: {} ",
                query, (projects != null) ? projects : "all projects", (type != null) ? type : "full");

        String searchType = (type == null) ? "full" : type;
        UriComponentsBuilder uri = UriComponentsBuilder
                .fromUri(new URI(baseUrl + "/api/v1/search"))
                .queryParam(searchType, query);

        if (projects != null && !projects.isBlank()) {
            if(projects.contains(",")) {
              // If multiple projects are provided, split and add each as a separate query parameter
              String[] projectArray = projects.split(",");
              for(String project : projectArray) {
                  uri.queryParam("projects", project.trim());
              }
            } else {
                uri.queryParam("projects", projects);
            }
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
