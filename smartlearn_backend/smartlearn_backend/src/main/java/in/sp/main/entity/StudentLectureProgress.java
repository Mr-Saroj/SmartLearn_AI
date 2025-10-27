package in.sp.main.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "student_lecture_progress")
public class StudentLectureProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long studentId;
    private Long lectureId;
    private Boolean completed = false;

    public StudentLectureProgress() {}

    // ✅ Add this constructor
    public StudentLectureProgress(Long studentId, Long lectureId, Boolean completed) {
        this.studentId = studentId;
        this.lectureId = lectureId;
        this.completed = completed;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getLectureId() { return lectureId; }
    public void setLectureId(Long lectureId) { this.lectureId = lectureId; }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
}
