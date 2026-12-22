package com.example.basics.server;

import com.example.basics.security.JwtAuthInterceptor;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.ServerInterceptors;

import java.io.IOException;

public class GrpcServer {

    public static void main(String[] args) throws IOException, InterruptedException {

        Server server = ServerBuilder
                .forPort(9090) //configures the port the server listens on
                .addService(
                        ServerInterceptors.intercept(
                                new StudentServiceImpl(),
                                new MetadataInterceptor(),
                                new JwtAuthInterceptor()

                        )
                ) //registers the custom implementation so the server knows which code handles incoming RPCs
                .build(); //constructs the server

        server.start(); //starts accepting requests

        System.out.println("gRPC server started on port 9090");

        server.awaitTermination();
    }
}