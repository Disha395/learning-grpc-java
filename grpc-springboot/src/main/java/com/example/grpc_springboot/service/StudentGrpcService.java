package com.example.grpc_springboot.service;

import com.example.grpcspringboot.proto.*;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.util.List;

@GrpcService
/*
annotation registers the implementation as a Spring-managed gRPC service.
Spring gRPC discovers it and exposes it through the server
 */
public class StudentGrpcService
            extends StudentServiceGrpc.StudentServiceImplBase{

    @Override
    public void getStudent(GetStudentRequest request, StreamObserver<GetStudentResponse> responseObserver) {
        Student student = Student.newBuilder()
                .setId(request.getId())
                .setName("Alex")
                .setAge(22)
                .setDepartment("Computer Engineering")
                .build();

        GetStudentResponse response = GetStudentResponse.newBuilder()
                .setStudent(student)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getAllStudents(GetAllStudentsRequest request, StreamObserver<Student> responseObserver){

        Student student1 = Student.newBuilder()
                .setId(1)
                .setName("Alex")
                .setAge(22)
                .setDepartment("Computer Engineering")
                .build();

        Student student2 = Student.newBuilder()
                .setId(2)
                .setName("John")
                .setAge(23)
                .setDepartment("IT")
                .build();

        Student student3 = Student.newBuilder()
                .setId(3)
                .setName("Sarah")
                .setAge(21)
                .setDepartment("Electronics")
                .build();

        List<Student> students = List.of(
                student1,
                student2,
                student3
        );

        for (Student student : students) {
            responseObserver.onNext(student);
        }

        responseObserver.onCompleted();


    }
}
