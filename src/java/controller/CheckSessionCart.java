package controller;

import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "CheckSessionCart", urlPatterns = {"/CheckSessionCart"})
public class CheckSessionCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        if (user != null) {
            ArrayList<Cart> sessionCarts = (ArrayList<Cart>) request.getSession().getAttribute("sessionCart");
            if (sessionCarts != null) {
                Session session = HibernateUtil.getsessionFactory().openSession();
                Transaction tr = session.beginTransaction();

                Criteria c1 = session.createCriteria(Cart.class);
                c1.add(Restrictions.eq("user", user));
                for (Cart sessionCart : sessionCarts) {
                    Product product = (Product) session.get(Product.class, sessionCart.getProduct().getId());
                    c1.add(Restrictions.eq("product", sessionCart.getProduct()));

                    if (c1.list().isEmpty()) { //product not available in same product id

                        sessionCart.setUser(user);
                        session.save(sessionCart);
                        tr.commit();
                        responseObject.addProperty("status", true);
                        responseObject.addProperty("message", "Product successfuly added to cart");

                    } else {
                        Cart dbCart = (Cart) c1.uniqueResult();
                        int newQy = sessionCart.getQty() + dbCart.getQty();
                        if (newQy <= product.getQty()) {
                            dbCart.setQty(newQy);
                            dbCart.setUser(user);
                            session.update(dbCart);
                            tr.commit();
                        }
                        responseObject.addProperty("message", "Oops insufficient product quantity!");
                    }
                }
                request.getSession().setAttribute("sessionCart", null);
            }
        }
    }

}
