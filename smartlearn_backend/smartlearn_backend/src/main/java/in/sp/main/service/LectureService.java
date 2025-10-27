package in.sp.main.service;

import in.sp.main.entity.Course;
import in.sp.main.entity.Lecture;
import in.sp.main.entity.Teacher;
import in.sp.main.repository.LectureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LectureService {

    @Autowired
    private LectureRepository lectureRepository;

    // Save lecture
    public Lecture addLecture(String title, Integer number, String pdfFileName, Course course, Teacher teacher) {
        Lecture lecture = new Lecture();
        lecture.setTitle(title);
        lecture.setNumber(number);
        lecture.setPdfFileName(pdfFileName);
        lecture.setCourse(course);
        lecture.setTeacher(teacher);
        return lectureRepository.save(lecture);
    }

    // Get lectures by course
    public List<Lecture> getLecturesByCourse(Course course) {
        return lectureRepository.findByCourseOrderByNumberAsc(course);
    }
}
