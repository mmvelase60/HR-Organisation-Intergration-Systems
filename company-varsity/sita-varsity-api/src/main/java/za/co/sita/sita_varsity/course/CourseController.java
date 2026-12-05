package za.co.sita.sita_varsity.course;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseRepository courses;

    @GetMapping
    public List<Course> all() {
        return courses.findAll();
    }

    @GetMapping("/{id}")
    public Course one(@PathVariable Long id) {
        return courses.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Course create(@Valid @RequestBody CourseRequest request) {
        if (courses.existsByCodeIgnoreCase(request.code().trim()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Course code already exists");
        return courses.save(Course.builder().code(request.code().trim()).title(request.title().trim())
                .category(request.category().trim()).description(request.description())
                .durationHours(request.durationHours()).status(normalizeStatus(request.status()))
                .mandatory(request.mandatory()).build());
    }

    @PatchMapping("/{id}/status")
    @Transactional
    public Course status(@PathVariable Long id, @RequestParam String status) {
        Course course = one(id);
        course.setStatus(normalizeStatus(status));
        return courses.save(course);
    }

    private String normalizeStatus(String status) {
        String normalized = status == null || status.isBlank() ? "ACTIVE" : status.trim().toUpperCase();
        if (!normalized.equals("ACTIVE") && !normalized.equals("INACTIVE"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course status must be ACTIVE or INACTIVE");
        return normalized;
    }
}
