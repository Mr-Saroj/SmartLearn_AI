package in.sp.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import in.sp.main.entity.StudentEnrolledCourse;
import java.util.List;

public interface StudentEnrolledCourseRepository extends JpaRepository<StudentEnrolledCourse, Long> {
    List<StudentEnrolledCourse> findByStudentId(Long studentId);
}
