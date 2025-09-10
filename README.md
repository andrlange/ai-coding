# AI Coding Agent Manager

**This application was fully generated using Claude Code** - an AI-powered development assistant that created the entire codebase, architecture, and implementation from concept to completion.

## Overview

The AI Coding Agent Manager is a web-based application designed to simplify the management of markdown files that contain AI agent descriptions. It provides an intuitive interface for creating, editing, and organizing different types of AI agents used in coding and development workflows.

## Purpose & Intention

This application addresses the need to manage AI agent descriptions in a structured and organized way. AI agents are increasingly used in software development for various specialized tasks, and having a centralized system to manage their configurations, instructions, and documentation is essential for maintaining consistency and effectiveness in AI-assisted development workflows.

### Key Features

- **Centralized Management**: Store and organize all AI agent descriptions in one place
- **Type-based Organization**: Automatically organize agents by type (General, Plan, Sub-Agent)
- **Rich Editing**: Full markdown editing capabilities with preview option
- **File System Integration**: Direct integration with the file system
- **Dark Theme**: Modern, developer-friendly dark interface
- **Search & Filter**: Quickly find specific agents with built-in search functionality

## Technology Stack

### Core Framework
- **Spring Boot 3.5.5**: Enterprise-grade Java application framework
- **Java 21**: Latest LTS version with modern language features
- **Vaadin 24.8.8**: Modern web application framework for Java using the latest Vaadin Flow

### Additional Libraries
- **CommonMark 0.25.1**: Markdown parsing and rendering
- **Spring Boot Starter Web**: Web application support
- **Spring Boot Starter Validation**: Form validation capabilities

## Agent Types

The application manages three distinct types of AI agents:

### 1. General Purpose Agents
- **Location**: `./markdown-files/`
- **Purpose**: Versatile agents for general development tasks
- **Use Cases**: Code review, general assistance, documentation

### 2. Plan Agents
- **Location**: `./markdown-files/plan/`
- **Purpose**: Specialized agents for project planning and task breakdown
- **Use Cases**: Project planning, task decomposition, milestone tracking

### 3. Sub-Agents
- **Location**: `./markdown-files/agents/`
- **Purpose**: Highly specialized agents for specific technical domains
- **Use Cases**: Framework-specific tasks, specialized code generation, domain expertise

## Application Architecture

### Package Structure
```
cool.cfapps.aicoding/
├── AiCodingApplication.java          # Main Spring Boot application
├── model/
│   ├── AgentType.java               # Enum defining agent types
│   └── AgentMarkdownFile.java       # Model representing markdown files
├── service/
│   └── MarkdownService.java         # Business logic for file operations
└── view/
    └── AgentMarkdownView.java       # Main Vaadin UI component
```

### Key Components

#### 1. **AiCodingApplication** 
- Main Spring Boot application class
- Configures Vaadin with Lumo Dark theme
- Implements AppShellConfigurator for global theme settings

#### 2. **AgentType Enum**
- Defines three agent types: PLAN, GENERAL, SUB_AGENT
- Provides display names and descriptions
- Used for categorization and folder organization

#### 3. **AgentMarkdownFile Model**
- Represents markdown files with metadata
- Tracks file name, title, content, and agent type
- Includes creation and modification timestamps
- Automatic timestamp updates on content changes

#### 4. **MarkdownService**
- Core business logic for file operations
- Handles CRUD operations for markdown files
- Manages file organization by agent type
- Implements duplicate filename prevention
- Supports file moving when agent types change
- Extracts metadata from markdown content

#### 5. **AgentMarkdownView**
- Main user interface built with Vaadin Flow
- Features sortable grid with file listing
- Provides editing dialogs with form validation
- Includes markdown preview functionality
- Implements search and filtering capabilities

### File Organization Strategy

The application uses a folder-based organization strategy:
- Files are automatically placed in appropriate subdirectories based on agent type
- When an agent type is changed, files are moved (not copied) to the correct location
- Duplicate filenames are prevented across all directories
- File system timestamps are preserved and used for "Last Updated" information

### Features & Capabilities

#### User Interface
- **Responsive Grid**: Sortable columns (File Name, Title, Agent Type, Last Updated)
- **Action Buttons**: Preview, Edit, Delete for each file
- **Search Functionality**: Real-time filtering across all file attributes
- **Dark Theme**: Professional dark interface optimized for developers

#### Editing Experience
- **Modal Dialogs**: 70% viewport size with resizable capability
- **Fullscreen Mode**: Expand/collapse buttons for maximum editing space
- **Live Preview**: Markdown rendering with CommonMark parser
- **Form Validation**: Prevents empty filenames and duplicate names
- **Auto-save Metadata**: Automatically manages agent type metadata in files

#### File Management
- **Smart Moving**: Files relocate when agent types change
- **Duplicate Prevention**: System-wide filename uniqueness enforcement
- **Metadata Cleaning**: Removes duplicate metadata when updating files
- **Timestamp Preservation**: Uses actual file system modification times

## Project Setup & Configuration

### Prerequisites
- Java 21 or later
- Maven 3.9 or later
- Modern web browser with JavaScript support

### Configuration
The application uses YAML configuration (`application.yml`):
```yaml
spring:
  application:
    name: ai-coding-agent-manager
server:
  port: ${PORT:8080}
app:
  markdown:
    directory: ./markdown-files
vaadin:
  allowed-packages: cool.cfapps.aicoding
```

### Running the Application

1. **Clone or download** the project
2. **Navigate** to the project directory
3. **Run** the application:
   ```bash
   mvn spring-boot:run
   ```
4. **Access** the application at `http://localhost:8080`

## File Structure

```
ai-coding/
├── src/main/java/cool/cfapps/aicoding/    # Java source code
├── src/main/resources/                     # Application resources
│   └── application.yml                     # Configuration file
├── markdown-files/                         # Generated markdown files
│   ├── [general-agent-files].md          # General purpose agents
│   ├── plan/                              # Plan agents directory
│   │   └── [plan-agent-files].md
│   └── agents/                            # Sub-agents directory
│       └── [sub-agent-files].md
├── pom.xml                                # Maven configuration
└── README.md                              # This file
```

## Generated Content Examples

The application comes with three example files demonstrating each agent type:
- `ai-coding-general-agent.md` - General purpose agent
- `plan/ai-coding-project-planner.md` - Planning specialist
- `agents/vaadin-view-specialist.md` - Vaadin development sub-agent

## Technical Highlights

### Modern Java Features
- Uses Java 21 features like pattern matching and text blocks
- Leverages Spring Boot 3.x dependency injection
- Implements functional programming patterns with streams

### Vaadin Integration
- Custom component styling with CSS injection
- Shadow DOM manipulation for enhanced theming
- Responsive layouts with Flexbox
- Modern UI components with accessibility support

### File System Operations
- NIO.2 file operations for better performance
- Stream-based file processing
- Atomic file operations for data integrity
- Cross-platform file path handling

---

*This project demonstrates the power of AI-assisted development, where Claude Code generated a complete, production-ready application based on high-level requirements and iterative refinement.*