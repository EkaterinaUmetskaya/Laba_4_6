import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=university;encrypt=true;trustServerCertificate=true;integratedSecurity=true;";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(URL)) {
            StudentDAO studentDAO = new StudentDAO(conn);
            CourseDAO courseDAO = new CourseDAO(conn);
            EnrollmentDAO enrollmentDAO = new EnrollmentDAO(conn);

            Student s1 = new Student("Иван Петров", 20, "ИС-21");
            Student s2 = new Student("Анна Смирнова", 19, "ИС-22");
            studentDAO.insert(s1);
            studentDAO.insert(s2);

            Course c1 = new Course("Базы данных", 4);
            Course c2 = new Course("Программирование на Java", 5);
            courseDAO.insert(c1);
            courseDAO.insert(c2);

            Enrollment e1 = new Enrollment(s1.getId(), c1.getId());
            Enrollment e2 = new Enrollment(s1.getId(), c2.getId());
            enrollmentDAO.insert(e1);
            enrollmentDAO.insert(e2);

            System.out.println("=== Все студенты ===");
            studentDAO.getAll().forEach(System.out::println);

            System.out.println("=== Все курсы ===");
            courseDAO.getAll().forEach(System.out::println);

            System.out.println("=== Все записи на курсы ===");
            enrollmentDAO.getAll().forEach(System.out::println);

            Student found = studentDAO.getById(s1.getId());
            if (found != null) {
                found.setAge(21);
                found.setGroupName("ИС-31");
                studentDAO.update(found);
                System.out.println("Обновлённый студент: " + studentDAO.getById(found.getId()));
            }

            enrollmentDAO.delete(e2.getId());
            studentDAO.delete(s2.getId());
            System.out.println("=== Студенты после удаления ===");
            studentDAO.getAll().forEach(System.out::println);

        } catch (SQLException e) {
            System.out.println("Ошибка работы с БД: " + e.getMessage());
            e.printStackTrace();
        }
    }
}