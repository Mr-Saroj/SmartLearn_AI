package in.sp.main.controller;

import in.sp.main.entity.Course;
import in.sp.main.entity.Lecture;
import in.sp.main.entity.Teacher;
import in.sp.main.repository.CourseRepository;
import in.sp.main.repository.TeacherRepository;
import in.sp.main.service.LectureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

@RestController
@RequestMapping("/api/lecture")
public class LectureController {

    @Autowired
    private LectureService lectureService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    // Save PDFs in user's home directory: cross-platform safe
    private final String uploadDir = System.getProperty("user.home") + File.separator + "uploads" + File.separator + "lectures";

    // ---------------- Add Lecture ----------------
    @PostMapping("/add")
    public ResponseEntity<?> addLecture(
            @RequestParam("title") String title,
            @RequestParam("number") Integer number,
            @RequestParam("courseId") Long courseId,
            @RequestParam("teacherId") Long teacherId,
            @RequestParam("pdfFile") MultipartFile pdfFile
    ) {
        try {
            Course course = courseRepository.findById(courseId).orElse(null);
            Teacher teacher = teacherRepository.findById(teacherId).orElse(null);

            if (course == null || teacher == null) {
                return ResponseEntity.badRequest().body("Invalid course or teacher ID");
            }

            // 1️⃣ Create folder if missing
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            // 2️⃣ Save PDF file with unique name
            String fileName = System.currentTimeMillis() + "_" + pdfFile.getOriginalFilename();
            File file = new File(dir, fileName);
            pdfFile.transferTo(file);
            System.out.println("Saved PDF to: " + file.getAbsolutePath());

            // 3️⃣ Save lecture to DB
            Lecture lecture = lectureService.addLecture(title, number, fileName, course, teacher);

            return ResponseEntity.ok(lecture);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error saving PDF file: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error adding lecture: " + e.getMessage());
        }
    }

    // ---------------- Get Lectures by Course ----------------
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Lecture>> getLecturesByCourse(@PathVariable Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) return ResponseEntity.notFound().build();

        List<Lecture> lectures = lectureService.getLecturesByCourse(course);
        return ResponseEntity.ok(lectures);
    }

    // ---------------- Serve PDF File ----------------
    @GetMapping("/file/{filename}")
    public ResponseEntity<?> getPdfFile(@PathVariable String filename) {
        try {
            File file = new File(uploadDir, filename);
            if (!file.exists()) return ResponseEntity.notFound().build();

            ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(file.toPath()));

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + file.getName() + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(file.length())
                    .body(resource);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error reading PDF file: " + e.getMessage());
        }
    }
    
}
