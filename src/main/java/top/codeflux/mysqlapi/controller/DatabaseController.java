package top.codeflux.mysqlapi.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import top.codeflux.mysqlapi.request.DatabaseRequest;
import top.codeflux.mysqlapi.response.DatabaseResponse;
import top.codeflux.mysqlapi.service.DatabaseService;

/**
 * 数据库操作Controller
 */
@RestController
@RequestMapping("/api/database")
public class DatabaseController {

    @Autowired
    private DatabaseService databaseService;

    /**
     * 执行SQL接口
     * POST /api/database/execute
     * 
     * 请求体示例:
     * {
     *   "url": "jdbc:mysql://localhost:3306/test?useSSL=false&serverTimezone=Asia/Shanghai",
     *   "username": "root",
     *   "password": "123456",
     *   "sql": "SELECT * FROM users"
     * }
     */
    @PostMapping("/execute")
    public DatabaseResponse executeSQL(@RequestBody DatabaseRequest request) {
        // 参数验证
        if (request.getUrl() == null || request.getUrl().trim().isEmpty()) {
            return new DatabaseResponse(false, "数据库URL不能为空");
        }
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return new DatabaseResponse(false, "用户名不能为空");
        }
        if (request.getPassword() == null) {
            return new DatabaseResponse(false, "密码不能为空");
        }
        if (request.getSql() == null || request.getSql().trim().isEmpty()) {
            return new DatabaseResponse(false, "SQL语句不能为空");
        }

        return databaseService.executeSQL(request);
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public String health() {
        return "Database API is running!";
    }
}
