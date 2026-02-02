import entity.Agent;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final String JDBC_URL = "jdbc:postgresql://localhost:5433/postgres";
    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";

    public static void main(String[] args) {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL JDBC Driver не найден! Добавьте зависимость.");
            return;
        }

        try {
            System.out.println("--- Подключение к PostgreSQL... ---");
            initDatabase();

            System.out.println("\n--- CREATE ---");
            createAgent(new Agent(1, "Агент Смит", "+7-900-111-2222"));
            createAgent(new Agent(2, "Агент Джонс", "+7-900-333-4444"));

            System.out.println("\n--- READ ---");
            List<Agent> agents = getAllAgents();
            agents.forEach(System.out::println);

            System.out.println("\n--- UPDATE (Меняем телефон ID=1) ---");
            updateAgentPhone(1, "+7-000-000-0000");

            System.out.println("\n--- DELETE (Удаляем ID=2) ---");
            deleteAgent(2);

            System.out.println("\n--- Итоговый список в БД ---");
            getAllAgents().forEach(System.out::println);

        } catch (SQLException e) {
            System.err.println("Ошибка SQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
    }

    private static void initDatabase() throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS agents (
                id INTEGER PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                phone VARCHAR(50)
            );
        """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Таблица 'agents' проверена/создана.");
        }
    }

    private static void createAgent(Agent agent) throws SQLException {
        String sql = "INSERT INTO agents (id, name, phone) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, agent.getId());
            pstmt.setString(2, agent.getName());
            pstmt.setString(3, agent.getPhone());
            pstmt.executeUpdate();
            System.out.println("Добавлен: " + agent.getName());
        }
    }

    private static List<Agent> getAllAgents() throws SQLException {
        List<Agent> list = new ArrayList<>();
        String sql = "SELECT * FROM agents ORDER BY id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Agent(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone")
                ));
            }
        }
        return list;
    }

    private static void updateAgentPhone(int id, String newPhone) throws SQLException {
        String sql = "UPDATE agents SET phone = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPhone);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
            System.out.println("Телефон обновлен для ID=" + id);
        }
    }

    private static void deleteAgent(int id) throws SQLException {
        String sql = "DELETE FROM agents WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Агент ID=" + id + " удален.");
            } else {
                System.out.println("Агент ID=" + id + " не найден.");
            }
        }
    }
}