package com.jdbc.training;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class DeleteProduct {

    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5433/sbs_db";
        String username = "postgres";
        String password = "tiger";

        Connection conn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement deleteStmt = null;
        ResultSet rs = null;
        Scanner sc = null;

        try {
            //  Load Driver
            Class.forName("org.postgresql.Driver");

            // Establish Connection
            conn = DriverManager.getConnection(url, username, password);
            System.out.println("Connected Successfully...");

            sc = new Scanner(System.in);
            System.out.print("Enter Product ID to delete: ");
            int productId = sc.nextInt();

            // Check orderss
            String checkQuery = "SELECT COUNT(*) FROM orders WHERE product_id = ?";
            checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, productId);

            rs = checkStmt.executeQuery();

            if (rs.next()) {
                int count = rs.getInt(1);

                if (count > 0) {
                    System.out.println("Cannot delete product with existing orders");
                } else {

                    // Delete product
                    String deleteQuery = "DELETE FROM product WHERE product_id = ?";
                    deleteStmt = conn.prepareStatement(deleteQuery);
                    deleteStmt.setInt(1, productId);

                    int rows = deleteStmt.executeUpdate();

                    if (rows > 0) {
                        System.out.println("Product deleted successfully");
                    } else {
                        System.out.println("Product not found");
                    }
                }
            }

        } catch (ClassNotFoundException e) {
            System.out.println("PostgreSQL Driver not found.");
            e.printStackTrace();

        } catch (SQLException e) {
            System.out.println("Database error occurred.");
            e.printStackTrace();

        } catch (Exception e) {
            System.out.println("Unexpected error occurred.");
            e.printStackTrace();

        } finally {
            // Close resources safely
            try {
                if (rs != null) rs.close();
                if (checkStmt != null) checkStmt.close();
                if (deleteStmt != null) deleteStmt.close();
                if (conn != null) conn.close();
                if (sc != null) sc.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
