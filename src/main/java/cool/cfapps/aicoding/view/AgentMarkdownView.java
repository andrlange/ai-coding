package cool.cfapps.aicoding.view;

import cool.cfapps.aicoding.model.AgentMarkdownFile;
import cool.cfapps.aicoding.model.AgentType;
import cool.cfapps.aicoding.service.MarkdownService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridSortOrder;
import com.vaadin.flow.data.provider.SortDirection;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import java.time.format.DateTimeFormatter;
import java.util.List;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;

@Route("")
public class AgentMarkdownView extends VerticalLayout {

    private final MarkdownService markdownService;
    private Grid<AgentMarkdownFile> grid;
    private TextField searchField;

    @Autowired
    public AgentMarkdownView(MarkdownService markdownService) {
        this.markdownService = markdownService;
        setSizeFull();
        addClassName("main-layout");
        
        // Add custom CSS for grid styling
        getElement().getStyle().set("--lumo-contrast-10pct", "rgba(255, 255, 255, 0.15)");
        
        createHeader();
        createToolbar();
        createGrid();
        
        refreshGrid();
    }

    private void openPreviewDialog(String markdownContent) {
        Dialog previewDialog = new Dialog();
        previewDialog.setWidth("70vw");
        previewDialog.setHeight("70vh");
        previewDialog.setResizable(true);
        previewDialog.setModal(true);
        previewDialog.addClassName("preview-dialog");

        // Create main container with flexbox layout
        Div dialogContainer = new Div();
        dialogContainer.getStyle()
            .set("position", "relative")
            .set("height", "100%")
            .set("display", "flex")
            .set("flex-direction", "column");

        // Header (fixed) with title and fullscreen buttons
        Div headerDiv = new Div();
        headerDiv.getStyle()
            .set("flex-shrink", "0")
            .set("padding", "var(--lumo-space-m)")
            .set("border-bottom", "1px solid var(--lumo-contrast-20pct)")
            .set("background", "var(--lumo-base-color)")
            .set("display", "flex")
            .set("justify-content", "space-between")
            .set("align-items", "center");
        
        H3 previewTitle = new H3("Markdown Preview");
        previewTitle.getStyle().set("margin", "0");
        
        // Fullscreen toggle buttons
        HorizontalLayout headerButtons = new HorizontalLayout();
        headerButtons.setSpacing(false);
        headerButtons.setPadding(false);
        
        Button expandButton = new Button(VaadinIcon.EXPAND_SQUARE.create());
        expandButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        expandButton.getStyle().set("margin-left", "var(--lumo-space-s)");
        expandButton.addClickListener(e -> {
            previewDialog.setWidth("95vw");
            previewDialog.setHeight("95vh");
            expandButton.setVisible(false);
            
            Button collapseButton = new Button(VaadinIcon.COMPRESS_SQUARE.create());
            collapseButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            collapseButton.addClickListener(collapse -> {
                previewDialog.setWidth("70vw");
                previewDialog.setHeight("70vh");
                headerButtons.remove(collapseButton);
                expandButton.setVisible(true);
            });
            headerButtons.add(collapseButton);
        });
        
        headerButtons.add(expandButton);
        headerDiv.add(previewTitle, headerButtons);

        // Preview content (scrollable)
        Div contentDiv = new Div();
        contentDiv.getStyle()
            .set("flex", "1")
            .set("overflow", "auto")
            .set("padding", "var(--lumo-space-m)");
            
        Div previewContent = new Div();
        previewContent.addClassName("markdown-preview");
        previewContent.getStyle()
            .set("padding", "var(--lumo-space-m)")
            .set("background", "var(--lumo-contrast-5pct)")
            .set("border", "1px solid var(--lumo-contrast-20pct)")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("min-height", "100%");
            
        contentDiv.add(previewContent);

        // Convert markdown to HTML
        try {
            Parser parser = Parser.builder().build();
            HtmlRenderer renderer = HtmlRenderer.builder().build();
            String htmlContent = renderer.render(parser.parse(markdownContent));
            previewContent.getElement().setProperty("innerHTML", htmlContent);
        } catch (Exception e) {
            previewContent.setText("Error rendering markdown: " + e.getMessage());
        }

        // Fixed footer with close button
        Div footerDiv = new Div();
        footerDiv.getStyle()
            .set("flex-shrink", "0")
            .set("padding", "var(--lumo-space-m)")
            .set("border-top", "1px solid var(--lumo-contrast-20pct)")
            .set("background", "var(--lumo-base-color)")
            .set("display", "flex")
            .set("justify-content", "flex-end");

        Button closeButton = new Button("Close");
        closeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        closeButton.addClickListener(e -> previewDialog.close());
        footerDiv.add(closeButton);

        // Assemble preview dialog container
        dialogContainer.add(headerDiv, contentDiv, footerDiv);
        
        previewDialog.add(dialogContainer);
        previewDialog.open();
    }

    private void createHeader() {
        H1 title = new H1("AI Agent Markdown Files Manager");
        title.getStyle().set("margin", "0");
        title.addClassName("app-header");
        add(title);
    }

    private void createToolbar() {
        searchField = new TextField();
        searchField.setPlaceholder("Search files...");
        searchField.setClearButtonVisible(true);
        searchField.setValueChangeMode(ValueChangeMode.LAZY);
        searchField.addValueChangeListener(e -> filterGrid());

        Button addButton = new Button("Create New Agent File");
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openCreateDialog());

        Button refreshButton = new Button("Refresh");
        refreshButton.addClickListener(e -> refreshGrid());

        HorizontalLayout toolbar = new HorizontalLayout(searchField, addButton, refreshButton);
        toolbar.setWidthFull();
        toolbar.expand(searchField);
        toolbar.addClassName("toolbar");
        
        add(toolbar);
    }

    private void createGrid() {
        grid = new Grid<>(AgentMarkdownFile.class, false);
        
        // File Name column - sortable
        grid.addColumn(AgentMarkdownFile::getFileName)
            .setHeader("File Name")
            .setWidth("200px")
            .setSortable(true)
            .setKey("fileName");
        
        // Title column - sortable
        grid.addColumn(AgentMarkdownFile::getTitle)
            .setHeader("Title")
            .setWidth("300px")
            .setSortable(true)
            .setKey("title");
        
        // Agent Type column - sortable
        grid.addColumn(file -> file.getAgentType().getDisplayName())
            .setHeader("Agent Type")
            .setWidth("150px")
            .setSortable(true)
            .setComparator(file -> file.getAgentType().getDisplayName())
            .setKey("agentType");
        
        // Last Updated column - sortable
        grid.addColumn(file -> {
            if (file.getUpdatedAt() != null) {
                return file.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            }
            return "";
        })
            .setHeader("Last Updated")
            .setWidth("180px")
            .setSortable(true)
            .setComparator(AgentMarkdownFile::getUpdatedAt)
            .setKey("lastUpdated");
        
        // Actions column - not sortable
        grid.addComponentColumn(this::createActionButtons)
            .setHeader("Actions")
            .setWidth("250px")
            .setSortable(false);
        
        // Enable multi-sort and set default sorting
        grid.setMultiSort(true);
        grid.sort(List.of(new GridSortOrder<>(grid.getColumnByKey("lastUpdated"), SortDirection.DESCENDING)));
        
        // Add custom styling for darker header background
        grid.addClassName("agent-grid");
        
        // Use JavaScript to style the grid headers after the component is rendered
        grid.addAttachListener(event -> {
            grid.getElement().executeJs(
                "setTimeout(() => {" +
                "  const grid = this;" +
                "  const headerCells = grid.shadowRoot.querySelectorAll('[part~=\"header-cell\"]');" +
                "  headerCells.forEach(cell => {" +
                "    cell.style.backgroundColor = '#0d111750';" +
                "    cell.style.borderBottom = '2px solid #21262d50';" +
                "  });" +
                "}, 100);"
            );
        });
        
        grid.setSizeFull();
        add(grid);
        expand(grid);
    }

    private HorizontalLayout createActionButtons(AgentMarkdownFile file) {
        Button previewButton = new Button("Preview");
        previewButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        previewButton.addClickListener(e -> openPreviewDialog(file.getContent() != null ? file.getContent() : ""));

        Button editButton = new Button("Edit");
        editButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        editButton.addClickListener(e -> openEditDialog(file));

        Button deleteButton = new Button("Delete");
        deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
        deleteButton.addClickListener(e -> deleteFile(file));

        return new HorizontalLayout(previewButton, editButton, deleteButton);
    }

    private void openCreateDialog() {
        openEditDialog(new AgentMarkdownFile());
    }

    private void openEditDialog(AgentMarkdownFile file) {
        // Create a copy of the original file for tracking changes
        AgentMarkdownFile originalFile = new AgentMarkdownFile();
        if (file.getFileName() != null) {
            originalFile.setFileName(file.getFileName());
            originalFile.setTitle(file.getTitle());
            originalFile.setContent(file.getContent());
            originalFile.setAgentType(file.getAgentType());
            originalFile.setCreatedAt(file.getCreatedAt());
            originalFile.setUpdatedAt(file.getUpdatedAt());
        }
        
        Dialog dialog = new Dialog();
        dialog.setWidth("70vw");
        dialog.setHeight("70vh");
        dialog.setResizable(true);
        dialog.setModal(true);
        dialog.addClassName("edit-dialog");

        // Create main container with absolute positioning
        Div dialogContainer = new Div();
        dialogContainer.getStyle()
            .set("position", "relative")
            .set("height", "100%")
            .set("display", "flex")
            .set("flex-direction", "column");

        // Header (fixed) with title and fullscreen buttons
        Div headerDiv = new Div();
        headerDiv.getStyle()
            .set("flex-shrink", "0")
            .set("padding", "var(--lumo-space-m)")
            .set("border-bottom", "1px solid var(--lumo-contrast-20pct)")
            .set("background", "var(--lumo-base-color)")
            .set("display", "flex")
            .set("justify-content", "space-between")
            .set("align-items", "center");
        
        H3 dialogTitle = new H3(file.getFileName() != null && !file.getFileName().isEmpty() ? "Edit Agent: " + file.getFileName() : "Create New Agent");
        dialogTitle.getStyle().set("margin", "0");
        
        // Fullscreen toggle buttons
        HorizontalLayout headerButtons = new HorizontalLayout();
        headerButtons.setSpacing(false);
        headerButtons.setPadding(false);
        
        Button expandButton = new Button(VaadinIcon.EXPAND_SQUARE.create());
        expandButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        expandButton.getStyle().set("margin-left", "var(--lumo-space-s)");
        expandButton.addClickListener(e -> {
            dialog.setWidth("95vw");
            dialog.setHeight("95vh");
            expandButton.setVisible(false);
            
            Button collapseButton = new Button(VaadinIcon.COMPRESS_SQUARE.create());
            collapseButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
            collapseButton.addClickListener(collapse -> {
                dialog.setWidth("70vw");
                dialog.setHeight("70vh");
                headerButtons.remove(collapseButton);
                expandButton.setVisible(true);
            });
            headerButtons.add(collapseButton);
        });
        
        headerButtons.add(expandButton);
        headerDiv.add(dialogTitle, headerButtons);

        // Scrollable content area
        Div contentDiv = new Div();
        contentDiv.getStyle()
            .set("flex", "1")
            .set("overflow", "auto")
            .set("padding", "var(--lumo-space-m)");

        VerticalLayout formContent = new VerticalLayout();
        formContent.setPadding(false);
        formContent.setSpacing(false); // Reduce spacing between form fields
        formContent.setSizeFull();
        
        // Form fields container with tighter spacing
        VerticalLayout formFields = new VerticalLayout();
        formFields.setPadding(false);
        formFields.setSpacing(false);
        formFields.getStyle().set("gap", "var(--lumo-space-xs)"); // Smaller gaps

        TextField fileNameField = new TextField("File Name");
        fileNameField.setWidthFull();
        fileNameField.setValue(file.getFileName() != null ? file.getFileName() : "");

        TextField titleField = new TextField("Title");
        titleField.setWidthFull();
        titleField.setValue(file.getTitle() != null ? file.getTitle() : "");

        ComboBox<AgentType> agentTypeComboBox = new ComboBox<>("Agent Type");
        agentTypeComboBox.setItems(AgentType.values());
        agentTypeComboBox.setItemLabelGenerator(AgentType::getDisplayName);
        agentTypeComboBox.setWidthFull();
        agentTypeComboBox.setValue(file.getAgentType() != null ? file.getAgentType() : AgentType.GENERAL);

        TextArea contentArea = new TextArea("Content");
        contentArea.setWidthFull();
        contentArea.getStyle().set("flex", "1"); // Take remaining space
        contentArea.setValue(file.getContent() != null ? file.getContent() : "");

        formFields.add(fileNameField, titleField, agentTypeComboBox);
        formContent.add(formFields, contentArea);
        formContent.expand(contentArea); // Give content area all available space
        contentDiv.add(formContent);

        // Fixed footer at bottom
        Div footerDiv = new Div();
        footerDiv.getStyle()
            .set("flex-shrink", "0")
            .set("padding", "var(--lumo-space-m)")
            .set("border-top", "1px solid var(--lumo-contrast-20pct)")
            .set("background", "var(--lumo-base-color)")
            .set("display", "flex")
            .set("justify-content", "flex-end")
            .set("gap", "var(--lumo-space-s)");

        Button previewButton = new Button("Preview");
        previewButton.addClickListener(e -> openPreviewDialog(contentArea.getValue()));

        Button cancelButton = new Button("Cancel");
        cancelButton.addClickListener(e -> dialog.close());

        Button saveButton = new Button("Save");
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(e -> {
            try {
                // Validate filename is not empty
                if (fileNameField.getValue() == null || fileNameField.getValue().trim().isEmpty()) {
                    Notification.show("File name cannot be empty", 3000, Notification.Position.MIDDLE);
                    return;
                }
                
                file.setFileName(fileNameField.getValue().trim());
                file.setTitle(titleField.getValue());
                file.setAgentType(agentTypeComboBox.getValue());
                file.setContent(contentArea.getValue());
                
                // Use the new save method that handles moving files and duplicate checking
                markdownService.saveMarkdownFile(file, originalFile.getFileName() != null ? originalFile : null);
                dialog.close();
                refreshGrid();
                Notification.show("File saved successfully!", 3000, Notification.Position.BOTTOM_CENTER);
            } catch (IOException ex) {
                Notification.show("Error: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });

        footerDiv.add(previewButton, cancelButton, saveButton);

        // Assemble dialog container
        dialogContainer.add(headerDiv, contentDiv, footerDiv);
        
        dialog.add(dialogContainer);
        dialog.open();
    }

    private void deleteFile(AgentMarkdownFile file) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setWidth("400px");
        confirmDialog.setResizable(false);
        confirmDialog.setModal(true);
        confirmDialog.addClassName("delete-confirm-dialog");

        // Create main container
        VerticalLayout mainLayout = new VerticalLayout();
        mainLayout.setPadding(true);
        mainLayout.setSpacing(true);
        mainLayout.setAlignItems(FlexComponent.Alignment.CENTER);

        // Title
        H3 dialogTitle = new H3("Confirm Deletion");
        dialogTitle.getStyle().set("margin-top", "0").set("color", "var(--lumo-error-text-color)");

        // Message with file title
        String titleToShow = file.getTitle() != null && !file.getTitle().isEmpty() 
            ? file.getTitle() 
            : file.getFileName();
        
        Paragraph message = new Paragraph("Are you sure you want to delete");
        message.getStyle().set("margin", "0").set("text-align", "center");
        
        Paragraph titleParagraph = new Paragraph('"' + titleToShow + '"' + "?");
        titleParagraph.getStyle()
            .set("font-weight", "bold")
            .set("margin", "var(--lumo-space-xs) 0")
            .set("text-align", "center")
            .set("color", "var(--lumo-primary-text-color)");

        // Buttons
        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.setSpacing(true);
        buttonLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        buttonLayout.getStyle().set("margin-top", "var(--lumo-space-m)");
        
        Button cancelButton = new Button("Cancel");
        cancelButton.addClickListener(e -> confirmDialog.close());
        
        Button deleteButton = new Button("Delete");
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        deleteButton.addClickListener(e -> {
            try {
                markdownService.deleteMarkdownFile(file.getFileName());
                confirmDialog.close();
                refreshGrid();
                Notification.show("File deleted successfully!");
            } catch (IOException ex) {
                Notification.show("Error deleting file: " + ex.getMessage());
            }
        });
        
        buttonLayout.add(cancelButton, deleteButton);
        
        mainLayout.add(dialogTitle, message, titleParagraph, buttonLayout);
        confirmDialog.add(mainLayout);
        confirmDialog.open();
    }

    private void refreshGrid() {
        try {
            List<AgentMarkdownFile> files = markdownService.getAllMarkdownFiles();
            grid.setItems(files);
        } catch (IOException e) {
            Notification.show("Error loading files: " + e.getMessage());
        }
    }

    private void filterGrid() {
        String searchTerm = searchField.getValue().toLowerCase();
        try {
            List<AgentMarkdownFile> files = markdownService.getAllMarkdownFiles();
            List<AgentMarkdownFile> filteredFiles = files.stream()
                    .filter(file -> 
                        file.getFileName().toLowerCase().contains(searchTerm) ||
                        (file.getTitle() != null && file.getTitle().toLowerCase().contains(searchTerm)) ||
                        file.getAgentType().getDisplayName().toLowerCase().contains(searchTerm)
                    )
                    .toList();
            grid.setItems(filteredFiles);
        } catch (IOException e) {
            Notification.show("Error filtering files: " + e.getMessage());
        }
    }
}