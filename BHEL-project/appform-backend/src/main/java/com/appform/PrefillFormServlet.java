package com.appform;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.google.gson.Gson;

@WebServlet("/prefillForm")
public class PrefillFormServlet extends HttpServlet {

    private String dbURL = "jdbc:mysql://localhost:3306/appform";
    private String dbUser = "root";
    private String dbPass = "arijit@007";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("registration_no") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not logged in");
            return;
        }

        String regNo = (String) session.getAttribute("registration_no");

        Map<String, String> data = new HashMap<>();

        String sql = "SELECT apprentice_registration_no, dob, name_as_per_ssc, gender, father_name_as_per_ssc, category, mother_name, ph, employee_ward_spouse_ex_employee, "
                + "ncvt_scvt, ssc_institute_name, ssc_institute_state, ssc_institute_district, cgpa_in_ssc, max_marks_of_ssc, total_marks_secured_in_ssc, "
                + "percentage_of_marks_of_ssc, correspondence_address, pincode, mobile_no, email_id "
                + "FROM trade_apprentice_application WHERE apprentice_registration_no = ?";

        try (Connection conn = DriverManager.getConnection(dbURL, dbUser, dbPass);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, regNo);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    data.put("apprentice_registration_no", rs.getString("apprentice_registration_no"));
                    data.put("dob", rs.getDate("dob") != null ? rs.getDate("dob").toString() : "");
                    data.put("name_as_per_ssc", rs.getString("name_as_per_ssc"));
                    data.put("gender", rs.getString("gender"));
                    data.put("father_name_as_per_ssc", rs.getString("father_name_as_per_ssc"));
                    data.put("category", rs.getString("category"));
                    data.put("mother_name", rs.getString("mother_name"));
                    data.put("ph", rs.getString("ph"));
                    data.put("employee_ward_spouse_ex_employee", rs.getString("employee_ward_spouse_ex_employee"));
                    data.put("ncvt_scvt", rs.getString("ncvt_scvt"));
                    data.put("ssc_institute_name", rs.getString("ssc_institute_name"));
                    data.put("ssc_institute_state", rs.getString("ssc_institute_state"));
                    data.put("ssc_institute_district", rs.getString("ssc_institute_district"));
                    data.put("cgpa_in_ssc", rs.getBigDecimal("cgpa_in_ssc") != null ? rs.getBigDecimal("cgpa_in_ssc").toString() : "");
                    data.put("max_marks_of_ssc", String.valueOf(rs.getInt("max_marks_of_ssc")));
                    data.put("total_marks_secured_in_ssc", String.valueOf(rs.getInt("total_marks_secured_in_ssc")));
                    data.put("percentage_of_marks_of_ssc", rs.getBigDecimal("percentage_of_marks_of_ssc") != null ? rs.getBigDecimal("percentage_of_marks_of_ssc").toString() : "");
                    data.put("correspondence_address", rs.getString("correspondence_address"));
                    data.put("pincode", rs.getString("pincode"));
                    data.put("mobile_no", rs.getString("mobile_no"));
                    data.put("email_id", rs.getString("email_id"));
                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND, "No data found for this registration number");
                    return;
                }
            }

        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Gson gson = new Gson();
        String json = gson.toJson(data);

        PrintWriter out = response.getWriter();
        out.print(json);
        out.flush();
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
