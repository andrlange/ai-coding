package cool.cfapps.aicoding.model;

import java.time.LocalDateTime;

public class AgentMarkdownFile {
    private String fileName;
    private String title;
    private String content;
    private AgentType agentType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AgentMarkdownFile() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public AgentMarkdownFile(String fileName, String title, String content, AgentType agentType) {
        this();
        this.fileName = fileName;
        this.title = title;
        this.content = content;
        this.agentType = agentType;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
        this.updatedAt = LocalDateTime.now();
    }

    public AgentType getAgentType() {
        return agentType;
    }

    public void setAgentType(AgentType agentType) {
        this.agentType = agentType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}