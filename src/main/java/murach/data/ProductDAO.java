package murach.data;

import com.mysql.cj.jdbc.MysqlDataSource;
import murach.business.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    public List<Product> findAll() throws SQLException {
        String sql = "SELECT Code, Description, Price FROM Product ORDER BY DisplayOrder";
        List<Product> products = new ArrayList<>();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                products.add(readProduct(rows));
            }
        }
        return products;
    }

    public Product findByCode(String code) throws SQLException {
        String sql = "SELECT Code, Description, Price FROM Product WHERE Code = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? readProduct(rows) : null;
            }
        }
    }

    private Product readProduct(ResultSet row) throws SQLException {
        return new Product(row.getString("Code"), row.getString("Description"),
                row.getDouble("Price"));
    }

    private Connection openConnection() throws SQLException {
        String user = System.getenv("CD_DB_USER");
        String password = System.getenv("CD_DB_PASSWORD");
        if (user == null || password == null) {
            throw new SQLException("Set CD_DB_USER and CD_DB_PASSWORD before starting Tomcat.");
        }
        String url = System.getenv().getOrDefault("CD_DB_URL",
                "jdbc:mysql://127.0.0.1:3306/cd_list");
        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setURL(url);
        return dataSource.getConnection(user, password);
    }
}
