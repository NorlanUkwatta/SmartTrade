package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.Cart;
import hibernate.City;
import hibernate.DeliveryType;
import hibernate.HibernateUtil;
import hibernate.OrderItems;
import hibernate.OrderStatus;
import hibernate.Orders;
import hibernate.Product;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.PayHere;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "CheckOut", urlPatterns = {"/CheckOut"})
public class CheckOut extends HttpServlet {

    private static final int SELECTOR_DEFAULT_VALUE = 0;
    private static final int ORDER_PENDING = 5;
    private static final int WITHIN_COLOMBO = 1;
    private static final int OUT_OF_COLOMBO = 2;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject requestObject = gson.fromJson(request.getReader(), JsonObject.class);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        boolean isCurrentAddress = requestObject.get("isCurrentAffress").getAsBoolean();
        String firstName = requestObject.get("firstName").getAsString();
        String lastName = requestObject.get("lastName").getAsString();
        String citySelect = requestObject.get("citySelect").getAsString();
        String lineOne = requestObject.get("lineOne").getAsString();
        String lineTwo = requestObject.get("lineTwo").getAsString();
        String postalCode = requestObject.get("postalCode").getAsString();
        String mobile = requestObject.get("mobile").getAsString();

        System.out.println(isCurrentAddress);

        Session session = HibernateUtil.getsessionFactory().openSession();
        Transaction tr = session.beginTransaction();

        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            responseObject.addProperty("message", "Session expired! Please log in");
        } else {
            if (isCurrentAddress) {
                Criteria c1 = session.createCriteria(Address.class);
                c1.add(Restrictions.eq("user", user));
                c1.addOrder(Order.desc("id"));
                if (c1.list().isEmpty()) {
                    responseObject.addProperty("message", "Your current address is not found!");
                } else {
                    Address address = (Address) c1.list().get(0);
                    processCheckOut(session, tr, user, address, responseObject);
                }
            } else {
                if (firstName.isEmpty()) {
                    responseObject.addProperty("message", "first name required");
                } else if (lastName.isEmpty()) {
                    responseObject.addProperty("message", "last name required");
                } else if (!Util.isInteger(citySelect)) {
                    responseObject.addProperty("message", "invalid city");
                } else if (Integer.parseInt(citySelect) == CheckOut.SELECTOR_DEFAULT_VALUE) {
                    responseObject.addProperty("message", "Select city");
                } else {
                    City city = (City) session.get(City.class, Integer.valueOf(citySelect));
                    if (city == null) {
                        responseObject.addProperty("message", "invalid city name");
                    } else if (lineOne.isEmpty()) {
                        responseObject.addProperty("message", "line one required");
                    } else if (lineTwo.isEmpty()) {
                        responseObject.addProperty("message", "line two required");
                    } else if (postalCode.isEmpty()) {
                        responseObject.addProperty("message", "postal code required");
                    } else if (!Util.isCodeValid(postalCode)) {
                        responseObject.addProperty("message", "Invalid postal code");
                    } else if (mobile.isEmpty()) {
                        responseObject.addProperty("message", "mobile required");
                    } else if (!Util.isMobileValid(mobile)) {
                        responseObject.addProperty("message", "Invalid mobile");
                    } else {

                        Address address = new Address();
                        address.setFirstName(firstName);
                        address.setLastName(lastName);
                        address.setLine_one(lineOne);
                        address.setLine_two(lineTwo);
                        address.setPostalCode(postalCode);
                        address.setCity(city);
                        address.setUser(user);

                        session.save(address);

                        processCheckOut(session, tr, user, address, responseObject);

                        responseObject.addProperty("message", "Success");
                        responseObject.addProperty("status", true);
                    }
                }
            }
        }

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);
    }

    private void processCheckOut(Session session, Transaction transaction, User user, Address address, JsonObject responseObject) {
        try {

            Orders orders = new Orders();
            orders.setAddress(address);
            orders.setCreated_at(new Date());
            orders.setUser(user);

            int orderId = (int) session.save(orders);

            Criteria c1 = session.createCriteria(Cart.class);
            c1.add(Restrictions.eq("user", user));
            List<Cart> cartList = c1.list();

            OrderStatus orderStatus = (OrderStatus) session.get(OrderStatus.class, CheckOut.ORDER_PENDING);
            DeliveryType withinColombo = (DeliveryType) session.get(DeliveryType.class, CheckOut.WITHIN_COLOMBO);
            DeliveryType outOfColombo = (DeliveryType) session.get(DeliveryType.class, CheckOut.OUT_OF_COLOMBO);

            double amount = 0;
            String items = "";

            for (Cart cart : cartList) {
                amount += cart.getQty() * cart.getProduct().getPrice();
                OrderItems orderItems = new OrderItems();

                if (address.getCity().getName().equals("Colombo")) {
                    amount += withinColombo.getPrice();
                    orderItems.setDeliveryType(withinColombo);
                } else {
                    amount += outOfColombo.getPrice();
                    orderItems.setDeliveryType(outOfColombo);
                }

                items += cart.getProduct().getTitle() + " x " + cart.getQty() + ", ";

                Product product = cart.getProduct();
                orderItems.setOrderStatus(orderStatus);
                orderItems.setOrders(orders);
                orderItems.setProduct(product);
                orderItems.setQty(cart.getQty());

                session.save(orderItems);

                //update product qty
                product.setQty(product.getQty() - cart.getQty());
                session.update(product);

                //delete cart item
                session.delete(cart);

            }

            //payhere process
            String merahantID = "1231520";
            String merchantSecret = "MTEwOTk2Nzc2NTI4MzM5MjIwMzkyOTQyNzQxMzY3MzAwMzEzOTA3Mg==";
            String orderID = "#000" + orderId;
            String currency = "LKR";
            String formattedAmount = new DecimalFormat("0.00").format(amount);
            String merchantSecretMD5 = PayHere.generateMd5(merchantSecret);
            String hash = PayHere.generateMd5(merahantID + orderID + formattedAmount + currency + merchantSecretMD5);

            JsonObject payHereJson = new JsonObject();
            payHereJson.addProperty("sandbox", true);
            payHereJson.addProperty("merchant_id", merahantID);
            payHereJson.addProperty("return_url", "");
            payHereJson.addProperty("cancel_url", "");
            payHereJson.addProperty("notify_url", "https://7dfff6c24a38.ngrok-free.app/SmartTrade/VerifyPayments");
            payHereJson.addProperty("order_id", orderID);
            payHereJson.addProperty("items", items);
            payHereJson.addProperty("amount", formattedAmount);
            payHereJson.addProperty("currency", currency);
            payHereJson.addProperty("hash", hash);
            payHereJson.addProperty("first_name", address.getUser().getFirst_name());
            payHereJson.addProperty("last_name", address.getUser().getLast_name());
            payHereJson.addProperty("email", user.getEmail());
            payHereJson.addProperty("phone", address.getMobile()); //senders details
            payHereJson.addProperty("address", address.getLine_one() + ", " + address.getLine_two());
            payHereJson.addProperty("city", address.getCity().getName());
            payHereJson.addProperty("country", "Sri Lanka");

            responseObject.addProperty("status", true);
            responseObject.addProperty("message", "Checkout complete");
            responseObject.add("payherejson", new Gson().toJsonTree(payHereJson));

            transaction.commit();
            session.close();

        } catch (Exception e) {
            transaction.rollback();
        }
    }

}
