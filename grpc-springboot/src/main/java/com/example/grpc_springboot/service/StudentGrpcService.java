package com.example.grpc_springboot.service;

import com.example.grpcspringboot.proto.GetStudentRequest;
import com.example.grpcspringboot.proto.GetStudentResponse;
import com.example.grpcspringboot.proto.Student;
import com.example.grpcspringboot.proto.StudentServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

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
}
