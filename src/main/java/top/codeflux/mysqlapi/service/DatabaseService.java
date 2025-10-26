package top.codeflux.mysqlapi.service;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.stereotype.Service;
import top.codeflux.mysqlapi.request.DatabaseRequest;
import top.codeflux.mysqlapi.response.DatabaseResponse;

import java.sql.*;
import java.util.*;

/**
 * 数据库服务类
 */
@Service
public class DatabaseService {

    /**
     * 执行SQL语句
     */
    public DatabaseResponse executeSQL(DatabaseRequest request) {
        DruidDataSource dataSource = null;
        Connection connection = null;
        Statement statement = null;
        ResultSet resultSet = null;

        try {
            // 创建动态数据源
            dataSource = createDataSource(request.getUrl(), request.getUsername(), request.getPassword());
            connection = dataSource.getConnection();
            statement = connection.createStatement();

            String sql = request.getSql().trim();

            // 判断SQL类型
            if (isQuerySQL(sql)) {
                // 查询操作
                resultSet = statement.executeQuery(sql);
                List<Map<String, Object>> data = resultSetToList(resultSet);
                DatabaseResponse response = new DatabaseResponse(true, "查询成功", data);
                response.setRowsAffected(data.size());
                return response;
            } else {
                // 更新操作（INSERT、UPDATE、DELETE等）
                int rowsAffected = statement.executeUpdate(sql);
                DatabaseResponse response = new DatabaseResponse(true, "执行成功");
                response.setRowsAffected(rowsAffected);
                return response;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new DatabaseResponse(false, "执行失败: " + e.getMessage());
        } finally {
            // 关闭资源
            closeResources(resultSet, statement, connection, dataSource);
        }
    }

    /**
     * 创建数据源
     */
    private DruidDataSource createDataSource(String url, String username, String password) {
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setInitialSize(1);
        dataSource.setMinIdle(1);
        dataSource.setMaxActive(5);
        dataSource.setMaxWait(60000);
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);
        dataSource.setTestWhileIdle(true);
        dataSource.setValidationQuery("SELECT 1");
        return dataSource;
    }

    /**
     * 判断是否为查询SQL
     */
    private boolean isQuerySQL(String sql) {
        String upperSQL = sql.toUpperCase();
        return upperSQL.startsWith("SELECT") || upperSQL.startsWith("SHOW") || upperSQL.startsWith("DESC");
    }

    /**
     * 将ResultSet转换为List<Map>
     */
    private List<Map<String, Object>> resultSetToList(ResultSet rs) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();

        while (rs.next()) {
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= columnCount; i++) {
                String columnName = metaData.getColumnLabel(i);
                Object value = rs.getObject(i);
                row.put(columnName, value);
            }
            list.add(row);
        }
        return list;
    }

    /**
     * 关闭资源
     */
    private void closeResources(ResultSet rs, Statement stmt, Connection conn, DruidDataSource dataSource) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            if (stmt != null) stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            if (dataSource != null) dataSource.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
