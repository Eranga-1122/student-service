
package com.ousl.student_service;

public record StudentDto(Long id, String name, String email) {

    public static StudentDto fromEntity(Student student) {
        return new StudentDto(
                student.getId(),
                student.getName(),
                student.getEmail()
        );
    }
}
