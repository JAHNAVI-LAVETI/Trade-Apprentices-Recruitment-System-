package com.appform;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;


@WebServlet("/TradeApprenticeApplicationServlet")
@MultipartConfig
public class TradeApprenticeApplicationServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "uploads";

    private String dbURL = "jdbc:mysql://localhost:3306/appform";
    private String dbUser = "root";
    private String dbPass = "arijit@007";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not logged in");
            return;
        }

        String regNo = (String) session.getAttribute("user");

        if (!ServletFileUpload.isMultipartContent(request)) {
            response.getWriter().println("Error: Form must have enctype=multipart/form-data.");
            return;
        }

        DiskFileItemFactory factory = new DiskFileItemFactory();
        ServletFileUpload upload = new ServletFileUpload(factory);

        Map<String, String> formFields = new HashMap<>();
        Map<String, String> filePaths = new HashMap<>();

        String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        try {
            List<FileItem> formItems = upload.parseRequest(request);

            for (FileItem item : formItems) {
                if (item.isFormField()) {
                    formFields.put(item.getFieldName(), item.getString("UTF-8"));
                } else {
                    String fieldName = item.getFieldName();
                    String fileName = Paths.get(item.getName()).getFileName().toString();

                    if (fileName == null || fileName.isEmpty()) continue;

                    String fileExt = fileName.substring(fileName.lastIndexOf("."));
                    String storedFileName = System.currentTimeMillis() + "_" + fieldName + fileExt;

                    File storeFile = new File(uploadDir, storedFileName);
                    item.write(storeFile);

                    filePaths.put(fieldName, UPLOAD_DIR + "/" + storedFileName);
                }
            }

            formFields.put("apprentice_registration_no", regNo);

            insertApplication(formFields, filePaths);
            response.setContentType("text/plain");
            response.getWriter().println("Application submitted successfully!");

        } catch (Exception ex) {
            throw new ServletException("Failed to process application", ex);
        }
    }

    private void insertApplication(Map<String, String> fields, Map<String, String> files) throws SQLException {
        String sql = "INSERT INTO trade_apprentice_application ("
                + "apprentice_registration_no, dob, name_as_per_ssc, gender, father_name_as_per_ssc, category, mother_name, ph, employee_ward_spouse_ex_employee, "
                + "ncvt_scvt, ssc_institute_name, ssc_institute_state, ssc_institute_district, cgpa_in_ssc, max_marks_of_ssc, total_marks_secured_in_ssc, "
                + "percentage_of_marks_of_ssc, correspondence_address, pincode, mobile_no, email_id, ssc_certificate_path, iti_certificate_path, photo_path, "
                + "signature_path, domicile_certificate_path, declaration) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPass);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fields.getOrDefault("apprentice_registration_no", null));
            stmt.setDate(2, parseDate(fields.get("dob")));
            stmt.setString(3, fields.getOrDefault("name_as_per_ssc", null));
            stmt.setString(4, fields.getOrDefault("gender", null));
            stmt.setString(5, fields.getOrDefault("father_name_as_per_ssc", null));
            stmt.setString(6, fields.getOrDefault("category", null));
            stmt.setString(7, fields.getOrDefault("mother_name", null));
            stmt.setString(8, fields.getOrDefault("ph", null));
            stmt.setString(9, fields.getOrDefault("employee_ward_spouse_ex_employee", null));
            stmt.setString(10, fields.getOrDefault("ncvt_scvt", null));
            stmt.setString(11, fields.getOrDefault("ssc_institute_name", null));
            stmt.setString(12, fields.getOrDefault("ssc_institute_state", null));
            stmt.setString(13, fields.getOrDefault("ssc_institute_district", null));
            stmt.setBigDecimal(14, parseBigDecimal(fields.get("cgpa_in_ssc")));
            stmt.setInt(15, parseInt(fields.get("max_marks_of_ssc")));
            stmt.setInt(16, parseInt(fields.get("total_marks_secured_in_ssc")));
            stmt.setBigDecimal(17, parseBigDecimal(fields.get("percentage_of_marks_of_ssc")));
            stmt.setString(18, fields.getOrDefault("correspondence_address", null));
            stmt.setString(19, fields.getOrDefault("pincode", null));
            stmt.setString(20, fields.getOrDefault("mobile_no", null));
            stmt.setString(21, fields.getOrDefault("email_id", null));
            stmt.setString(22, files.getOrDefault("sscCertificate", null));
            stmt.setString(23, files.getOrDefault("itiCertificate", null));
            stmt.setString(24, files.getOrDefault("photo", null));
            stmt.setString(25, files.getOrDefault("signature", null));
            stmt.setString(26, files.getOrDefault("domicileCertificate", null));
            stmt.setBoolean(27, Boolean.parseBoolean(fields.getOrDefault("declarationCheckbox", "false")));

            stmt.executeUpdate();
        }
    }

    private java.sql.Date parseDate(String dateStr) {
        try {
            return (dateStr != null && !dateStr.trim().isEmpty()) ? Date.valueOf(dateStr) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(String numStr) {
        try {
            return (numStr != null && !numStr.trim().isEmpty()) ? new BigDecimal(numStr) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseInt(String numStr) {
        try {
            return (numStr != null && !numStr.trim().isEmpty()) ? Integer.parseInt(numStr) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @Override
    public void init() throws ServletException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ServletException("JDBC Driver not found.", e);
        }
    }
}
