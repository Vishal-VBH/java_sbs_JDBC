package com.jdbc.training;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDriver {

    public static void main(String[] args) {
    	

        String url = "jdbc:postgresql://localhost:5433/sbs_db";
        String username = "postgres";
        String password = "tiger";

        List<ProductReport> reports = new ArrayList<>();

        String query = """
                SELECT p.product_name,
                       COUNT(o.o_id) AS order_count,
                       SUM(p.price) AS total_revenue
                FROM product p
                JOIN orders o ON p.product_id = o.product_id
                GROUP BY p.product_name
                ORDER BY order_count DESC
                LIMIT 3
                """;

        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String name = rs.getString("product_name");
                int count = rs.getInt("order_count");
                double revenue = rs.getDouble("total_revenue");

                ProductReport report = new ProductReport(name, count, revenue);

                reports.add(report);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // Display Results
        reports.forEach(System.out::println);
    }
}

