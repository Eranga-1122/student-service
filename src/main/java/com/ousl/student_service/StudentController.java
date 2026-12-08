
package com.ousl.student_service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // READ - Get all students
    @GetMapping
    public List<StudentDto> getAllStudents() {
        return repository.findAll()
                .stream()
                .map(StudentDto::fromEntity)
                .toList();
    }

    // CREATE - Add a student
    @PostMapping
    public StudentDto createStudent(@RequestBody StudentDto input) {
        Student student = new Student(input.name(), input.email());
        Student saved = repository.save(student);

        return StudentDto.fromEntity(saved);
    }

    // UPDATE - Update an existing student
    @PutMapping("/{id}")
    public ResponseEntity<StudentDto> updateStudent(
            @PathVariable Long id,
            @RequestBody StudentDto input) {

        return repository.findById(id)
                .map(student -> {
                    student.setName(input.name());
                    student.setEmail(input.email());

                    Student saved = repository.save(student);
                    return ResponseEntity.ok(StudentDto.fromEntity(saved));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE - Delete an existing student
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
