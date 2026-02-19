package com.jdbc.training;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class SearchFeatureProduct {

	
    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5433/sbs_db";
        String username = "postgres";
        String password = "tiger";

        Scanner sc = new Scanner(System.in);

        System.out.println("Enter Order Type (or press Enter to skip): ");
        String orderType = sc.nextLine();

        System.out.println("Enter Start Date (yyyy-mm-dd) or press Enter to skip: ");
        String startDateInput = sc.nextLine();

        System.out.println("Enter End Date (yyyy-mm-dd) or press Enter to skip: ");
        String endDateInput = sc.nextLine();

        System.out.println("Enter Minimum Price (or 0 to skip): ");
        double minPrice = sc.nextDouble();

        try (Connection conn = DriverManager.getConnection(url, username, password)) {

        	StringBuilder query = new StringBuilder(
        		    "SELECT o.o_id, o.order_type, o.order_date, p.price " +
        		    "FROM orders o " +
        		    "JOIN product p ON o.product_id = p.product_id " +
        		    "WHERE 1=1 "
        		);

            // Build dynamic query
            if (!orderType.isEmpty()) {
                query.append(" AND o.order_type = ? ");
            }

            if (!startDateInput.isEmpty()) {
                query.append(" AND o.order_date >= ? ");
            }

            if (!endDateInput.isEmpty()) {
                query.append(" AND o.order_date <= ? ");
            }

            if (minPrice > 0) {
                query.append(" AND p.price >= ? ");
            }

			 

	            PreparedStatement ps = conn.prepareStatement(query.toString());

	            int index = 1;

	            if (!orderType.isEmpty()) {
	                ps.setString(index++, orderType);
	            }

	            if (!startDateInput.isEmpty()) {
	                ps.setDate(index++, Date.valueOf(startDateInput));
	            }

	            if (!endDateInput.isEmpty()) {
	                ps.setDate(index++, Date.valueOf(endDateInput));
	            }

	            if (minPrice > 0) {
	                ps.setDouble(index++, minPrice);
	            }

	            ResultSet rs = ps.executeQuery();

	            System.out.println("\n--- Filtered Orders ---");

	            while (rs.next()) {
	                System.out.println(
	                        rs.getInt("o_id") + " | " +
	                        rs.getString("order_type") + " | " +
	                        rs.getDate("order_date") + " | " +
	                        rs.getDouble("price")
	                );
	            }

	        } catch (SQLException e) {
	            e.printStackTrace();
	        }

	        sc.close();
	    }
	}