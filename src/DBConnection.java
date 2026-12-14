import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static void main(String[] args) {

        try {
            String url = "jdbc:mysql://localhost:3306/StudentDB";
            String username = "root";
            String password = System.getenv("DB_PASSWORD");

            Connection con = DriverManager.getConnection(
                url, username, password
            );

            System.out.println("MySQL Connected Successfully!");

            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}