
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class InsertStudent {
    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/StudentDB";
        String username = "root";
        String password = "root";

        try {
            Connection con = DriverManager.getConnection(
                url, username, password
            );

            String sql = "INSERT INTO students VALUES (?, ?, ?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, 103);
            ps.setString(2, "Anitha");
            ps.setInt(3, 22);
            ps.setString(4, "B.Tech");
            ps.setInt(5, 95);

            ps.executeUpdate();

            System.out.println("Student Saved Successfully!");

            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
