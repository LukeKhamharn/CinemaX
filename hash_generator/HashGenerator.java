import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;


public class HashGenerator {
    public static void insertAdminIntoDatabase(String email, String password) throws FileNotFoundException {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream("application.properties")){
            prop.load(fis);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String database_url =  prop.getProperty("db.url");
        String database_username = prop.getProperty("db.username");
        String database_password = prop.getProperty("db.password");
        try(Connection conn = DriverManager.getConnection(database_url, database_username, database_password)) {
            String query = "INSERT INTO account (email, password) VALUES (?, ?) ON CONFLICT (email) DO NOTHING";
            try(PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, email);
                stmt.setString(2, password);
                stmt.executeUpdate();
            }catch (SQLException e){
                System.out.println("Error inserting into account table. Error: " + e.getMessage());
            }
            query = "INSERT INTO admin (email) VALUES (?) ON CONFLICT (email) DO NOTHING";
            try(PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, email);
                stmt.executeUpdate();
            }catch (SQLException e){
                System.out.println("Error inserting into admin table. Error: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("Error connecting to database. Error: " + e.getMessage());
        }
    }

    public static void insertClientIntoDatabase(String email, String password) throws FileNotFoundException {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream("application.properties")){
            prop.load(fis);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String database_url =  prop.getProperty("db.url");
        String database_username = prop.getProperty("db.username");
        String database_password = prop.getProperty("db.password");
        try(Connection conn = DriverManager.getConnection(database_url, database_username, database_password)) {
            String query = "INSERT INTO account (email, password) VALUES (?, ?) ON CONFLICT (email) DO NOTHING";
            try(PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, email);
                stmt.setString(2, password);
                stmt.executeUpdate();
            }catch (SQLException e){
                System.out.println("Error inserting into account table. Error: " + e.getMessage());
            }
            query = "INSERT INTO client (email, name, address, in_reward_program) VALUES (?, ?, ?, ?) ON CONFLICT (email) DO NOTHING";
            try(PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, email);
                stmt.setString(2, prop.getProperty("guest_client.name"));
                stmt.setString(3, prop.getProperty("guest_client.address"));
                stmt.setBoolean(4, Boolean.parseBoolean(prop.getProperty("guest_client.in_reward_program")));
                stmt.executeUpdate();
            }catch (SQLException e){
                System.out.println("Error inserting into client table. Error: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("Error connecting to database. Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream("application.properties")){
            prop.load(fis);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String email = prop.getProperty("admin.email");
        String password = prop.getProperty("admin.password");
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = encoder.encode(password);
        try {
            insertAdminIntoDatabase(email, hashedPassword);
        }catch (FileNotFoundException e){
            System.out.println("application.properties file not found. Please ensure it is in the correct location.");
        }

        boolean shouldInsertGuestClient = Boolean.parseBoolean(prop.getProperty("insert_guest_client", "false"));
        System.out.println("Should insert guest client: " + shouldInsertGuestClient);
        if (shouldInsertGuestClient) {
            String guestEmail = prop.getProperty("guest_client.email");
            String guestPassword = prop.getProperty("guest_client.password");
            String hashedGuestPassword = encoder.encode(guestPassword);
            try {
                insertClientIntoDatabase(guestEmail, hashedGuestPassword);
            }catch (FileNotFoundException e){
                System.out.println("application.properties file not found. Please ensure it is in the correct location.");
            }
        }
    }
}