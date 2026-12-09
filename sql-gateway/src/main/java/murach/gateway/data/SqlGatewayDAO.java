package murach.gateway.data;

import murach.gateway.model.SqlResult;
import org.postgresql.ds.PGSimpleDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqlGatewayDAO {
    public SqlResult execute(String sql) throws SQLException {
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(5);
            statement.setMaxRows(100);
            if (!statement.execute()) {
                return SqlResult.update(statement.getUpdateCount());
            }
            try (ResultSet rows = statement.getResultSet()) {
                return readTable(rows);
            }
        }
    }

    private SqlResult readTable(ResultSet resultSet) throws SQLException {
        ResultSetMetaData metadata = resultSet.getMetaData();
        int columnCount = metadata.getColumnCount();
        List<String> columns = new ArrayList<>();
        List<List<String>> rows = new ArrayList<>();

        for (int column = 1; column <= columnCount; column++) {
            columns.add(metadata.getColumnLabel(column));
        }
        while (resultSet.next()) {
            List<String> row = new ArrayList<>();
            for (int column = 1; column <= columnCount; column++) {
                row.add(resultSet.getString(column));
            }
            rows.add(row);
        }
        return SqlResult.table(columns, rows);
    }

    private Connection openConnection() throws SQLException {
        String user = System.getenv("GATEWAY_DB_USER");
        String password = System.getenv("GATEWAY_DB_PASSWORD");
        if (user == null || password == null) {
            throw new SQLException("Set GATEWAY_DB_USER and GATEWAY_DB_PASSWORD before starting Tomcat.");
        }
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        String port = System.getenv().getOrDefault("GATEWAY_DB_PORT", "5432");
        String url = System.getenv().getOrDefault("GATEWAY_DB_URL",
                "jdbc:postgresql://127.0.0.1:" + port + "/sql_gateway");
        dataSource.setUrl(url);
        dataSource.setConnectTimeout(5);
        return dataSource.getConnection(user, password);
    }
}
