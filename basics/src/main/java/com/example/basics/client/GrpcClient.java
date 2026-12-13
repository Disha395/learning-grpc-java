package com.example.basics.client;

import com.example.basics.proto.GetStudentRequest;
import com.example.basics.proto.GetStudentResponse;
import com.example.basics.proto.Student;
import com.example.basics.proto.StudentServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;

import java.util.Iterator;

public class GrpcClient {
    public static void main(String[] args) {
        //The channel represents the communication connection between the client and server
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext() //disables TLS encryption for local development
                .build();

        //stub is a client-side proxy for calling the server's RPC methods
        StudentServiceGrpc.StudentServiceBlockingStub stub =
                StudentServiceGrpc.newBlockingStub(channel);

        GetStudentRequest request = GetStudentRequest.newBuilder()
                .setStudentId(100)
                .build();
//
//        try {
//            GetStudentResponse response = stub.getStudent(request);
//
//            System.out.println("Student ID: " + response.getStudent().getId());
//            System.out.println("Name: " + response.getStudent().getName());
//
//        } catch (StatusRuntimeException e) {
//            System.out.println("gRPC error: " + e.getStatus().getCode());
//            System.out.println("Description: " + e.getStatus().getDescription());
//
//        } finally {
//            channel.shutdown();
//        }

        Iterator<Student> students = stub.getAllStudents(
                GetStudentRequest.newBuilder().build()
        );

        while (students.hasNext()) {
            Student student = students.next();

            System.out.println("ID: " + student.getId());
            System.out.println("Name: " + student.getName());
            System.out.println("Email: " + student.getEmail());
            System.out.println("----------------");
        }

    }
}
