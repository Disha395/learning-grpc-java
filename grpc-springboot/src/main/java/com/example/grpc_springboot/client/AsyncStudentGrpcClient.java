
package com.example.grpc_springboot.client;

import com.example.grpcspringboot.proto.GetStudentRequest;
import com.example.grpcspringboot.proto.GetStudentResponse;
import com.example.grpcspringboot.proto.StudentServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;

import java.util.concurrent.CountDownLatch;

public class AsyncStudentGrpcClient {

    public static void main(String[] args) throws InterruptedException {

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext()
                .build();

        CountDownLatch latch = new CountDownLatch(1);

        try {
            StudentServiceGrpc.StudentServiceStub stub =
                    StudentServiceGrpc.newStub(channel);

            GetStudentRequest request = GetStudentRequest.newBuilder()
                    .setId(1)
                    .build();

            System.out.println("Sending request...");

            /*
            An asynchronous stub doesn't make the calling thread wait for the response.
            Instead, you provide a StreamObserver to handle the response when it arrives.
             */
            stub.getStudent(request, new StreamObserver<GetStudentResponse>() {

                @Override
                public void onNext(GetStudentResponse response) {
                    System.out.println("Received response!");
                    System.out.println("Student: "
                            + response.getStudent().getName());
                    System.out.println("Age: "
                            + response.getStudent().getAge());
                }

                @Override
                public void onError(Throwable throwable) {
                    System.out.println("RPC failed: " + throwable.getMessage());
                    latch.countDown();
                }

                @Override
                public void onCompleted() {
                    System.out.println("RPC completed!");
                    latch.countDown();
                }
            });

            System.out.println("Request sent. Client is free to do other work.");

            latch.await();

        } finally {
            channel.shutdown();
        }
    }
}
