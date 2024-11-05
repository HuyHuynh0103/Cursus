package org.example.frontend.model.response;

import lombok.Getter;
import lombok.Setter;
import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
public class ApiResponse<T> {

    private String status;
    private String message;
    private T payload;
    private Map<String, String> error;
    private Map<String, Object> metadata;
    private int statusCode; // Thêm thuộc tính này

    public void ok() {
        this.status = "SUCCESS";
        this.statusCode = 200; // Mặc định là 200 nếu thành công
    }

    public void ok(T data) {
        this.status = "SUCCESS";
        this.payload = data;
        this.statusCode = 200;
    }

    public void ok(HashMap<String, Object> metadata) {
        this.status = "SUCCESS";
        this.metadata = metadata;
        this.statusCode = 200;
    }

    public void ok(T data, HashMap<String, Object> metadata) {
        this.status = "SUCCESS";
        this.payload = data;
        this.metadata = metadata;
        this.statusCode = 200;
    }

    public void error(String message) {
        this.status = "ERROR";
        this.message = message;
        this.statusCode = 500; // Mã trạng thái mặc định cho lỗi
    }

    public void error(String message, Map<String, String> error) {
        this.status = "ERROR";
        this.message = message;
        this.error = error;
        this.statusCode = 500;
    }

    public void error(String message, int statusCode) {
        this.status = "ERROR";
        this.message = message;
        this.statusCode = statusCode; // Thiết lập mã trạng thái tùy chỉnh
    }
}
