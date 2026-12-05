
package com.yubi.bondpricing.dto;

public class ApiResponse {

    private String application;
    private String status;
    private String message;

    public ApiResponse(String application, String status, String message) {
        this.application = application;
        this.status = status;
        this.message = message;
    }

    public String getApplication() {
        return application;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
