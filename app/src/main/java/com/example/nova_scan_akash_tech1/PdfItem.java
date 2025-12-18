package com.example.nova_scan_akash_tech1;

import java.util.Date;

public class PdfItem {
    private String fileName;
    private String filePath;
    private Date createdDate;
    private long fileSize;

    public PdfItem(String fileName, String filePath, Date createdDate, long fileSize) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.createdDate = createdDate;
        this.fileSize = fileSize;
    }

    public String getFileName() { return fileName; }
    public String getFilePath() { return filePath; }
    public Date getCreatedDate() { return createdDate; }
    public long getFileSize() { return fileSize; }
}