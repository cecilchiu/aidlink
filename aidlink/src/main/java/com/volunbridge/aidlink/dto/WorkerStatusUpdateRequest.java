package com.volunbridge.aidlink.dto;

public class WorkerStatusUpdateRequest {
    private String status;

    public WorkerStatusUpdateRequest() {
    }

    public WorkerStatusUpdateRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
