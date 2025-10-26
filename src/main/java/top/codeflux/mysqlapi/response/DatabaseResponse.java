package top.codeflux.mysqlapi.response;

import java.util.List;
import java.util.Map;

/**
 * 数据库响应对象
 */
public class DatabaseResponse {
    private boolean success;
    private String message;
    private List<Map<String, Object>> data;
    private int rowsAffected;

    public DatabaseResponse() {
    }

    public DatabaseResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public DatabaseResponse(boolean success, String message, List<Map<String, Object>> data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Map<String, Object>> getData() {
        return data;
    }

    public void setData(List<Map<String, Object>> data) {
        this.data = data;
    }

    public int getRowsAffected() {
        return rowsAffected;
    }

    public void setRowsAffected(int rowsAffected) {
        this.rowsAffected = rowsAffected;
    }
}
