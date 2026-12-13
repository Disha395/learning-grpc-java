package com.example.basics.server;

import com.example.basics.proto.GetStudentRequest;
import com.example.basics.proto.GetStudentResponse;
import com.example.basics.proto.Student;
import com.example.basics.proto.StudentServiceGrpc;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

public class StudentServiceImpl
        extends StudentServiceGrpc.StudentServiceImplBase {

    @Override
    public void getStudent(
            GetStudentRequest request,
            StreamObserver<GetStudentResponse> responseObserver) {

        long id = request.getStudentId();

if(id == 1){
    Student student = Student.newBuilder()
            .setId(id)
            .setName("Alex")
            .setEmail("alex@example.com")
            .setAge(22)
            .build();

    GetStudentResponse response = GetStudentResponse.newBuilder()
            .setStudent(student)
            .build();

    responseObserver.onNext(response); // onNext() sends the response to the client.
    responseObserver.onCompleted(); //onCompleted() tells gRPC that the server has finished sending responses

}else{
    responseObserver.onError(
            Status.NOT_FOUND
                    .withDescription("Student not found with ID " + id)
                    .asRuntimeException()
    );
}


    }

    @Override
    public void getAllStudents(
            GetStudentRequest request,
            StreamObserver<Student> responseObserver) {

        Student student1 = Student.newBuilder()
                .setId(1)
                .setName("Alex")
                .setEmail("alex@example.com")
                .setAge(22)
                .build();

        Student student2 = Student.newBuilder()
                .setId(2)
                .setName("John")
                .setEmail("john@example.com")
                .setAge(23)
                .build();

        Student student3 = Student.newBuilder()
                .setId(3)
                .setName("Sam")
                .setEmail("sam@example.com")
                .setAge(21)
                .build();

        responseObserver.onNext(student1);
        responseObserver.onNext(student2);
        responseObserver.onNext(student3);

        responseObserver.onCompleted();
    }

}