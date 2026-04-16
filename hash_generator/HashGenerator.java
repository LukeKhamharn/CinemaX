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
    public static void insertIntoDatabase(String email, String password) throws FileNotFoundException {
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
            String query = "INSERT INTO account (email, password) VALUES (?, ?)";
            try(PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, email);
                stmt.setString(2, password);
                stmt.executeUpdate();
            }catch (SQLException e){
                System.out.println("Error inserting into account table. Error: " + e.getMessage());
            }
            query = "INSERT INTO admin (email) VALUES (?)";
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
        //System.out.println(hashedPassword);
        try {
            insertIntoDatabase(email, hashedPassword);
        }catch (FileNotFoundException e){
            System.out.println("application.properties file not found. Please ensure it is in the correct location.");
        }
    }
}