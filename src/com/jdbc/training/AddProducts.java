package com.jdbc.training;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;


public class AddProducts {
	//we are checking

    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5433/sbs_db";
        String msg ="Hello";
        String username = "postgres";
        String password = "tiger";

        Connection conn = null;
        PreparedStatement insertStmt = null;
        ResultSet rs = null;
        Scanner sc = null;
        int j = 0;

        try {
            //Load Driver
            Class.forName("org.postgresql.Driver");

            //Establish Connection
            conn = DriverManager.getConnection(url, username, password);
            System.out.println("Connected Successfully...");

            sc = new Scanner(System.in);
            System.out.print("Enter Product Name : ");
            String productName = sc.nextLine();
            
            System.out.print("Enter Product Description: ");
            String productDesc = sc.nextLine();
            
            System.out.print("Enter Product Category: ");
            String productCat = sc.nextLine();
            
            System.out.print("Enter Product price: ");
//            double productPrice = sc.nextDouble();
            BigDecimal productPrice = sc.nextBigDecimal();
            sc.nextLine();

           
            

                    // add product query
                  //String insertQuery = "INSERT INTO product (product_name, product_desc, price , product_category) VALUES (?,?,?,?)";
            
            		String insertQuery = "call add_product(?,?,?,?)";
                    insertStmt = conn.prepareStatement(insertQuery);
                    insertStmt.setString(1, productName);
                    insertStmt.setString(2, productDesc);
                    insertStmt.setBigDecimal(3, productPrice);
                    insertStmt.setString(4, productCat);

                    insertStmt.execute();
                    System.out.println("Product Added successfully");

                    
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
                if (insertStmt != null) insertStmt.close();
                if (conn != null) conn.close();
                if (sc != null) sc.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
