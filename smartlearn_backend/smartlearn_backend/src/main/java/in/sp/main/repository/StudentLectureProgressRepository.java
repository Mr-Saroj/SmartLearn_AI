package in.sp.main.repository;

import in.sp.main.entity.StudentLectureProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudentLectureProgressRepository extends JpaRepository<StudentLectureProgress, Long> {
    // Find lecture progress for a specific student and lecture
    Optional<StudentLectureProgress> findByStudentIdAndLectureId(Long studentId, Long lectureId);
}
