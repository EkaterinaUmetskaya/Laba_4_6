import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {
    private final Connection conn;

    public EnrollmentDAO(Connection conn) {
        this.conn = conn;
    }

    public List<Enrollment> getAll() throws SQLException {
        List<Enrollment> enrollments = new ArrayList<>();
        String sql = "SELECT id, student_id, course_id FROM enrollments";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                enrollments.add(mapEnrollment(rs));
            }
        }
        return enrollments;
    }

    public Enrollment getById(int id) throws SQLException {
        String sql = "SELECT id, student_id, course_id FROM enrollments WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapEnrollment(rs);
                }
            }
        }
        return null;
    }

    public void insert(Enrollment e) throws SQLException {
        String sql = "INSERT INTO enrollments (student_id, course_id) OUTPUT INSERTED.id VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, e.getStudentId());
            ps.setInt(2, e.getCourseId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    e.setId(rs.getInt(1));
                }
            }
        }
    }

    // Записать студента на курс и вернуть созданную запись
    public Enrollment enrollStudent(int studentId, int courseId) throws SQLException {
        Enrollment enrollment = new Enrollment(studentId, courseId);
        insert(enrollment);
        return enrollment;
    }

    public void update(Enrollment e) throws SQLException {
        String sql = "UPDATE enrollments SET student_id = ?, course_id = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, e.getStudentId());
            ps.setInt(2, e.getCourseId());
            ps.setInt(3, e.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Удалить запись студента с конкретного курса
    public void removeEnrollment(int studentId, int courseId) throws SQLException {
        String sql = "DELETE FROM enrollments WHERE student_id = ? AND course_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        }
    }

    // Отчётная выборка «Имя студента — Курс» через JOIN
    public List<String> getStudentCourseReport() throws SQLException {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT s.name AS student_name, c.title AS course_title " +
                "FROM enrollments e " +
                "JOIN students s ON e.student_id = s.id " +
                "JOIN courses c ON e.course_id = c.id " +
                "ORDER BY s.name, c.title";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(rs.getString("student_name") + " — " + rs.getString("course_title"));
            }
        }
        return rows;
    }

    private Enrollment mapEnrollment(ResultSet rs) throws SQLException {
        return new Enrollment(
                rs.getInt("id"),
                rs.getInt("student_id"),
                rs.getInt("course_id")
        );
    }
}