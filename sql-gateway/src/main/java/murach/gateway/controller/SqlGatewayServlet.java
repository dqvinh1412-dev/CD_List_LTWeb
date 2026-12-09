package murach.gateway.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import murach.gateway.data.SqlGatewayDAO;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/gateway")
public class SqlGatewayServlet extends HttpServlet {
    private final SqlGatewayDAO gateway = new SqlGatewayDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("sql", "SELECT * FROM users;");
        showPage(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String sql = request.getParameter("sql");
        request.setAttribute("sql", sql);

        if (sql == null || sql.trim().isEmpty()) {
            request.setAttribute("error", "Enter an SQL statement.");
        } else {
            try {
                request.setAttribute("result", gateway.execute(sql));
            } catch (SQLException e) {
                String state = e.getSQLState();
                if (state != null && (state.startsWith("08") || state.startsWith("28")
                        || state.equals("3D000"))) {
                    request.setAttribute("error", "Could not connect to the practice database.");
                } else {
                    request.setAttribute("error", e.getMessage());
                }
            }
        }
        showPage(request, response);
    }

    private void showPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/gateway.jsp").forward(request, response);
    }
}
