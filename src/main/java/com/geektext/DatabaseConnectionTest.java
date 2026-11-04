
package com.geektext;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConnectionTest implements CommandLineRunner {

    private final JdbcTemplate jdbc;

    public DatabaseConnectionTest(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {

        try {
            String database = jdbc.queryForObject(
                    "SELECT DATABASE()",
                    String.class
            );

            Integer wishlistCount = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM wishlists",
                    Integer.class
            );

            Integer bookCount = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM wishlist_items",
                    Integer.class
            );

            System.out.println("============================");
            System.out.println("DATABASE CONNECTION SUCCESSFUL!");
            System.out.println("Database: " + database);
            System.out.println("Wishlists: " + wishlistCount);
            System.out.println("Wishlist Items: " + bookCount);
            System.out.println("============================");

        } catch (Exception e) {
            System.err.println("DATABASE CONNECTION FAILED!");
            System.err.println(e.getMessage());
            throw new IllegalStateException(
                    "Unable to verify Geek Text database", e);
        }
    }
}
