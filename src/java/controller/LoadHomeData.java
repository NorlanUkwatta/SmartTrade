package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.HibernateUtil;
import hibernate.Product;
import hibernate.Status;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadHomeData", urlPatterns = {"/LoadHomeData"})
public class LoadHomeData extends HttpServlet {

    private static final Integer ACTIVE_STATUS = 2;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Gson gson = new Gson();
        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", true);

        Session session = HibernateUtil.getsessionFactory().openSession();

        Criteria c1 = session.createCriteria(Brand.class);
        List<Brand> brandList = c1.list();
        responseObject.add("brandList", gson.toJsonTree(brandList));

        Criteria c2 = session.createCriteria(Product.class);
        c2.addOrder(Order.desc("id"));
        c2.setFirstResult(0);
        c2.setMaxResults(8);
        
        Status status = (Status) session.get(Status.class, LoadHomeData.ACTIVE_STATUS);
        c2.add(Restrictions.eq("status", status));
        
        List<Product> productList = c2.list();
        for (Product product : productList) {
            product.setUser(null);
        }
        responseObject.add("productList", gson.toJsonTree(productList));

        response.setContentType("application/json");
        String toJson = gson.toJson(responseObject);
        response.getWriter().write(toJson);

    }

}
