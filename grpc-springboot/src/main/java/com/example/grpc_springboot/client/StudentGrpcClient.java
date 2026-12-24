package com.example.grpc_springboot.client;

import com.example.grpcspringboot.proto.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class StudentGrpcClient {
    public static void main(String[] args) {
        /*
        A channel represents the communication connection between the client and gRPC server.
        usePlaintext(): disables TLS encryption for local development.
         */
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();

//        CountDownLatch latch = new CountDownLatch(1);
//
//
//        try{
//            /*
//            A blocking stub makes synchronous RPC calls.
//            That means the client waits until the server returns a response or the call fails.
//             */
//            StudentServiceGrpc.StudentServiceStub stub = StudentServiceGrpc.newStub(channel);
//
//            //sending request
//            GetStudentRequest request = GetStudentRequest.newBuilder()
//                    .setId(1)
//                    .build();
//
//            //calling the rpc
//            stub.getStudent(request, new StreamObserver<GetStudentResponse>() {
//
//                @Override
//                public void onNext(GetStudentResponse response) {
//                    System.out.println("Student ID: " + response.getStudent().getId());
//                    System.out.println("Name: " + response.getStudent().getName());
//                    System.out.println("Age: " + response.getStudent().getAge());
//                    System.out.println("Department: " + response.getStudent().getDepartment());
//
//                }
//
//                @Override
//                public void onError(Throwable throwable) {
//                    throwable.printStackTrace();
//                    latch.countDown();
//
//                }
//
//                @Override
//                public void onCompleted() {
//                    System.out.println("RPC completed!");
//
//                    latch.countDown();
//
//                }
//            });
//            latch.await();
//
//            CountDownLatch streamingLatch = new CountDownLatch(1);
//
//            stub.getAllStudents(
//                    GetAllStudentsRequest.newBuilder().build(),
//                    new StreamObserver<Student>() {
//
//                        @Override
//                        public void onNext(Student student) {
//                            System.out.println("--------------------");
//                            System.out.println("ID: " + student.getId());
//                            System.out.println("Name: " + student.getName());
//                            System.out.println("Age: " + student.getAge());
//                            System.out.println("Department: " + student.getDepartment());
//                        }
//
//                        @Override
//                        public void onError(Throwable throwable) {
//                            throwable.printStackTrace();
//                            streamingLatch.countDown();
//                        }
//
//                        @Override
//                        public void onCompleted() {
//                            System.out.println("All students received!");
//                            streamingLatch.countDown();
//                        }
//                    }
//            );
//
//            streamingLatch.await();
//
//            CountDownLatch uploadLatch = new CountDownLatch(1);
//
//            /*
//            Observer	        Direction	        Responsibility
//            requestObserver	    Client → Server	    Sends students
//            responseObserver	Server → Client	    Receives final result
//             */
//            StreamObserver<UploadStudentsResponse> responseObserver =
//                    new StreamObserver<UploadStudentsResponse>() {
//
//                        @Override
//                        public void onNext(UploadStudentsResponse response) {
//                            System.out.println("Total received: " + response.getTotalReceived());
//                            System.out.println("Message: " + response.getMessage());
//                        }
//
//                        @Override
//                        public void onError(Throwable throwable) {
//                            throwable.printStackTrace();
//                            uploadLatch.countDown();
//                        }
//
//                        @Override
//                        public void onCompleted() {
//                            System.out.println("Upload RPC completed!");
//                            uploadLatch.countDown();
//                        }
//                    };
//
//            //This observer is how we send students to the server.
//            StreamObserver<Student> requestObserver =
//                    stub.uploadStudents(responseObserver);
//
//            Student student1 = Student.newBuilder()
//                    .setId(1)
//                    .setName("Alex")
//                    .setAge(22)
//                    .setDepartment("Computer Engineering")
//                    .build();
//
//            Student student2 = Student.newBuilder()
//                    .setId(2)
//                    .setName("John")
//                    .setAge(23)
//                    .setDepartment("Information Technology")
//                    .build();
//
//            Student student3 = Student.newBuilder()
//                    .setId(3)
//                    .setName("Sarah")
//                    .setAge(21)
//                    .setDepartment("Electronics")
//                    .build();
//
//            requestObserver.onNext(student1);
//            requestObserver.onNext(student2);
//            requestObserver.onNext(student3);
//
//            requestObserver.onCompleted();
//
//            uploadLatch.await();

       try{
           StudentServiceGrpc.StudentServiceStub stub = StudentServiceGrpc.newStub(channel);


           CountDownLatch chatLatch = new CountDownLatch(1);

           StreamObserver<ChatMessage> chatResponseObserver =
                   new StreamObserver<ChatMessage>() {
                       @Override
                       public void onNext(ChatMessage message) {
                           System.out.println(
                                   message.getSender() + ": " + message.getMessage()
                           );

                       }
                       @Override
                       public void onError(Throwable throwable) {
                           throwable.printStackTrace();
                           chatLatch.countDown();


                       }
                       @Override
                       public void onCompleted() {
                           System.out.println("Chat RPC completed!");
                           chatLatch.countDown();

                       }
                   };

           StreamObserver<ChatMessage> chatRequestObserver = stub.chatWithServer(chatResponseObserver);

           chatRequestObserver.onNext(
                   ChatMessage.newBuilder()
                           .setSender("Client")
                           .setMessage("Hello Server!")
                           .build()
           );

           chatRequestObserver.onNext(
                   ChatMessage.newBuilder()
                           .setSender("Client")
                           .setMessage("How are you?")
                           .build()
           );

           chatRequestObserver.onNext(
                   ChatMessage.newBuilder()
                           .setSender("Client")
                           .setMessage("I am learning gRPC!")
                           .build()
           );

           chatRequestObserver.onCompleted();

           chatLatch.await();




       }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }finally {
            channel.shutdown();

            //waits for the gRPC channel itself to finish shutting down
            try {
                if (!channel.awaitTermination(5, TimeUnit.SECONDS)) {
                    channel.shutdownNow();
                }
            } catch (InterruptedException e) {
                channel.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }


    }
}
