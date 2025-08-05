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
import hibernate.User;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import model.Util;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;

@MultipartConfig // recieving multipart data (lot of data inside of a form)
@WebServlet(name = "SaveProduct", urlPatterns = {"/SaveProduct"})
public class SaveProduct extends HttpServlet {

    private static final int PENDING_STATUS_ID = 1;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String brandId = request.getParameter("brandId");
        String modelId = request.getParameter("modelId");
        String title = request.getParameter("title");
        String description = request.getParameter("description");
        String storageId = request.getParameter("storageId");
        String colorId = request.getParameter("colorId");
        String conditionId = request.getParameter("conditionId");
        String price = request.getParameter("price");
        String qty = request.getParameter("qty");

        //image uploading
        Part img1 = request.getPart("image1");
        Part img2 = request.getPart("image2");
        Part img3 = request.getPart("image3");
        //image uploading

        JsonObject responseObject = new JsonObject();
        responseObject.addProperty("status", false);

        Session session = HibernateUtil.getsessionFactory().openSession();

        //validation
        if (request.getSession().getAttribute("user") == null) {
            responseObject.addProperty("message", "User not found. Please sign in!");
        } else if (!Util.isInteger(brandId)) {
            responseObject.addProperty("message", "Invalid brand!");
        } else if (Integer.parseInt(brandId) == 0) {
            responseObject.addProperty("message", "Please select a brand!");
        } else if (!Util.isInteger(modelId)) {
            responseObject.addProperty("message", "Invalid model!");
        } else if (Integer.parseInt(modelId) == 0) {
            responseObject.addProperty("message", "Please select a model!");
        } else if (title.isEmpty()) {
            responseObject.addProperty("message", "Please give a title!");
        } else if (description.isEmpty()) {
            responseObject.addProperty("message", "Please give a description!");
        } else if (!Util.isInteger(storageId)) {
            responseObject.addProperty("message", "Invalid storage!");
        } else if (Integer.parseInt(storageId) == 0) {
            responseObject.addProperty("message", "Please select a storage!");
        } else if (!Util.isInteger(colorId)) {
            responseObject.addProperty("message", "Invalid color!");
        } else if (Integer.parseInt(colorId) == 0) {
            responseObject.addProperty("message", "Please select a color!");
        } else if (!Util.isInteger(conditionId)) {
            responseObject.addProperty("message", "Invalid condition!");
        } else if (Integer.parseInt(conditionId) == 0) {
            responseObject.addProperty("message", "Please select a condition!");
        } else if (!Util.isDouble(price)) {
            responseObject.addProperty("message", "Invalid price!");
        } else if (Double.parseDouble(qty) < 0) {
            responseObject.addProperty("message", "Invalid qty!");
        } else if (!Util.isInteger(qty)) {
            responseObject.addProperty("message", "Invalid qty!");
        } else if (img1.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Please upload the image 1!");
        } else if (img2.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Please upload the image 2!");
        } else if (img3.getSubmittedFileName() == null) {
            responseObject.addProperty("message", "Please upload the image 3!");
        } else {

            //using get instead of load because if there is no object it's returns null(load returns object not found error)
            Brand brand = (Brand) session.get(Brand.class, Integer.valueOf(brandId));
            if (brand == null) {
                responseObject.addProperty("message", "Please select a valid brand name!");
            } else {
                Model model = (Model) session.get(Model.class, Integer.valueOf(modelId));

                if (model == null) {
                    responseObject.addProperty("message", "Please select a model name!");
                } else {
                    if (model.getBrand().getId() != brand.getId()) {
                        responseObject.addProperty("message", "Please select a valid model name!");
                    } else {
                        Storage storage = (Storage) session.get(Storage.class, Integer.valueOf(storageId));
                        if (storage == null) {
                            responseObject.addProperty("message", "Please select a valid storage!");
                        } else {
                            Color color = (Color) session.get(Color.class, Integer.valueOf(colorId));
                            if (color == null) {
                                responseObject.addProperty("message", "Please select a valid color!");
                            } else {
                                Quality quality = (Quality) session.get(Quality.class, Integer.valueOf(conditionId));
                                if (quality == null) {
                                    responseObject.addProperty("message", "Please select a valid quality!");
                                } else {
                                    Product product = new Product();
                                    product.setModel(model);
                                    product.setTitle(title);
                                    product.setDescription(description);
                                    product.setStorage(storage);
                                    product.setColor(color);
                                    product.setQuality(quality);
                                    product.setPrice(Double.parseDouble(price));
                                    product.setQty(Integer.parseInt(qty));
                                    product.setCreated_at(new Date());

                                    Status status = (Status) session.get(Status.class, PENDING_STATUS_ID);

                                    product.setStatus(status);

                                    User user = (User) request.getSession().getAttribute("user");
                                    Criteria c1 = session.createCriteria(User.class);
                                    c1.add(Restrictions.eq("email", user.getEmail()));
                                    product.setUser((User) c1.uniqueResult());

                                    Integer id = (Integer) session.save(product);
                                    session.beginTransaction().commit();
                                    session.close();

                                    String appPath = getServletContext().getRealPath("");//Full path of the web pages folder

                                    String newAppPath = appPath.replace("build" + File.separator + "web", "web" + File.separator + "product-images");//"build"+File.separator+ "web", "web"+File.separator+"product-images" for any OS

                                    File productFolder = new File(newAppPath, String.valueOf(id));
                                    productFolder.mkdir();

                                    File file1 = new File(productFolder, "image1.png");
                                    Files.copy(img1.getInputStream(), file1.toPath(), StandardCopyOption.REPLACE_EXISTING);

                                    File file2 = new File(productFolder, "image2.png");
                                    Files.copy(img2.getInputStream(), file2.toPath(), StandardCopyOption.REPLACE_EXISTING);

                                    File file3 = new File(productFolder, "image3.png");
                                    Files.copy(img3.getInputStream(), file3.toPath(), StandardCopyOption.REPLACE_EXISTING);

                                    responseObject.addProperty("status", true);
                                    responseObject.addProperty("message", "New product successfuly added");

                                }
                            }
                        }
                    }
                }
            }
        }

        Gson gson = new Gson();

        String toJson = gson.toJson(responseObject);

        response.setContentType("application/json");
        response.getWriter().write(toJson);

    }

}
