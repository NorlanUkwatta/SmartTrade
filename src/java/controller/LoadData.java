package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Color;
import hibernate.HibernateUtil;
import hibernate.Model;
import hibernate.Product;
import hibernate.Quality;
import hibernate.Status;
import hibernate.Storage;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;

@WebServlet(name = "LoadData", urlPatterns = {"/LoadData"})
public class LoadData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        Session session = HibernateUtil.getsessionFactory().openSession();

        JsonObject resposeObject = new JsonObject();
        resposeObject.addProperty("status", false);

        //get brand entity
        Criteria c1 = session.createCriteria(Brand.class);
        List<Brand> brandList = c1.list();

        //get model entity
        Criteria c2 = session.createCriteria(Model.class);
        List<Model> modelList = c2.list();

        //get quality entity
        Criteria c3 = session.createCriteria(Quality.class);
        List<Quality> qualityList = c3.list();

        //get color entity
        Criteria c4 = session.createCriteria(Color.class);
        List<Color> colorList = c4.list();

        //get storage entity
        Criteria c5 = session.createCriteria(Storage.class);
        List<Storage> storageList = c5.list();

        //get product entity
        Criteria c6 = session.createCriteria(Product.class);
        c6.addOrder(Order.desc("id"));
        Status status = (Status) session.get(Status.class, 2); //get active products 2 = active
        c6.add(Restrictions.eq("status", status));

        resposeObject.addProperty("allProductCount", c6.list().size());

        c6.setFirstResult(0);
        c6.setMaxResults(6);

        List<Product> productList = c6.list();
        for (Product product : productList) {
            product.setUser(null);
        }

        session.close();

        Gson gson = new Gson();
        resposeObject.add("brandList", gson.toJsonTree(brandList));
        resposeObject.add("modelList", gson.toJsonTree(modelList));
        resposeObject.add("qualityList", gson.toJsonTree(qualityList));
        resposeObject.add("colorList", gson.toJsonTree(colorList));
        resposeObject.add("storageList", gson.toJsonTree(storageList));
        resposeObject.add("productList", gson.toJsonTree(productList));

        resposeObject.addProperty("status", true);

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(resposeObject));
    }

}
