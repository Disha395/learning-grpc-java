package com.example.student_management.grpc;

import io.grpc.stub.StreamObserver;
import io.grpc.Status;

import org.springframework.grpc.server.service.GrpcService;

import com.example.student_management.dto.UpdateStudentDto;
import com.example.student_management.exception.StudentNotFoundException;
import com.example.student_management.entity.Student;
import com.example.student_management.service.StudentService;
import com.example.student_management.dto.CreateStudentDto;

import com.example.studentmanagement.proto.StudentServiceGrpc;
import com.example.studentmanagement.proto.CreateStudentRequest;
import com.example.studentmanagement.proto.CreateStudentResponse;
import com.example.studentmanagement.proto.GetStudentRequest;
import com.example.studentmanagement.proto.GetStudentResponse;
import com.example.studentmanagement.proto.GetAllStudentsRequest;
import com.example.studentmanagement.proto.GetAllStudentsResponse;
import com.example.studentmanagement.proto.UpdateStudentRequest;
import com.example.studentmanagement.proto.UpdateStudentResponse;
import com.example.studentmanagement.proto.DeleteStudentRequest;
import com.example.studentmanagement.proto.DeleteStudentResponse;

import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.List;


@GrpcService
public class StudentGrpcService
        extends StudentServiceGrpc.StudentServiceImplBase {

    private final Validator validator;
    private final StudentService studentService;

    private com.example.studentmanagement.proto.Student toProtoStudent(
            Student student) {

        return com.example.studentmanagement.proto.Student.newBuilder()
                .setId(student.getId())
                .setName(student.getName())
                .setAge(student.getAge())
                .setEmail(student.getEmail())
                .setDepartment(student.getDepartment())
                .build();
    }

    public StudentGrpcService(Validator validator, StudentService studentService) {
        this.validator = validator;
        this.studentService = studentService;
    }

    @Override
    public void createStudent(
            CreateStudentRequest request,
            StreamObserver<CreateStudentResponse> responseObserver) {

        CreateStudentDto dto = new CreateStudentDto();

        dto.setName(request.getName());
        dto.setAge(request.getAge());
        dto.setEmail(request.getEmail());
        dto.setDepartment(request.getDepartment());

        Set<ConstraintViolation<CreateStudentDto>> violations =
                validator.validate(dto);

        if (!violations.isEmpty()) {
            String errorMessage = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));

            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(errorMessage)
                            .asRuntimeException()
            );
            return;
        }

        Student student = new Student();

        student.setName(request.getName());
        student.setAge(request.getAge());
        student.setEmail(request.getEmail());
        student.setDepartment(request.getDepartment());

        Student savedStudent = studentService.createStudent(student);

        var protoStudent = toProtoStudent(savedStudent);

        CreateStudentResponse response = CreateStudentResponse.newBuilder()
                .setStudent(protoStudent)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getStudent(
            GetStudentRequest request,
            StreamObserver<GetStudentResponse> responseObserver) {

        Long id = request.getId();
        if (id <= 0) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("Student ID must be positive")
                            .asRuntimeException()
            );
            return;
        }
        Student student;

        try {
            student = studentService.getStudentById(id);
        } catch (StudentNotFoundException e) {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
            return;
        }
        var protoStudent = toProtoStudent(student);

        GetStudentResponse response = GetStudentResponse.newBuilder()
                .setStudent(protoStudent)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();



    }

    @Override
    public void getAllStudents(
            GetAllStudentsRequest request,
            StreamObserver<GetAllStudentsResponse> responseObserver) {

        List<Student> students = studentService.getAllStudents();


        GetAllStudentsResponse.Builder responseBuilder = GetAllStudentsResponse.newBuilder();

        for(Student student : students) {
            responseBuilder.addStudents(toProtoStudent(student));
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();

    }

    @Override
    public void updateStudent(
            UpdateStudentRequest request,
            StreamObserver<UpdateStudentResponse> responseObserver) {
        Long id = request.getId();
        if (id <= 0) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("Student ID must be positive")
                            .asRuntimeException()
            );
            return;
        }

        UpdateStudentDto dto = new UpdateStudentDto();

        dto.setName(request.getName());
        dto.setAge(request.getAge());
        dto.setEmail(request.getEmail());
        dto.setDepartment(request.getDepartment());

        Set<ConstraintViolation<UpdateStudentDto>> violations =
                validator.validate(dto);

        if (!violations.isEmpty()) {
            String errorMessage = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));

            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(errorMessage)
                            .asRuntimeException()
            );
            return;
        }

        Student updatedStudent = new Student();

        updatedStudent.setName(request.getName());
        updatedStudent.setAge(request.getAge());
        updatedStudent.setEmail(request.getEmail());
        updatedStudent.setDepartment(request.getDepartment());

        Student savedStudent;

        try {
            savedStudent = studentService.updateStudent(id, updatedStudent);
        } catch (StudentNotFoundException e) {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
            return;
        }
        var protoStudent = toProtoStudent(savedStudent);

        UpdateStudentResponse response = UpdateStudentResponse.newBuilder()
                .setStudent(protoStudent)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();


    }

    @Override
    public void deleteStudent(
            DeleteStudentRequest request,
            StreamObserver<DeleteStudentResponse> responseObserver
    ){
        Long id = request.getId();

        if (id <= 0) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription("Student ID must be positive")
                            .asRuntimeException()
            );
            return;
        }

        try {
            studentService.deleteStudent(id);
        } catch (StudentNotFoundException e) {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
            return;
        }
        DeleteStudentResponse response = DeleteStudentResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Student deleted successfully")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();    }


}