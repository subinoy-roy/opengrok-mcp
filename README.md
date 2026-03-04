# OpenGrok MCP

A Spring Boot application that integrates with OpenGrok and exposes code search capabilities via Model Control Protocol (MCP) for use with AI tools (e.g., VS Code, Claude Desktop, GitHub Copilot).

## Overview

This project provides a bridge between OpenGrok code search and AI-powered developer tools. It exposes search functionality through MCP, allowing tools to query code, symbols, and files in OpenGrok repositories.

## Features
- Search OpenGrok for code, symbols, or file names
- MCP stdio transport for integration with AI tools
- Configurable OpenGrok base URL
- Logging to file (suppressed console output for MCP compatibility)

## Prerequisites
- Java 17+
- Maven
- OpenGrok instance running and accessible

## Installation
1. Clone the repository:
   ```sh
   git clone <repo-url>
   cd opengrok-mcp
   ```
2. Build the project:
   ```sh
   mvnw clean package
   ```
3. Configure `src/main/resources/application.properties` as needed (see Configuration below).

## Configuration
Edit `src/main/resources/application.properties`:
- `opengrok.base-url`: Set to your OpenGrok instance (default: `http://localhost:8080/source`)
- `server.port`: Port for the MCP server (default: `9090`)
- Logging and MCP settings are preconfigured for stdio transport.

## Usage
1. Start the application:
   ```sh
   java -jar target/opengrok-mcp-0.0.1-SNAPSHOT.jar
   ```
2. Connect from your AI tool (e.g., VS Code, GitHub Copilot, Claude Desktop) using MCP stdio transport. 
3. Use the tool to search for code, symbols, or files in OpenGrok.

## VSCode Github CoPilot Integration
To integrate with GitHub Copilot, ensure you have the GitHub Copilot extension installed in your IDE. 
Add MCP Server in the `.vscode\mcp.json` file with the following content:

```json
{
   "servers": {
      "opengrok": {
         "command": "java",
         "args": [
            "-jar",
            "D:\\ConfluenceCrawler_java\\opengrok-mcp\\target\\opengrok-mcp-0.0.1-SNAPSHOT.jar",
            "--spring.profiles.active=copilot",
            "--opengrok.base-url=http://localhost:8080/source"
         ]
      }
   }
}
```
With `"--opengrok.base-url=http://localhost:8080/source"` we are passing the OpenGrok base URL as a 
command-line argument. This allows the application to use the specified OpenGrok instance for 
search operations.

## Troubleshooting
- If the application starts and stops immediately, check logs at `d:/opengrok-mcp/logs/opengrok-mcp.log`.
- Ensure OpenGrok is running and accessible at the configured base URL.
- For MCP integration issues, verify stdio transport is enabled and the AI tool is configured correctly.

## License
Specify your license here (e.g., MIT, Apache 2.0).

---
For more details, see the source code and configuration files.

