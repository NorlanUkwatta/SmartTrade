package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Address;
import hibernate.City;
import hibernate.HibernateUtil;
import hibernate.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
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
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "MyAccount", urlPatterns = {"/MyAccount"})
public class MyAccount extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession httpSession = request.getSession(false);
        if (httpSession != null && httpSession.getAttribute("user") != null) {
            User user = (User) httpSession.getAttribute("user");
            JsonObject responseObject = new JsonObject();
            responseObject.addProperty("firstName", user.getFirst_name());
            responseObject.addProperty("lastName", user.getLast_name());
            responseObject.addProperty("password", user.getPassword());
            
            String since = new SimpleDateFormat("MMM-yyyy").format(user.getCreated_at());
            responseObject.addProperty("since", since);
            
            Gson gson = new Gson();
            
            Session session = HibernateUtil.getsessionFactory().openSession();
            Criteria criteria = session.createCriteria(Address.class);
            criteria.add(Restrictions.eq("user", user));
            if (!criteria.list().isEmpty()) {
                List<Address> addressList = criteria.list();                
                responseObject.add("addressList", gson.toJsonTree(addressList));
            }
            
            String toJson = gson.toJson(responseObject);
            response.setContentType("application/json");
            response.getWriter().write(toJson);
        }
        
    }
    
    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject userData = gson.fromJson(request.getReader(), JsonObject.class);
        
        String firstName = userData.get("firstName").getAsString();
        String lastName = userData.get("lastName").getAsString();
        String lineOne = userData.get("lineOne").getAsString();
        String lineTwo = userData.get("lineTwo").getAsString();
        String postalCode = userData.get("postalCode").getAsString();
        Integer cityId = userData.get("cityId").getAsInt();
        String currentPassword = userData.get("currentPassword").getAsString();
        String newPassword = userData.get("newPassword").getAsString();
        String confirmPassword = userData.get("confirmPassword").getAsString();
        
        JsonObject responseObject = new JsonObject();
        
        responseObject.addProperty("status", Boolean.FALSE);
        
        if (firstName.isEmpty()) {
            responseObject.addProperty("message", "First name cannot be empty!");
        } else if (lastName.isEmpty()) {
            responseObject.addProperty("message", "Last name cannot be empty!");
        } else if (lineOne.isEmpty()) {
            responseObject.addProperty("message", "lineOne cannot be empty!");
        } else if (lineTwo.isEmpty()) {
            responseObject.addProperty("message", "lineTwo cannot be empty!");
        } else if (postalCode.isEmpty()) {
            responseObject.addProperty("message", "postalCode cannot be empty!");
        } else if (!Util.isCodeValid(postalCode)) {
            responseObject.addProperty("message", "invalid postalCode!");
        } else if (cityId == 0) {
            responseObject.addProperty("message", "cityId cannot be empty!");
        } else if (currentPassword.isEmpty()) {
            responseObject.addProperty("message", "current password cannot be empty!");
        } else if (newPassword.isEmpty()) {
            responseObject.addProperty("message", "new password cannot be empty!");
        } else if (newPassword.equals(currentPassword)) {
            responseObject.addProperty("message", "new password and current password cannot be the same !");
        } else if (!Util.isPasswordValid(newPassword)) {
            responseObject.addProperty("message", "Password must contain at least uppercase, lowercase, number, special character and to be eight characters!");
        } else if (confirmPassword.isEmpty()) {
            responseObject.addProperty("message", "confirm passwrod cannot be empty!");
        } else if (!confirmPassword.equals(newPassword)) {
            responseObject.addProperty("message", "New password and confirm password not matched. Please check!");
        } else {
            HttpSession session = request.getSession();
            if (session.getAttribute("user") != null) {
                User userSession = (User) session.getAttribute("user");//keep the session in User type

                Session ses = HibernateUtil.getsessionFactory().openSession();
                Criteria criteria = ses.createCriteria(User.class);
                criteria.add(Restrictions.eq("email", userSession.getEmail()));//session user

                if (!criteria.list().isEmpty()) {
                    User user = (User) criteria.list().get(0);//db user
                    user.setFirst_name(firstName);
                    user.setLast_name(lastName);
                    if (!confirmPassword.isEmpty()) {
                        user.setPassword(confirmPassword);
                    } else {
                        user.setPassword(currentPassword);
                    }
                    
                    City city = (City) ses.load(City.class, cityId);//primary key search
                    Address address = new Address();
                    address.setLine_one(lineOne);
                    address.setLine_two(lineTwo);
                    address.setPostalCode(postalCode);
                    address.setCity(city);
                    address.setUser(user);

                    //update the session
                    session.setAttribute("user", user);
                    
                    ses.merge(user);//updating (if use update instead of merge it can be isuue with proxy)
                    ses.save(address);
                    
                    ses.beginTransaction().commit();
                    responseObject.addProperty("status", Boolean.TRUE);
                    responseObject.addProperty("message", "Profile details updated successfully!");
                    ses.close();
                }
                
            }
        }
        
        String responseText = gson.toJson(responseObject);
        response.setContentType("application/json");
        response.getWriter().write(responseText);
        
    }
    
}
