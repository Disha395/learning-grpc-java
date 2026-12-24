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

    private final StudentService studentService;

    public StudentGrpcService(StudentService studentService) {
        this.studentService = studentService;
    }
    @Override
    public void getStudent(
            GetStudentRequest request,
            StreamObserver<GetStudentResponse> responseObserver) {

        String studentName = studentService.getStudentName(request.getId());

        Student student = Student.newBuilder()
                .setId(request.getId())
                .setName(studentName)
                .setAge(22)
                .setDepartment("Computer Engineering")
                .build();

        GetStudentResponse response = GetStudentResponse.newBuilder()
                .setStudent(student)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    //unary
//    @Override
//    public void getStudent(GetStudentRequest request, StreamObserver<GetStudentResponse> responseObserver) {
//        Student student = Student.newBuilder()
//                .setId(request.getId())
//                .setName("Alex")
//                .setAge(22)
//                .setDepartment("Computer Engineering")
//                .build();
//
//        GetStudentResponse response = GetStudentResponse.newBuilder()
//                .setStudent(student)
//                .build();
//
//        responseObserver.onNext(response);
//        responseObserver.onCompleted();
//    }

    //server streaming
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
    //client streaming
    public StreamObserver<Student> uploadStudents(
            StreamObserver<UploadStudentsResponse> responseObserver
    ){
        return new StreamObserver<Student>(){
            private int count = 0;

            @Override
            public void onNext(Student student) {
                count++;

                System.out.println("Received student: " + count);
                System.out.println("ID " + student.getId());
                System.out.println("Name " + student.getName());
            }

            @Override
            public void onError(Throwable throwable) {
                throwable.printStackTrace();
            }

            @Override
            public void onCompleted() {
                UploadStudentsResponse response = UploadStudentsResponse
                        .newBuilder()
                        .setTotalReceived(count)
                        .setMessage("Students uploaded successfully")
                        .build();
            }
        };
    }

    @Override
    public StreamObserver<ChatMessage> chatWithServer(
            StreamObserver<ChatMessage> responseObserver
    ) {
        return new StreamObserver<ChatMessage>() {
            @Override
            public void onNext(ChatMessage message) {
                System.out.println( message.getSender() + ": " + message.getMessage());

                ChatMessage response = ChatMessage.newBuilder()
                        .setSender("Server")
                        .setMessage("Received : " + message.getMessage())
                        .build();
                responseObserver.onNext(response);

            }

            @Override
            public void onError(Throwable throwable){
                throwable.printStackTrace();
            }

            @Override
            public void onCompleted() {
                System.out.println("Client finished chatting!");

                responseObserver.onCompleted();
            }
        };
    }
}
