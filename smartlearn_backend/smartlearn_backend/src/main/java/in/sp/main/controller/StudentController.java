package in.sp.main.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

import in.sp.main.entity.Student;
import in.sp.main.repository.StudentRepository;

@RestController
@RequestMapping("/api/student")
@CrossOrigin(origins = "*")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // ✅ Register Student
    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody Student student) {
        Optional<Student> existingStudent = studentRepository.findByEmail(student.getEmail());
        if (existingStudent.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Email already exists"));
        }

        Student savedStudent = studentRepository.save(student);
        return ResponseEntity.ok(savedStudent); // ✅ return full saved student data
    }
    

    // ✅ Login Student
    @PostMapping("/login")
    public ResponseEntity<?> loginStudent(@RequestBody Student loginData) {
        Optional<Student> existingStudent = studentRepository.findByEmail(loginData.getEmail());

        if (existingStudent.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Email not registered"));
        }

        Student student = existingStudent.get();

        if (!student.getPassword().equals(loginData.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid password"));
        }

        // ✅ Return full student object so frontend can access ID, name, etc.
        return ResponseEntity.ok(student);
    }

    // ✅ Get All Students (optional for admin/debug)
    @GetMapping("/all")
    public ResponseEntity<?> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        return ResponseEntity.ok(students);
    }

    // ✅ Get Single Student by ID (optional for fetching profile info)
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable Long id) {
        Optional<Student> student = studentRepository.findById(id);
        if (student.isPresent()) {
            return ResponseEntity.ok(student.get());
        } else {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Student not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

}
