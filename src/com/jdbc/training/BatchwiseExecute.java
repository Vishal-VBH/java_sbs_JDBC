package com.jdbc.training;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class BatchwiseExecute {

	/*
	 * Write a JDBC program that: Inserts multiple products using batch
	 * processing Then inserts multiple orders for those products using batch Commit
	 * transaction only if all inserts succeed, Rollback entirely if any failure
	 * occurs
	 * 
	 * Requirements: --> use addBatch() and executeBatch() methods
	 * con.setAutoCommit(false); con.commit(); con.rollback();
	 * 
	 * 
	 */
	  public static void main(String[] args) {

	        String url = "jdbc:postgresql://localhost:5433/sbs_db";
	        String username = "postgres";
	        String password = "tiger";

	        String insertProductSQL =
	                "INSERT INTO product(product_name, product_desc, product_category, price) VALUES(?,?,?,?)";

	        String insertOrderSQL =
	                "INSERT INTO orders(product_id, order_type, order_date) VALUES(?,?,?)";

	        Scanner sc = new Scanner(System.in);
	        Connection con = null;

	        try {
	            con = DriverManager.getConnection(url, username, password);
	            con.setAutoCommit(false); 

	            PreparedStatement productStmt =
	                    con.prepareStatement(insertProductSQL);

	            System.out.print("Enter number of products: ");
	            int productCount = sc.nextInt();
	            sc.nextLine(); 

	            for (int i = 1; i <= productCount; i++) {

	                System.out.println("\nEnter details for Product " + i);

	                System.out.print("Product Name: ");
	                String name = sc.nextLine();

	                System.out.print("Description: ");
	                String desc = sc.nextLine();

	                System.out.print("Category: ");
	                String category = sc.nextLine();

	                System.out.print("Price: ");
	                BigDecimal price = sc.nextBigDecimal();
	                sc.nextLine();

	                productStmt.setString(1, name);
	                productStmt.setString(2, desc);
	                productStmt.setString(3, category);
	                productStmt.setBigDecimal(4, price);

	                productStmt.addBatch();
	            }

	            int[] productResults = productStmt.executeBatch();

	            // Check failures
	            for (int result : productResults) {
	                if (result == Statement.EXECUTE_FAILED) {
	                    throw new SQLException("Product batch failed");
	                }
	            }


	            PreparedStatement orderStmt =
	                    con.prepareStatement(insertOrderSQL);

	            System.out.print("\nEnter number of orders: ");
	            int orderCount = sc.nextInt();

	            for (int i = 1; i <= orderCount; i++) {

	                System.out.println("\nEnter details for Order " + i);

	                System.out.print("Product ID: ");
	                int productId = sc.nextInt();
	                
	                System.out.print("Order Date (YYYY-MM-DD): ");
	                String odate = sc.next();
	                Date orderDate = java.sql.Date.valueOf(odate);
	                
	                System.out.print("Order type (New or Repeat): ");
	                String otype = sc.next();
	                

	                orderStmt.setInt(1, productId);
	                orderStmt.setString(2, otype);
	                orderStmt.setDate(3, orderDate);

	                orderStmt.addBatch();
	            }

	            int[] orderResults = orderStmt.executeBatch();

	            for (int result : orderResults) {
	                if (result == Statement.EXECUTE_FAILED) {
	                    throw new SQLException("Order batch failed");
	                }
	            }

	        
	            con.commit();
	            System.out.println("\nTransaction committed successfully!");

	        } catch (Exception e) {

	            try {
	                if (con != null) {
	                    con.rollback();
	                    System.out.println("Transaction rolled back..try again!");
	                }
	            } catch (SQLException ex) {
	                System.err.println("Please add correct query");
	            }

	            e.printStackTrace();

	        } finally {
	            try {
	                if (con != null)
	                    con.close();
	            } catch (SQLException e) {
	                e.printStackTrace();
	            }
	            sc.close();
	        }
	    }
	}