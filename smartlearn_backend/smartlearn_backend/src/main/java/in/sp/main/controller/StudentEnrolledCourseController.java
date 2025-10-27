package in.sp.main.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import java.util.List;
import in.sp.main.entity.StudentEnrolledCourse;
import in.sp.main.repository.StudentEnrolledCourseRepository;

@RestController
@RequestMapping("/api/enroll")
@CrossOrigin(origins = "*")
public class StudentEnrolledCourseController {

    private final StudentEnrolledCourseRepository enrolledCourseRepository;

    public StudentEnrolledCourseController(StudentEnrolledCourseRepository enrolledCourseRepository) {
        this.enrolledCourseRepository = enrolledCourseRepository;
    }

    // ✅ Enroll a student to a course
    @PostMapping("/add")
    public ResponseEntity<StudentEnrolledCourse> enrollCourse(@RequestBody StudentEnrolledCourse enrolledCourse) {
        StudentEnrolledCourse savedCourse = enrolledCourseRepository.save(enrolledCourse);
        return new ResponseEntity<>(savedCourse, HttpStatus.CREATED);
    }

    // ✅ Get all enrolled courses for a student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<StudentEnrolledCourse>> getEnrolledCourses(@PathVariable Long studentId) {
        List<StudentEnrolledCourse> courses = enrolledCourseRepository.findByStudentId(studentId);
        return ResponseEntity.ok(courses);
    }
    
}
