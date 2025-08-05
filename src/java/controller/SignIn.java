package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "SignIn", urlPatterns = {"/SignIn"})
public class SignIn extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject signIn = gson.fromJson(request.getReader(), JsonObject.class);

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        String email = signIn.get("email").getAsString();
        String password = signIn.get("password").getAsString();

        if (email.isEmpty()) {
            responseObject.addProperty("message", "Email cannot be empty!");
        } else if (!Util.isEmailValid(email)) {
            responseObject.addProperty("message", "Please enter valid email!");
        } else if (password.isEmpty()) {
            responseObject.addProperty("message", "Password cannot be empty!");
        } else {

            Session session = HibernateUtil.getsessionFactory().openSession();
            Criteria criteria = session.createCriteria(User.class);
            criteria.add(Restrictions.eq("email", email));
            criteria.add(Restrictions.eq("password", password));

            if (criteria.list().isEmpty()) {
                responseObject.addProperty("message", "Invalid credentials!");
            } else {
                User u = (User) criteria.list().get(0);

                //session management
                HttpSession httpSession = request.getSession();
                //session management

                responseObject.addProperty("status", true);

                if (!u.getVerification().equals("Verified")) {

                    httpSession.setAttribute("email", email);
                    responseObject.addProperty("message", "1");//1 - not verified

                } else {
                    httpSession.setAttribute("user", u);
                    responseObject.addProperty("message", "2");//2 - verified
                }
            }

            session.close();
        }

        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);

    }

//    @Override
//    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//        JsonObject responseObject = new JsonObject();
//        responseObject.addProperty("status", false);
//
//        if (request.getSession().getAttribute("email") != null || request.getSession().getAttribute("user") != null) {
//            responseObject.addProperty("status", true);
//            responseObject.addProperty("message", "1");
//        } else {
//            responseObject.addProperty("message", "2");
//        }
//
//        Gson gson = new Gson();
//        String toJson = gson.toJson(responseObject);
//        response.setContentType("applicaiton/json");
//        response.getWriter().write(toJson);
//
//    }

}
