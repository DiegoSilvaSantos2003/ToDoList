package ToDoList;

import com.formdev.flatlaf.FlatDarkLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ToDoListApp extends JFrame {

    private JTextField txtTitulo;
    private JTextArea txtDescricao;
    private JComboBox<String> cbStatus;
    private JTable tabela;
    private DefaultTableModel modelo;
    private TarefaDAO tarefaDAO;

    public ToDoListApp() {
        try {
            FlatDarkLaf.setup();
        } catch (Exception e) {
            System.err.println("Erro ao aplicar tema escuro: " + e.getMessage());
        }

        tarefaDAO = new TarefaDAO();

        setTitle("✅ To-Do List - Java & MySQL");
        setSize(760, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel painelPrincipal = new JPanel(new BorderLayout(10, 10));
        painelPrincipal.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(painelPrincipal);

        // 🔹 Formulário
        JPanel painelForm = new JPanel(new GridBagLayout());
        painelForm.setBorder(BorderFactory.createTitledBorder("Adicionar nova tarefa"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        painelForm.add(new JLabel("Título:"), gbc);

        gbc.gridx = 1;
        txtTitulo = new JTextField(20);
        painelForm.add(txtTitulo, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        painelForm.add(new JLabel("Descrição:"), gbc);

        gbc.gridx = 1;
        txtDescricao = new JTextArea(3, 20);
        painelForm.add(new JScrollPane(txtDescricao), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        painelForm.add(new JLabel("Status:"), gbc);

        gbc.gridx = 1;
        cbStatus = new JComboBox<>(new String[]{"Pendente", "Concluída"});
        painelForm.add(cbStatus, gbc);

        painelPrincipal.add(painelForm, BorderLayout.NORTH);

        // 🔹 Tabela
        modelo = new DefaultTableModel(new Object[]{"ID", "Título", "Descrição", "Status"}, 0);
        tabela = new JTable(modelo);
        tabela.setRowHeight(24);
        tabela.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createTitledBorder("Tarefas cadastradas"));
        painelPrincipal.add(scroll, BorderLayout.CENTER);

        // 🔹 Botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnAdicionar = new JButton("➕ Adicionar");
        JButton btnAtualizar = new JButton("🔄 Atualizar");
        JButton btnEditar = new JButton("✏️ Editar");
        JButton btnExcluir = new JButton("🗑 Excluir");
        JButton btnRelatorio = new JButton("📄 Gerar Relatório CSV");
        JButton btnProcedure = new JButton("⚙ Executar Stored Procedure");

        for (JButton b : new JButton[]{btnAdicionar, btnAtualizar, btnEditar, btnExcluir, btnRelatorio, btnProcedure}) {
            b.setFocusPainted(false);
            b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            painelBotoes.add(b);
        }

        painelPrincipal.add(painelBotoes, BorderLayout.SOUTH);

        // 🔹 Ações dos botões
        btnAdicionar.addActionListener(e -> adicionarTarefa());
        btnAtualizar.addActionListener(e -> carregarTarefas());
        btnEditar.addActionListener(e -> editarTarefa());
        btnExcluir.addActionListener(e -> excluirTarefa());
        btnRelatorio.addActionListener(e -> gerarRelatorioCSV());
        btnProcedure.addActionListener(e -> executarStoredProcedure());

        carregarTarefas();
        setVisible(true);
    }

    // ➕ Adicionar tarefa
    private void adicionarTarefa() {
        String titulo = txtTitulo.getText().trim();
        String descricao = txtDescricao.getText().trim();
        String status = cbStatus.getSelectedItem().toString();

        if (titulo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O título é obrigatório!");
            return;
        }

        tarefaDAO.inserirTarefa(titulo, descricao, status);

        txtTitulo.setText("");
        txtDescricao.setText("");
        cbStatus.setSelectedIndex(0);
        carregarTarefas();
    }

    // 🔄 Atualizar tabela
    private void carregarTarefas() {
        modelo.setRowCount(0);
        List<String[]> tarefas = tarefaDAO.listarTarefas();

        for (String[] t : tarefas) {
            modelo.addRow(new Object[]{t[0], t[1], t[2], t[3]});
        }
    }

    // 🗑 Excluir
    private void excluirTarefa() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma tarefa para excluir!");
            return;
        }

        int id = Integer.parseInt(tabela.getValueAt(linha, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            tarefaDAO.excluirTarefa(id);
            carregarTarefas();
        }
    }

    // ✏ Editar
    private void editarTarefa() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) return;

        int id = Integer.parseInt(tabela.getValueAt(linha, 0).toString());
        String tituloAtual = tabela.getValueAt(linha, 1).toString();
        String descricaoAtual = tabela.getValueAt(linha, 2).toString();
        String statusAtual = tabela.getValueAt(linha, 3).toString();

        String novoTitulo = JOptionPane.showInputDialog(this, "Novo título:", tituloAtual);
        String novaDescricao = JOptionPane.showInputDialog(this, "Nova descrição:", descricaoAtual);

        JComboBox<String> comboStatus = new JComboBox<>(new String[]{"Pendente", "Concluída"});
        comboStatus.setSelectedItem(statusAtual);

        int opt = JOptionPane.showConfirmDialog(this, comboStatus, "Selecione o novo status:", JOptionPane.OK_CANCEL_OPTION);

        String novoStatus = (opt == JOptionPane.OK_OPTION)
                ? comboStatus.getSelectedItem().toString()
                : statusAtual;

        if (novoTitulo != null && !novoTitulo.trim().isEmpty()) {
            tarefaDAO.atualizarTarefa(id, novoTitulo, novaDescricao, novoStatus);
            carregarTarefas();
        }
    }

    // 📄 Gerar relatório CSV
    private void gerarRelatorioCSV() {
        GerarRelatorio.gerarCSV();
        JOptionPane.showMessageDialog(this, "Relatório CSV gerado com sucesso!");
    }

    // ⚙ Chamar Stored Procedure
    private void executarStoredProcedure() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma tarefa para alterar o status!");
            return;
        }

        int id = Integer.parseInt(tabela.getValueAt(linha, 0).toString());

        String[] opcoes = {"Pendente", "Concluída"};
        String novoStatus = (String) JOptionPane.showInputDialog(
                this,
                "Novo status via Stored Procedure:",
                "Alterar Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcoes,
                opcoes[0]
        );

        if (novoStatus != null) {
            tarefaDAO.chamarStoredProcedure(id, novoStatus);
            carregarTarefas();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ToDoListApp::new);
    }
}
