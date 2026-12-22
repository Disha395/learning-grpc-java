package com.example.basics.server;

import com.example.basics.proto.GetStudentRequest;
import com.example.basics.proto.GetStudentResponse;
import com.example.basics.proto.Student;
import com.example.basics.proto.StudentServiceGrpc;
import com.example.basics.security.JwtContext;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

public class StudentServiceImpl
        extends StudentServiceGrpc.StudentServiceImplBase {

    @Override
    public void getStudent(
            GetStudentRequest request,
            StreamObserver<GetStudentResponse> responseObserver) {

        System.out.println("getStudent() invoked");
        long id = request.getStudentId();
        String userId = JwtContext.USER_ID.get();
        String role = JwtContext.USER_ROLE.get();

        System.out.println("Authenticated user: " + userId);
        System.out.println("User role: " + role);

if(id == 1){
    Student student = Student.newBuilder()
            .setId(id)
            .setName("Alex")
            .setDepartment("Computer Engineering")
            .setIsActive(true)
            .setAge(22)
            .build();

    GetStudentResponse response = GetStudentResponse.newBuilder()
            .setStudent(student)
            .build();


    // Simulate a slow server response
//    try {
//        Thread.sleep(5000);
//    } catch (InterruptedException e) {
//        Thread.currentThread().interrupt();
//        return;
//    }

    responseObserver.onNext(response); // onNext() sends the response to the client.

    responseObserver.onCompleted(); //onCompleted() tells gRPC that the server has finished sending responses

}else if (id <= 0){
    responseObserver.onError(
            Status.INVALID_ARGUMENT
                    .withDescription("Student Id must be positive")
                    .asRuntimeException()
    );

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
                .setDepartment("Computer Engineering")
                .setIsActive(true)
                .setAge(22)
                .build();

        Student student2 = Student.newBuilder()
                .setId(2)
                .setName("John")
                .setDepartment("Computer Engineering")
                .setIsActive(true)
                .setAge(23)
                .build();

        Student student3 = Student.newBuilder()
                .setId(3)
                .setName("Sam")
                .setDepartment("Computer Engineering")
                .setIsActive(true)
                .setAge(21)
                .build();

        responseObserver.onNext(student1);
        responseObserver.onNext(student2);
        responseObserver.onNext(student3);

        responseObserver.onCompleted();
    }

    @Override
    public StreamObserver<Student> uploadStudents(
            StreamObserver<GetStudentResponse> responseObserver) {

        return new StreamObserver<Student>() {

            private int count = 0;
                //The anonymous StreamObserver object maintains this variable as an instance field.
            @Override
            public void onNext(Student student) {
                System.out.println("Received student: " + student.getName());
                //This is possible because the same observer instance handles all messages belonging to that RPC.
                count++;
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Upload failed: " + t.getMessage());
            }

            @Override
            public void onCompleted() {

                GetStudentResponse response = GetStudentResponse.newBuilder()
                        .setStudent(
                                Student.newBuilder()
                                        .setId(count)
                                        .setName("Successfully uploaded " + count + " students")
                                        .build()
                        )
                        .build();

                responseObserver.onNext(response);
                responseObserver.onCompleted();
            }
        };
    }

    @Override
    public StreamObserver<Student> chat(
            StreamObserver<Student> responseObserver) {
        //This responseObserver is provided by gRPC. It allows the server to send messages to the client.

        return new StreamObserver<Student>() {

            @Override
            public void onNext(Student student) {

                System.out.println("Received: " + student.getName());

                Student response = Student.newBuilder()
                        .setId(student.getId())
                        .setName("Server received: " + student.getName())
                        .build();

                responseObserver.onNext(response);
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Chat error: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Client finished sending messages.");

                responseObserver.onCompleted();
            }
        };
    }




}

