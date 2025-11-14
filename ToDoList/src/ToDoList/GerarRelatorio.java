package ToDoList;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class GerarRelatorio {

    public static void gerarCSV() {
        String arquivo = "relatorio_tarefas.csv";

        String sqlTarefas = "SELECT id, titulo, descricao, status FROM tarefas ORDER BY id";
        String sqlResumo = "SELECT status, COUNT(*) AS total FROM tarefas GROUP BY status";

        try (Connection conn = DBConnection.getConnection();
             FileWriter writer = new FileWriter(arquivo)) {

            writer.write("RELATORIO COMPLETO DAS TAREFAS\n\n");

            writer.write("ID;Título;Descrição;Status\n");

            // 🔹 Todas as tarefas
            try (PreparedStatement stmt = conn.prepareStatement(sqlTarefas);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    writer.write(
                        rs.getInt("id") + ";" +
                        rs.getString("titulo") + ";" +
                        rs.getString("descricao") + ";" +
                        rs.getString("status") + "\n"
                    );
                }
            }

            writer.write("\nRESUMO POR STATUS\n");
            writer.write("Status;Total\n");

            // 🔹 Resumo
            try (PreparedStatement stmt2 = conn.prepareStatement(sqlResumo);
                 ResultSet rs2 = stmt2.executeQuery()) {

                while (rs2.next()) {
                    writer.write(
                        rs2.getString("status") + ";" +
                        rs2.getInt("total") + "\n"
                    );
                }
            }

            System.out.println("📄 Relatório CSV gerado: " + arquivo);

        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }
}
