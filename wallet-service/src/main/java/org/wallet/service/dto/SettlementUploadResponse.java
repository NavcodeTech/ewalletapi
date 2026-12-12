package org.wallet.service.dto;

import org.wallet.service.entity.BatchStatus;

public class SettlementUploadResponse {

    private String batchId;

    public String getBatchId() {
        return batchId;
    }

    public SettlementUploadResponse() {
    }

    public SettlementUploadResponse(String batchId, String fileName, Integer totalRecords, BatchStatus status, String message) {
        this.batchId = batchId;
        this.fileName = fileName;
        this.totalRecords = totalRecords;
        this.status = status;
        this.message = message;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getTotalRecords() {
        return totalRecords;
    }

    public void setTotalRecords(Integer totalRecords) {
        this.totalRecords = totalRecords;
    }

    public BatchStatus getStatus() {
        return status;
    }

    public void setStatus(BatchStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    private String fileName;

    private Integer totalRecords;

    private BatchStatus status;

    private String message;
}
