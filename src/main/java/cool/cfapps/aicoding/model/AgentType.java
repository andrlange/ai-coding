package cool.cfapps.aicoding.model;

public enum AgentType {
    PLAN("Plan Agent", "Agent for planning and task breakdown"),
    GENERAL("General Agent", "General purpose agent"),
    SUB_AGENT("Sub-Agent", "Specialized sub-agent for specific tasks");

    private final String displayName;
    private final String description;

    AgentType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}