package in.sp.main.repository;

import in.sp.main.entity.Course;
import in.sp.main.entity.Lecture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LectureRepository extends JpaRepository<Lecture, Long> {
    List<Lecture> findByCourseOrderByNumberAsc(Course course);
    
}
