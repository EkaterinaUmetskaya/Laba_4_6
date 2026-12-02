import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    private final Connection conn;

    public StudentDAO(Connection conn) {
        this.conn = conn;
    }

    public List<Student> getAll() throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, name, age, group_name FROM students";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                students.add(mapStudent(rs));
            }
        }
        return students;
    }

    public Student getById(int id) throws SQLException {
        String sql = "SELECT id, name, age, group_name FROM students WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapStudent(rs);
                }
            }
        }
        return null;
    }

    public void insert(Student s) throws SQLException {
        String sql = "INSERT INTO students (name, age, group_name) OUTPUT INSERTED.id VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setInt(2, s.getAge());
            ps.setString(3, s.getGroupName());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    s.setId(rs.getInt(1));
                }
            }
        }
    }

    public void update(Student s) throws SQLException {
        String sql = "UPDATE students SET name = ?, age = ?, group_name = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setInt(2, s.getAge());
            ps.setString(3, s.getGroupName());
            ps.setInt(4, s.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Поиск студентов по части имени (LIKE)
    public List<Student> findByNameLike(String namePart) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, name, age, group_name FROM students WHERE name LIKE ? ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + namePart + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapStudent(rs));
                }
            }
        }
        return students;
    }

    // Выборка студентов старше указанного возраста
    public List<Student> getOlderThan(int age) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, name, age, group_name FROM students WHERE age > ? ORDER BY age DESC, id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, age);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapStudent(rs));
                }
            }
        }
        return students;
    }

    // Сортировка студентов по возрасту
    public List<Student> getAllSortedByAge(boolean ascending) throws SQLException {
        List<Student> students = new ArrayList<>();
        String direction = ascending ? "ASC" : "DESC";
        String sql = "SELECT id, name, age, group_name FROM students ORDER BY age " + direction + ", id";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                students.add(mapStudent(rs));
            }
        }
        return students;
    }

    // Студенты, записанные на конкретный курс (JOIN)
    public List<Student> getByCourseTitle(String courseTitle) throws SQLException {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT s.id, s.name, s.age, s.group_name " +
                "FROM students s " +
                "JOIN enrollments e ON s.id = e.student_id " +
                "JOIN courses c ON e.course_id = c.id " +
                "WHERE c.title = ? " +
                "ORDER BY s.id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseTitle);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapStudent(rs));
                }
            }
        }
        return students;
    }

    // Подсчёт количества студентов
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    // Очистка таблицы студентов
    public void clearAll() throws SQLException {
        String sql = "DELETE FROM students";
        try (Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
        }
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("group_name")
        );
    }
}