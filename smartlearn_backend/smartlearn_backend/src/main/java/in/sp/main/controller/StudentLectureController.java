package in.sp.main.controller;

import in.sp.main.entity.Course;
import in.sp.main.entity.Lecture;
import in.sp.main.entity.StudentEnrolledCourse;
import in.sp.main.entity.StudentLectureProgress;
import in.sp.main.repository.CourseRepository;
import in.sp.main.repository.LectureRepository;
import in.sp.main.repository.StudentEnrolledCourseRepository;
import in.sp.main.repository.StudentLectureProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/student-lecture")
@CrossOrigin(origins = "*")
public class StudentLectureController {

    @Autowired
    private LectureRepository lectureRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private StudentEnrolledCourseRepository enrolledCourseRepository;

    @Autowired
    private StudentLectureProgressRepository progressRepository;

    // ---------------- Get all lectures for a student's enrolled course ----------------
    @GetMapping("/course/{courseId}/student/{studentId}")
    public ResponseEntity<?> getLecturesForStudent(
            @PathVariable Long courseId,
            @PathVariable Long studentId
    ) {
        // 1️⃣ Check if student is enrolled in this course
        Optional<StudentEnrolledCourse> enrolled = enrolledCourseRepository
                .findByStudentId(studentId)
                .stream()
                .filter(c -> c.getCourseId().equals(courseId))
                .findFirst();

        if (!enrolled.isPresent()) {
            return ResponseEntity.status(403)
                    .body("Student is not enrolled in this course");
        }

        // 2️⃣ Fetch the course entity
        Optional<Course> courseOpt = courseRepository.findById(courseId);
        if (!courseOpt.isPresent()) {
            return ResponseEntity.status(404).body("Course not found");
        }
        Course course = courseOpt.get();

        // 3️⃣ Fetch all lectures for this course, ordered by number
        List<Lecture> lectures = lectureRepository.findByCourseOrderByNumberAsc(course);

        // 4️⃣ Map lecture + student's completion status
        List<Map<String, Object>> lectureWithStatus = new ArrayList<>();
        for (Lecture lecture : lectures) {
            boolean completed = progressRepository
                    .findByStudentIdAndLectureId(studentId, lecture.getId())
                    .map(StudentLectureProgress::getCompleted)
                    .orElse(false);

            Map<String, Object> lectureMap = new HashMap<>();
            lectureMap.put("id", lecture.getId());
            lectureMap.put("title", lecture.getTitle());
            lectureMap.put("number", lecture.getNumber());
            lectureMap.put("pdfFileName", lecture.getPdfFileName());
            lectureMap.put("completedStatus", completed);

            lectureWithStatus.add(lectureMap);
        }

        return ResponseEntity.ok(lectureWithStatus);
    }

    // ---------------- Mark lecture as completed ----------------
    @PostMapping("/lecture/{lectureId}/student/{studentId}/complete")
    public ResponseEntity<?> markLectureComplete(
            @PathVariable Long lectureId,
            @PathVariable Long studentId
    ) {
        // Check if entry already exists
        StudentLectureProgress progress = progressRepository
                .findByStudentIdAndLectureId(studentId, lectureId)
                .orElse(new StudentLectureProgress(studentId, lectureId, true));

        progress.setCompleted(true);
        progressRepository.save(progress);

        return ResponseEntity.ok(progress);
    }
}
