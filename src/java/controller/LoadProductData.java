package controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import hibernate.Brand;
import hibernate.Color;
import hibernate.HibernateUtil;
import hibernate.Model;
import hibernate.Quality;
import hibernate.Storage;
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

@WebServlet(name = "LoadProductData", urlPatterns = {"/LoadProductData"})
public class LoadProductData extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        //search brands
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

        session.close();

        Gson gson = new Gson();
        resposeObject.add("brandList", gson.toJsonTree(brandList));
        resposeObject.add("modelList", gson.toJsonTree(modelList));
        resposeObject.add("qualityList", gson.toJsonTree(qualityList));
        resposeObject.add("colorList", gson.toJsonTree(colorList));
        resposeObject.add("storageList", gson.toJsonTree(storageList));

        resposeObject.addProperty("status", true);

        response.setContentType("application/json");
        response.getWriter().write(gson.toJson(resposeObject));

    }

}
