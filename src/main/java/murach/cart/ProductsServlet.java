package murach.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import murach.data.ProductDAO;

import java.io.IOException;
import java.sql.SQLException;

public class ProductsServlet extends HttpServlet {
    private final ProductDAO products = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("products", products.findAll());
        } catch (SQLException e) {
            throw new ServletException("Could not load the CD list.", e);
        }
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
