import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class HashGenerator {
    public static void insertIntoDatabase(String email, String password) {
        String database_url = "localhost:5432/cs480-project";
        String database_username = "postgres";
        String database_password = "password_here";
        try(Connection conn = DriverManager.getConnection("jdbc:postgresql://" + database_url, database_username, database_password)) {
            String query = "INSERT INTO account (email, password) VALUES (?, ?)";
            try(PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, email);
                stmt.setString(2, password);
                stmt.executeUpdate();
            }catch (SQLException e){
                e.printStackTrace();
            }
            query = "INSERT INTO admin (email) VALUES (?)";
            try(PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setString(1, email);
                stmt.executeUpdate();
            }catch (SQLException e){
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        String email = "example@gmail.com";
        String password = "admin123";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = encoder.encode(password);
        System.out.println(hashedPassword);

        //insertIntoDatabase(email, hashedPassword);
    }
}