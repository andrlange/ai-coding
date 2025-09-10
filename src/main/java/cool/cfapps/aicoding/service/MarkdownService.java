package cool.cfapps.aicoding.service;

import cool.cfapps.aicoding.model.AgentMarkdownFile;
import cool.cfapps.aicoding.model.AgentType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
public class MarkdownService {

    @Value("${app.markdown.directory:./markdown-files}")
    private String markdownDirectory;

    public List<AgentMarkdownFile> getAllMarkdownFiles() throws IOException {
        Path baseDir = Paths.get(markdownDirectory);
        if (!Files.exists(baseDir)) {
            Files.createDirectories(baseDir);
            return List.of();
        }

        try (Stream<Path> paths = Files.walk(baseDir)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".md"))
                    .map(this::pathToAgentMarkdownFile)
                    .filter(Objects::nonNull)
                    .toList();
        }
    }

    public void saveMarkdownFile(AgentMarkdownFile file, AgentMarkdownFile originalFile) throws IOException {
        Path baseDir = Paths.get(markdownDirectory);
        if (!Files.exists(baseDir)) {
            Files.createDirectories(baseDir);
        }

        String fileName = file.getFileName();
        if (!fileName.endsWith(".md")) {
            fileName += ".md";
            file.setFileName(fileName);
        }

        // Check for duplicate filenames
        if (!isFilenameUnique(fileName, originalFile != null ? originalFile.getFileName() : null)) {
            throw new IOException("A file with the name '" + fileName + "' already exists.");
        }

        // Determine target directory based on agent type
        Path targetDir = getDirectoryForAgentType(file.getAgentType());
        if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
        }

        Path newFilePath = targetDir.resolve(fileName);
        
        // If this is an update and the file needs to be moved (different location or name)
        if (originalFile != null) {
            Path oldFilePath = findExistingFilePath(originalFile.getFileName());
            if (oldFilePath != null && !oldFilePath.equals(newFilePath)) {
                // Move the file to new location/name
                Files.move(oldFilePath, newFilePath, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        
        // Write the content
        String content = createMarkdownContent(file);
        Files.writeString(newFilePath, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        
        // Update timestamp from file system
        try {
            BasicFileAttributes attrs = Files.readAttributes(newFilePath, BasicFileAttributes.class);
            file.setUpdatedAt(LocalDateTime.ofInstant(attrs.lastModifiedTime().toInstant(), ZoneId.systemDefault()));
        } catch (IOException e) {
            file.setUpdatedAt(LocalDateTime.now());
        }
    }

    public void deleteMarkdownFile(String fileName) throws IOException {
        // Find and delete the file from any subfolder
        Path baseDir = Paths.get(markdownDirectory);
        try (Stream<Path> paths = Files.walk(baseDir)) {
            paths.filter(Files::isRegularFile)
                 .filter(path -> path.getFileName().toString().equals(fileName))
                 .forEach(path -> {
                     try {
                         Files.deleteIfExists(path);
                     } catch (IOException e) {
                         throw new RuntimeException(e);
                     }
                 });
        }
    }

    private AgentMarkdownFile pathToAgentMarkdownFile(Path path) {
        try {
            String content = Files.readString(path);
            String fileName = path.getFileName().toString();
            
            AgentMarkdownFile file = new AgentMarkdownFile();
            file.setFileName(fileName);
            file.setContent(content);
            
            String title = extractTitleFromContent(content);
            file.setTitle(title != null ? title : fileName.replace(".md", ""));
            
            // Determine agent type from folder structure or content
            AgentType agentType = extractAgentTypeFromPath(path);
            if (agentType == null) {
                agentType = extractAgentTypeFromContent(content);
            }
            file.setAgentType(agentType != null ? agentType : AgentType.GENERAL);
            
            // Get file system timestamps
            try {
                BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class);
                file.setCreatedAt(LocalDateTime.ofInstant(attrs.creationTime().toInstant(), ZoneId.systemDefault()));
                file.setUpdatedAt(LocalDateTime.ofInstant(attrs.lastModifiedTime().toInstant(), ZoneId.systemDefault()));
            } catch (IOException e) {
                file.setCreatedAt(LocalDateTime.now());
                file.setUpdatedAt(LocalDateTime.now());
            }
            
            return file;
        } catch (IOException e) {
            return null;
        }
    }

    private AgentType extractAgentTypeFromPath(Path path) {
        Path baseDir = Paths.get(markdownDirectory);
        Path parent = path.getParent();
        
        if (parent != null) {
            String parentName = parent.getFileName().toString();
            if ("plan".equals(parentName)) {
                return AgentType.PLAN;
            } else if ("agents".equals(parentName)) {
                return AgentType.SUB_AGENT;
            }
        }
        
        return AgentType.GENERAL;
    }

    private String extractTitleFromContent(String content) {
        String[] lines = content.split("\n");
        for (String line : lines) {
            if (line.startsWith("# ")) {
                return line.substring(2).trim();
            }
        }
        return null;
    }

    private AgentType extractAgentTypeFromContent(String content) {
        String lowerContent = content.toLowerCase();
        if (lowerContent.contains("agent type: plan") || lowerContent.contains("plan agent")) {
            return AgentType.PLAN;
        } else if (lowerContent.contains("agent type: sub-agent") || lowerContent.contains("sub-agent")) {
            return AgentType.SUB_AGENT;
        }
        return AgentType.GENERAL;
    }

    private Path getDirectoryForAgentType(AgentType agentType) {
        Path baseDir = Paths.get(markdownDirectory);
        return switch (agentType) {
            case PLAN -> baseDir.resolve("plan");
            case SUB_AGENT -> baseDir.resolve("agents");
            case GENERAL -> baseDir; // General agents go in the main folder
        };
    }

    private boolean isFilenameUnique(String fileName, String originalFileName) throws IOException {
        // If it's the same as the original filename, it's allowed
        if (originalFileName != null && fileName.equals(originalFileName)) {
            return true;
        }
        
        Path baseDir = Paths.get(markdownDirectory);
        if (!Files.exists(baseDir)) {
            return true;
        }

        try (Stream<Path> paths = Files.walk(baseDir)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".md"))
                    .noneMatch(path -> path.getFileName().toString().equals(fileName));
        }
    }

    private Path findExistingFilePath(String fileName) throws IOException {
        Path baseDir = Paths.get(markdownDirectory);
        if (!Files.exists(baseDir)) {
            return null;
        }

        try (Stream<Path> paths = Files.walk(baseDir)) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equals(fileName))
                    .findFirst()
                    .orElse(null);
        }
    }

    private String createMarkdownContent(AgentMarkdownFile file) {
        StringBuilder content = new StringBuilder();
        
        // Add title if present
        if (file.getTitle() != null && !file.getTitle().isEmpty()) {
            content.append("# ").append(file.getTitle()).append("\n\n");
        }
        
        // Add current agent type metadata
        content.append("**Agent Type:** ").append(file.getAgentType().getDisplayName()).append("\n\n");
        content.append("**Description:** ").append(file.getAgentType().getDescription()).append("\n\n");
        content.append("---\n\n");
        
        if (file.getContent() != null) {
            String mainContent = file.getContent();
            
            // Remove title if present at the beginning
            if (mainContent.startsWith("# ")) {
                int firstNewline = mainContent.indexOf('\n');
                if (firstNewline > 0 && firstNewline < mainContent.length() - 1) {
                    mainContent = mainContent.substring(firstNewline + 1);
                }
            }
            
            // Remove any existing agent type metadata blocks
            mainContent = cleanExistingMetadata(mainContent);
            
            content.append(mainContent);
        }
        
        return content.toString();
    }
    
    private String cleanExistingMetadata(String content) {
        if (content == null || content.trim().isEmpty()) {
            return content;
        }
        
        // Pattern to match agent type metadata blocks
        // Matches: **Agent Type:** ... **Description:** ... --- (with optional whitespace)
        String[] lines = content.split("\n");
        StringBuilder cleaned = new StringBuilder();
        boolean inMetadataBlock = false;
        boolean foundSeparator = false;

        for (String s : lines) {
            String line = s.trim();

            // Check if this line starts a metadata block
            if (line.startsWith("**Agent Type:**")) {
                inMetadataBlock = true;
                foundSeparator = false;
                continue;
            }

            // If we're in a metadata block, check for the separator
            if (inMetadataBlock) {
                if (line.equals("---")) {
                    foundSeparator = true;
                    continue;
                }
                // Skip description line
                if (line.startsWith("**Description:**")) {
                    continue;
                }
                // Skip empty lines in metadata block
                if (line.isEmpty() && !foundSeparator) {
                    continue;
                }
                // If we found separator and this is an empty line, end metadata block
                if (foundSeparator && line.isEmpty()) {
                    inMetadataBlock = false;
                    continue;
                }
                // If we're still in metadata block but found non-empty content after separator
                if (foundSeparator && !line.isEmpty()) {
                    inMetadataBlock = false;
                    // This line is actual content, so include it
                }
            }

            // If we're not in a metadata block, include the line
            if (!inMetadataBlock) {
                cleaned.append(s).append("\n");
            }
        }
        
        // Clean up extra newlines at the beginning
        String result = cleaned.toString();
        while (result.startsWith("\n")) {
            result = result.substring(1);
        }
        
        return result;
    }
}