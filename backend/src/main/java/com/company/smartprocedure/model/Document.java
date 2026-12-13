package com.company.smartprocedure.model;

import com.company.smartprocedure.model.enums.ClientType;
import com.company.smartprocedure.model.enums.DocumentStatus;

import java.time.Instant;
import java.util.UUID;

/** Document source (procédure interne). */
public class Document {
    private String id;
    private String title;
    private String department;
    private String category;
    private ClientType clientType;
    private String fileName;
    private String text;
    private DocumentStatus status = DocumentStatus.PUBLISHED;
    private Instant createdAt;

    public Document() {
    }

    public Document(String title, String department, String category, ClientType clientType,
                    String fileName, String text) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.department = department;
        this.category = category;
        this.clientType = clientType;
        this.fileName = fileName;
        this.text = text;
        this.status = DocumentStatus.PUBLISHED;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public ClientType getClientType() { return clientType; }
    public void setClientType(ClientType clientType) { this.clientType = clientType; }

    /** Libellé français du type de client (stockage / API), null si non précisé. */
    public String getClientTypeLabel() {
        return ClientType.labelOf(clientType);
    }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public DocumentStatus getStatus() { return status; }
    public void setStatus(DocumentStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
