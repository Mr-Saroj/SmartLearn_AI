package in.sp.main.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Optional;

import in.sp.main.entity.Teacher;
import in.sp.main.repository.TeacherRepository;

@RestController
@RequestMapping("/api/teacher")
@CrossOrigin(origins = "*")
public class TeacherController {

    private final TeacherRepository teacherRepository;

    public TeacherController(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    // Teacher Register
    @PostMapping("/register")
    public ResponseEntity<?> registerTeacher(@RequestBody Teacher teacher) {
        if (teacherRepository.findByEmail(teacher.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already exists"));
        }
        teacherRepository.save(teacher);
        return ResponseEntity.ok(Map.of("message", "Teacher registered successfully"));
    }

    // Teacher Login (updated to return teacher object)
    @PostMapping("/login")
    public ResponseEntity<?> loginTeacher(@RequestBody Teacher teacher) {
        Optional<Teacher> existing = teacherRepository.findByEmail(teacher.getEmail());

        if (existing.isPresent() && existing.get().getPassword().equals(teacher.getPassword())) {
            // Return the full teacher object including ID
            return ResponseEntity.ok(existing.get());
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid email or password"));
        }
    }
}
