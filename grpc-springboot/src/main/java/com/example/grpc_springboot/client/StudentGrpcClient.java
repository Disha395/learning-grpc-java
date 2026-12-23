package com.example.grpc_springboot.client;

import com.example.grpcspringboot.proto.GetStudentRequest;
import com.example.grpcspringboot.proto.GetStudentResponse;
import com.example.grpcspringboot.proto.StudentServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

import java.util.concurrent.CountDownLatch;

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

        CountDownLatch latch = new CountDownLatch(1);


        try{
            /*
            A blocking stub makes synchronous RPC calls.
            That means the client waits until the server returns a response or the call fails.
             */
            StudentServiceGrpc.StudentServiceStub stub = StudentServiceGrpc.newStub(channel);

            //sending request
            GetStudentRequest request = GetStudentRequest.newBuilder()
                    .setId(1)
                    .build();

            //calling the rpc
            stub.getStudent(request, new StreamObserver<GetStudentResponse>() {

                @Override
                public void onNext(GetStudentResponse response) {
                    System.out.println("Student ID: " + response.getStudent().getId());
                    System.out.println("Name: " + response.getStudent().getName());
                    System.out.println("Age: " + response.getStudent().getAge());
                    System.out.println("Department: " + response.getStudent().getDepartment());

                }

                @Override
                public void onError(Throwable throwable) {
                    throwable.printStackTrace();
                    latch.countDown();

                }

                @Override
                public void onCompleted() {
                    System.out.println("RPC completed!");

                    latch.countDown();

                }
            });
            latch.await();

        }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
