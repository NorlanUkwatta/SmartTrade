package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadCartItems", urlPatterns = {"/LoadCartItems"})
public class LoadCartItems extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        User user = (User) request.getSession().getAttribute("user");

        if (user != null) { //db cart
            Session session = HibernateUtil.getsessionFactory().openSession();
            Criteria c1 = session.createCriteria(Cart.class);
            c1.add(Restrictions.eq("user", user));
            List<Cart> cartList = c1.list();
            if (cartList.isEmpty()) {
                responseObject.addProperty("message", "Cart is empty!");

            } else {
                for (Cart cart : cartList) {
                    cart.getProduct().setUser(null);
                    cart.setUser(null);
                }

                session.close();
                responseObject.addProperty("status", true);
                responseObject.addProperty("message", "Cart items successfuly loaded");
                responseObject.add("cartItems", gson.toJsonTree(cartList));
            }

        } else { //session cart
            ArrayList<Cart> sessionCarts = (ArrayList<Cart>) request.getSession().getAttribute("sessionCart");
            if (sessionCarts != null) {
                if (sessionCarts.isEmpty()) {
                    responseObject.addProperty("message", "Cart is empty!");
                } else {

                    for (Cart sessionCart : sessionCarts) {
                        sessionCart.getProduct().setUser(null);
                        sessionCart.setUser(null);
                    }

                    responseObject.addProperty("status", true);
                    responseObject.addProperty("message", "Cart items successfuly loaded");
                    responseObject.add("cartItems", gson.toJsonTree(sessionCarts));
                }
            } else {
                responseObject.addProperty("message", "Cart is empty!");
            }
        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

}
