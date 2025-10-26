package top.codeflux.mysqlapi.request;

/**
 * 数据库请求对象
 */
public class DatabaseRequest {
    private String url;
    private String username;
    private String password;
    private String sql;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSql() {
        return sql;
    }

    public void setSql(String sql) {
        this.sql = sql;
    }

    @Override
    public String toString() {
        return "DatabaseRequest{" +
                "url='" + url + '\'' +
                ", username='" + username + '\'' +
                ", password='******'" +
                ", sql='" + sql + '\'' +
                '}';
    }
}
