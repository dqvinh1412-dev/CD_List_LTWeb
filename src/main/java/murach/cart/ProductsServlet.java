package murach.cart;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import murach.business.Product;
import murach.data.ProductIO;

import java.io.IOException;
import java.util.ArrayList;

public class ProductsServlet extends HttpServlet {
    private String path;

    @Override
    public void init() throws ServletException {
        path = getServletContext().getRealPath("/WEB-INF/products.txt");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ArrayList<Product> products = ProductIO.getProducts(path);
        request.getSession().setAttribute("products", products);
        getServletContext().getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
