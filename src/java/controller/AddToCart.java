package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Cart;
import hibernate.HibernateUtil;
import hibernate.Product;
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
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "AddToCart", urlPatterns = {"/AddToCart"})
public class AddToCart extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        String prId = request.getParameter("prId");
        String qty = request.getParameter("qty");

        if (!Util.isInteger(prId)) {
            responseObject.addProperty("message", "Invalid product Id");
        } else if (!Util.isInteger(qty)) {
            responseObject.addProperty("message", "Invalid product quantity");
        } else {

            //add cart process
            Session session = HibernateUtil.getsessionFactory().openSession();
            Transaction tr = session.beginTransaction();

            Product product = (Product) session.get(Product.class, Integer.valueOf(prId));

            if (product == null) {
                responseObject.addProperty("message", "Product not found");
            } else {

                User user = (User) request.getSession().getAttribute("user");
                if (user != null) { //add product to db cart
                    Criteria c1 = session.createCriteria(Cart.class);
                    c1.add(Restrictions.eq("user", user));
                    c1.add(Restrictions.eq("product", product));

                    if (c1.list().isEmpty()) { //product not available in same product id

                        if (Integer.parseInt(qty) <= product.getQty()) { //product quantity available

                            //qty <= product.qty
                            Cart cart = new Cart();
                            cart.setQty(Integer.parseInt(qty));
                            cart.setUser(user);
                            cart.setProduct(product);
                            session.save(cart);
                            tr.commit();
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Product successfuly added to cart");

                        } else {
                            responseObject.addProperty("message", "Oops insufficient product quantity! 1");
                        }
                    } else {
                        Cart cart = (Cart) c1.uniqueResult();
                        int newQty = cart.getQty() + Integer.parseInt(qty);
                        if (product.getQty() >= newQty) {
                            cart.setQty(newQty);
                            session.update(cart);
                            tr.commit();
                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Product cart successfuly updated");
                        } else {
                            responseObject.addProperty("message", "Oops insufficient product quantity! 2");
                        }
                    }
                } else {//add product to session cart
                    HttpSession ses = request.getSession();

                    if (ses.getAttribute("sessionCart") == null) {//sessionCart not available in the session
                        if (Integer.parseInt(qty) <= product.getQty()) {

                            List<Cart> sessCarts = new ArrayList<>();
                            Cart cart = new Cart();
                            cart.setQty(Integer.parseInt(qty));
                            cart.setUser(null);
                            cart.setProduct(product);
                            sessCarts.add(cart);

                            request.getSession().setAttribute("sessionCart", sessCarts);

                            responseObject.addProperty("status", true);
                            responseObject.addProperty("message", "Product added to the cart");
                        } else {
                            responseObject.addProperty("message", "Oops insufficient product quantity! 3");

                        }
                    } else {
                        ArrayList<Cart> sessionList = (ArrayList<Cart>) ses.getAttribute("sessionCart");
                        Cart foundedCart = null;
                        for (Cart cart : sessionList) {
                            if (cart.getProduct().getId() == product.getId()) {
                                foundedCart = cart;
                                break;
                            }
                        }

                        if (foundedCart != null) {
                            int newQty = foundedCart.getProduct().getQty() + Integer.parseInt(qty);
                            if (newQty <= product.getQty()) {
                                foundedCart.setUser(null);
                                foundedCart.setQty(newQty);
                                responseObject.addProperty("status", true);
                                responseObject.addProperty("message", "Product cart updated");
                            } else {
                                responseObject.addProperty("message", "Oops insufficient product quantity! 4");
                            }
                        } else {
                            if (Integer.parseInt(qty) <= product.getQty()) {
                                foundedCart = new Cart();
                                foundedCart.setQty(Integer.parseInt(qty));
                                foundedCart.setUser(null);
                                foundedCart.setProduct(product);
                                sessionList.add(foundedCart);
                                responseObject.addProperty("status", true);
                                responseObject.addProperty("message", "Product added to the cart");
                            } else {
                                responseObject.addProperty("message", "Oops insufficient product quantity!  5");
                            }
                        }
                    }
                }
            }
        }

        //add cart process-end
        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

}
