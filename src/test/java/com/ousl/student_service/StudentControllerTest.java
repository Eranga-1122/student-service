
package com.ousl.student_service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

class StudentControllerTest {

    private StudentRepository repository;
    private StudentController controller;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(StudentRepository.class);
        controller = new StudentController();

        ReflectionTestUtils.setField(
            controller, "repository", repository
        );
    }

    @Test
    void getAllStudentsReturnsRecords() {
        Student student = new Student();
        student.setName("Test Student");
        student.setEmail("test@example.com");

        when(repository.findAll())
            .thenReturn(List.of(student));

        List<Student> result = controller.getAllStudents();

        assertEquals(1, result.size());
        assertEquals("Test Student", result.get(0).getName());
    }

    @Test
    void updateStudentReturnsNotFoundForMissingId() {
        when(repository.findById(999L))
            .thenReturn(Optional.empty());

        var response = controller.updateStudent(
            999L, new Student()
        );

        assertEquals(404, response.getStatusCode().value());
    }

    @Test
    void deleteStudentReturnsNotFoundForMissingId() {
        when(repository.existsById(999L))
            .thenReturn(false);

        var response = controller.deleteStudent(999L);

        assertEquals(404, response.getStatusCode().value());
    }
}
