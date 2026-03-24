package org.example;

import java.sql.*;
import java.util.Scanner;

public class SistemaTarefas {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        TarefasDAO dao = new TarefasDAO();

        dao.criarTabela();

        System.out.println("--- muito bem-vindo ao sistema de tarefas da ana ---");

        int opcao = 0;

        while (opcao != 7) {

            System.out.println("\n1 - Adicionar tarefa");
            System.out.println("2 - Listar tarefas");
            System.out.println("3 - Buscar tarefa por titulo");
            System.out.println("4 - Concluir tarefa");
            System.out.println("5 - Editar tarefa");
            System.out.println("6 - Remover tarefa");
            System.out.println("7 - Sair");
            System.out.print("Escolha: ");

            if (scanner.hasNextInt()) {
                opcao = scanner.nextInt();
                scanner.nextLine();
            } else {
                System.out.println("Digite um numero valido!");
                scanner.nextLine();
                continue;
            }

            if (opcao == 1) {
                System.out.print("Titulo: ");
                String titulo = scanner.nextLine();

                System.out.print("Descricao: ");
                String desc = scanner.nextLine();

                Tarefa t = new Tarefa(titulo, desc);
                dao.salvar(t);

            } else if (opcao == 2) {
                dao.listarTodos();

            } else if (opcao == 3) {
                System.out.print("Buscar: ");
                String busca = scanner.nextLine();
                dao.buscarPorTitulo(busca);

            } else if (opcao == 4) {
                System.out.print("ID: ");
                int id = scanner.nextInt();
                scanner.nextLine();
                dao.concluirTarefa(id);

            } else if (opcao == 5) {
                System.out.print("ID: ");
                int id = scanner.nextInt();
                scanner.nextLine();

                System.out.print("Novo titulo: ");
                String titulo = scanner.nextLine();

                System.out.print("Nova descricao: ");
                String desc = scanner.nextLine();

                dao.editar(id, titulo, desc);

            } else if (opcao == 6) {
                System.out.print("ID: ");
                int id = scanner.nextInt();
                scanner.nextLine();
                dao.remover(id);

            } else if (opcao == 7) {
                System.out.println("Saindo...");

            } else {
                System.out.println("Opcao invalida!");
            }
        }

        scanner.close();
    }
}

class Tarefa {
    private int id;
    private String titulo;
    private String descricao;
    private boolean concluida;

    public Tarefa(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.concluida = false;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public boolean isConcluida() { return concluida; }
}

class TarefasDAO {

    public void criarTabela() {
        String sql = """
            CREATE TABLE IF NOT EXISTS tarefas (
                id INT AUTO_INCREMENT PRIMARY KEY,
                titulo VARCHAR(100),
                descricao VARCHAR(100),
                concluida BOOLEAN
            )
        """;

        try (Connection con = MinhaConexao.get();
             Statement stmt = con.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void salvar(Tarefa t) {
        String sql = "INSERT INTO tarefas (titulo, descricao, concluida) VALUES (?, ?, false)";

        try (Connection con = MinhaConexao.get();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setString(1, t.getTitulo());
            pstmt.setString(2, t.getDescricao());

            pstmt.executeUpdate();
            System.out.println("Salvo!");

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void listarTodos() {
        String sql = "SELECT * FROM tarefas";

        try (Connection con = MinhaConexao.get();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                imprimir(rs);
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void buscarPorTitulo(String busca) {
        String sql = "SELECT * FROM tarefas WHERE LOWER(titulo) LIKE LOWER(?)";

        try (Connection con = MinhaConexao.get();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setString(1, "%" + busca + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                imprimir(rs);
            }

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void concluirTarefa(int id) {
        String sql = "UPDATE tarefas SET concluida = true WHERE id = ?";

        try (Connection con = MinhaConexao.get();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Concluida!");

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void editar(int id, String titulo, String desc) {
        String sql = "UPDATE tarefas SET titulo=?, descricao=? WHERE id=?";

        try (Connection con = MinhaConexao.get();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setString(1, titulo);
            pstmt.setString(2, desc);
            pstmt.setInt(3, id);

            pstmt.executeUpdate();
            System.out.println("Editado!");

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    public void remover(int id) {
        String sql = "DELETE FROM tarefas WHERE id=?";

        try (Connection con = MinhaConexao.get();
             PreparedStatement pstmt = con.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            System.out.println("Removido!");

        } catch (SQLException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void imprimir(ResultSet rs) throws SQLException {
        System.out.println(
                "ID: " + rs.getInt("id") +
                        " | " + rs.getString("titulo") +
                        " | " + rs.getString("descricao") +
                        " | Concluida: " + rs.getBoolean("concluida")
        );
    }
}

class MinhaConexao {
    public static Connection get() throws SQLException {
        try {
            Class.forName("org.h2.Driver");
        } catch (Exception e) {
            System.out.println("Driver nao encontrado");
        }

        String url = "jdbc:h2:./data/tarefas;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1";
        return DriverManager.getConnection(url, "sa", "");
    }
}