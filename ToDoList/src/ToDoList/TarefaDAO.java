package ToDoList;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TarefaDAO {


public void chamarStoredProcedure(int id, String novoStatus) {
    String sql = "{ CALL atualizar_status(?, ?) }";

    try (Connection conn = DBConnection.getConnection();
         CallableStatement cs = conn.prepareCall(sql)) {

        cs.setInt(1, id);
        cs.setString(2, novoStatus);

        cs.execute();

        System.out.println("🔄 Stored Procedure executada com sucesso!");

    } catch (SQLException e) {
        System.out.println("❌ Erro ao chamar Stored Procedure: " + e.getMessage());
    }
}


    public void inserirTarefa(String titulo, String descricao, String status) {
        String sql = "INSERT INTO tarefas (titulo, descricao, status) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, titulo);
            stmt.setString(2, descricao);
            stmt.setString(3, status);
            stmt.executeUpdate();

            System.out.println("✅ Tarefa inserida com sucesso!");

        } catch (SQLException e) {
            System.out.println("❌ Erro ao inserir tarefa: " + e.getMessage());
        }
    }

    // 🔹 LISTAR
    public List<String[]> listarTarefas() {
        List<String[]> lista = new ArrayList<>();
        String sql = "SELECT * FROM tarefas ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String[] tarefa = new String[4];
                tarefa[0] = String.valueOf(rs.getInt("id"));
                tarefa[1] = rs.getString("titulo");
                tarefa[2] = rs.getString("descricao");
                tarefa[3] = rs.getString("status");
                lista.add(tarefa);
            }

        } catch (SQLException e) {
            System.out.println("❌ Erro ao listar tarefas: " + e.getMessage());
        }

        return lista;
    }

    // 🔹 ATUALIZAR (já está correto)
    public void atualizarTarefa(int id, String novoTitulo, String novaDescricao, String novoStatus) {
        String sql = "UPDATE tarefas SET titulo = ?, descricao = ?, status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, novoTitulo);
            stmt.setString(2, novaDescricao);
            stmt.setString(3, novoStatus);
            stmt.setInt(4, id);

            int linhas = stmt.executeUpdate();

            if (linhas > 0)
                System.out.println("✅ Tarefa atualizada com sucesso!");
            else
                System.out.println("⚠️ Nenhuma tarefa encontrada com esse ID.");

        } catch (SQLException e) {
            System.out.println("❌ Erro ao atualizar tarefa: " + e.getMessage());
        }
    }

    // 🔹 EXCLUIR (já estava ok)
    public void excluirTarefa(int id) {
        String sql = "DELETE FROM tarefas WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int linhas = stmt.executeUpdate();

            if (linhas > 0)
                System.out.println("🗑️ Tarefa excluída com sucesso!");
            else
                System.out.println("⚠️ Nenhuma tarefa encontrada com esse ID.");

        } catch (SQLException e) {
            System.out.println("❌ Erro ao excluir tarefa: " + e.getMessage());
        }
    }
}
