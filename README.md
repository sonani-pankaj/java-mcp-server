# Splunk Log Analysis MCP Agent

This project is a Spring Boot AI application that acts as a **Model Context Protocol (MCP) Server**. It exposes tools to analyze Splunk logs or local log files to automatically find the exact root cause and error location of failures.

It connects locally to **Ollama** using the `qwen2.5:7b` model, utilizing your AMD Radeon GPU for extremely fast, local, privacy-preserving AI inference.

## Prerequisites

1. **Java 21**: Make sure you have JDK 21 installed.
2. **Ollama**: Install [Ollama](https://ollama.com/) on your machine.
3. **MCP Client**: An IDE or agent that supports MCP, such as:
   - GitHub Copilot / Claude Code in VS Code
   - Cursor IDE
   - Official MCP CLI Inspector

## Step 1: Configure Ollama

Before running the agent, you need to pull the AI model into Ollama so that it runs locally on your GPU.

Open a PowerShell terminal and run:
```powershell
ollama pull qwen2.5:7b
```
*Note: Make sure Ollama is running in the background.*

## Step 2: Configure the Agent

Open `src/main/resources/application.yml` and update the Splunk configuration section with your real credentials:

```yaml
splunk:
  url: "https://your-splunk-instance.com:8089"
  token: "your-splunk-api-token"
  index: "your_index_name"
```
*(If you only plan to use the local file analysis tool, you can leave these as defaults).*

## Step 3: Build the Project

Open a terminal in the project root (`C:\Pan-temp\Java-MCP`) and build the `.jar` executable using Gradle:

```powershell
.\gradlew build -x test
```

If the build is successful, it will generate a JAR file at:
`build/libs/splunk-mcp-agent-0.0.1-SNAPSHOT.jar`

## Step 4: Run via MCP Client

**Important**: MCP Servers communicate over `STDIO` (Standard Input/Output). You should **not** run this JAR manually with `java -jar` in a normal terminal. Instead, you configure your MCP Client (like VS Code) to run it.

### Example: Using Cursor IDE
1. Open Cursor Settings -> Features -> MCP.
2. Click **+ Add new MCP server**.
3. Name: `SplunkAgent`
4. Type: `command`
5. Command: `java -jar C:/Pan-temp/Java-MCP/build/libs/splunk-mcp-agent-0.0.1-SNAPSHOT.jar`
6. Click Save/Connect.

### Example: Using VS Code (Claude Code / Official extensions)
If your extension uses an `mcp.json` or `settings.json` config:
```json
{
  "mcpServers": {
    "splunk-agent": {
      "command": "java",
      "args": [
        "-jar",
        "C:/Pan-temp/Java-MCP/build/libs/splunk-mcp-agent-0.0.1-SNAPSHOT.jar"
      ]
    }
  }
}
```

## Step 5: Test the Tools

Once the MCP Server is connected to your IDE, open your AI chat window (e.g., Copilot) and ask it to use the new tools!

**Example Prompts:**
- *"Use your tools to read the local log file at `C:\path\to\error.log` and tell me the exact line number where the application crashed."*
- *"Fetch Splunk logs for `NullPointerException` from the last hour and summarize the root cause."*

The Copilot will seamlessly call the Spring Boot MCP server, which will use Ollama to analyze the logs and return the precise answer directly to your chat!
