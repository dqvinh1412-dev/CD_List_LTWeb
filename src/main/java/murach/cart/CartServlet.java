package murach.cart;

import murach.business.Cart;
import murach.business.LineItem;
import murach.business.Product;
import murach.data.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

public class CartServlet extends HttpServlet {
    private final ProductDAO products = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "shop";
        }

        if (action.equals("remove")) {
            HttpSession session = request.getSession();
            synchronized (session.getId().intern()) {
                Cart cart = (Cart) session.getAttribute("cart");
                if (cart != null) {
                    cart.updateItem(request.getParameter("productCode"), 0);
                    session.setAttribute("cart", cart);
                }
            }
            getServletContext().getRequestDispatcher("/cart.jsp").forward(request, response);
            return;
        }

        String productCode = request.getParameter("productCode");
        if (productCode != null) {
            final Object lock = request.getSession().getId().intern();
            synchronized (lock) {
                HttpSession session = request.getSession();
                Cart cart = (Cart) session.getAttribute("cart");
                if (cart == null) {
                    cart = new Cart();
                }

                Product product = findProduct(productCode);
                if (product != null) {
                    cart.addItem(new LineItem(product, 1));
                }
                session.setAttribute("cart", cart);
            }
            action = "cart";
        }

        String url = "/loadProducts";
        if (action.equals("cart")) {
            url = "/cart.jsp";
        } else if (action.equals("checkout")) {
            url = "/checkout.jsp";
        }

        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String productCode = request.getParameter("productCode");
        String quantityString = request.getParameter("quantity");
        int quantity = 1;

        if (quantityString != null) {
            try {
                quantity = Integer.parseInt(quantityString);
            } catch (NumberFormatException e) {
                quantity = 0;
            }

            if (quantity < 0) {
                quantity = 0;
            }
        }

        final Object lock = request.getSession().getId().intern();
        synchronized (lock) {
            HttpSession session = request.getSession();
            Cart cart = (Cart) session.getAttribute("cart");
            if (cart == null) {
                cart = new Cart();
            }

            if (quantityString == null) {
                Product product = findProduct(productCode);
                if (product != null) {
                    cart.addItem(new LineItem(product, 1));
                }
            } else {
                cart.updateItem(productCode, quantity);
            }
            session.setAttribute("cart", cart);
        }
        getServletContext().getRequestDispatcher("/cart.jsp").forward(request, response);
    }

    private Product findProduct(String code) throws ServletException {
        if (code == null) {
            return null;
        }
        try {
            return products.findByCode(code);
        } catch (SQLException e) {
            throw new ServletException("Could not load the selected CD.", e);
        }
    }
}
