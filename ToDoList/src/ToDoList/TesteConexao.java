package ToDoList;
import java.sql.Connection;
import java.sql.SQLException;

public class TesteConexao {
    public static void main(String[] args) throws SQLException {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            System.out.println("✅ Conectado com sucesso ao banco!");
        } else {
            System.out.println("❌ Falha na conexão.");
        }
    }
}
