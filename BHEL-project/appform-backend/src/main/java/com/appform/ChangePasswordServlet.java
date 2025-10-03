package com.appform;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/change_password")
public class ChangePasswordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        String registrationNo = request.getParameter("registration");  
        String newPassword = request.getParameter("newPassword");

        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();

        if (registrationNo == null || newPassword == null || registrationNo.isEmpty() || newPassword.isEmpty()) {
            out.print("Registration number or new password missing");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                out.print("Database connection error");
                return;
            }

            String sql = "UPDATE apprentice_login SET password_hash = ? WHERE registration_no = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, newPassword);  
                stmt.setString(2, registrationNo);

                int rowsUpdated = stmt.executeUpdate();
                if (rowsUpdated > 0) {
                    out.print("Password changed successfully");
                } else {
                    out.print("No user found with given registration number");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            out.print("Error: " + e.getMessage());
        }
    }
}

