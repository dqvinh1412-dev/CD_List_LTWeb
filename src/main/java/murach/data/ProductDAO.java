package murach.data;

import murach.business.Product;
import org.postgresql.ds.PGSimpleDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    public List<Product> findAll() throws SQLException {
        String sql = "SELECT code, description, price FROM product ORDER BY displayorder";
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
        String sql = "SELECT code, description, price FROM product WHERE code = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? readProduct(rows) : null;
            }
        }
    }

    private Product readProduct(ResultSet row) throws SQLException {
        return new Product(row.getString("code"), row.getString("description"),
                row.getDouble("price"));
    }

    private Connection openConnection() throws SQLException {
        String user = System.getenv("CD_DB_USER");
        String password = System.getenv("CD_DB_PASSWORD");
        if (user == null || password == null) {
            throw new SQLException("Set CD_DB_USER and CD_DB_PASSWORD before starting Tomcat.");
        }
        String url = System.getenv().getOrDefault("CD_DB_URL",
                "jdbc:postgresql://127.0.0.1:5432/cd_list");
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(url);
        return dataSource.getConnection(user, password);
    }
}
