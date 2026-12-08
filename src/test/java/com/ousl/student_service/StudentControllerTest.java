
package com.ousl.student_service;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StudentControllerTest {

    private final StudentRepository repository =
            mock(StudentRepository.class);

    private final StudentController controller =
            new StudentController(repository);

    @Test
    void getAllStudentsTest() {
        Student student = new Student("Imesha", "imesha@example.com");
        student.setId(1L);

        when(repository.findAll()).thenReturn(List.of(student));

        List<StudentDto> result = controller.getAllStudents();

        assertEquals(1, result.size());
        assertEquals(Long.valueOf(1L), result.get(0).id());
        assertEquals("Imesha", result.get(0).name());
        assertEquals("imesha@example.com", result.get(0).email());
    }

    @Test
    void getAllStudentsEmptyTest() {
        when(repository.findAll()).thenReturn(List.of());

        assertTrue(controller.getAllStudents().isEmpty());
    }

    @Test
    void createStudentTest() {
        when(repository.save(any(Student.class)))
                .thenAnswer(invocation -> {
                    Student student = invocation.getArgument(0);
                    student.setId(1L);
                    return student;
                });

        StudentDto input =
                new StudentDto(null, "Imesha", "imesha@example.com");

        StudentDto result = controller.createStudent(input);

        assertEquals(Long.valueOf(1L), result.id());
        assertEquals("Imesha", result.name());
        assertEquals("imesha@example.com", result.email());

        verify(repository).save(any(Student.class));
    }

    @Test
    void updateStudentSuccessTest() {
        Student existing = new Student("Old", "old@example.com");
        existing.setId(1L);

        when(repository.findById(1L))
                .thenReturn(Optional.of(existing));

        when(repository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StudentDto input =
                new StudentDto(null, "New", "new@example.com");

        var response = controller.updateStudent(1L, input);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("New", response.getBody().name());
        assertEquals("new@example.com", response.getBody().email());
    }

    @Test
    void updateStudentNotFoundTest() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        StudentDto input =
                new StudentDto(null, "Test", "test@example.com");

        var response = controller.updateStudent(99L, input);

        assertEquals(404, response.getStatusCode().value());
        verify(repository, never()).save(any(Student.class));
    }

    @Test
    void deleteStudentSuccessTest() {
        when(repository.existsById(1L)).thenReturn(true);

        var response = controller.deleteStudent(1L);

        assertEquals(204, response.getStatusCode().value());
        verify(repository).deleteById(1L);
    }

    @Test
    void deleteStudentNotFoundTest() {
        when(repository.existsById(99L)).thenReturn(false);

        var response = controller.deleteStudent(99L);

        assertEquals(404, response.getStatusCode().value());
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void studentDtoTest() {
        Student student = new Student("Imesha", "imesha@example.com");
        student.setId(5L);

        StudentDto dto = StudentDto.fromEntity(student);

        assertEquals(Long.valueOf(5L), dto.id());
        assertEquals("Imesha", dto.name());
        assertEquals("imesha@example.com", dto.email());
    }

    @Test
    void studentEntityTest() {
        Student student = new Student();

        student.setId(5L);
        student.setName("Test");
        student.setEmail("test@example.com");

        assertEquals(Long.valueOf(5L), student.getId());
        assertEquals("Test", student.getName());
        assertEquals("test@example.com", student.getEmail());
    }
}
