package com.example.basics.server;

import io.grpc.*;

public class MetadataInterceptor implements ServerInterceptor {

    private static final Metadata.Key<String> CLIENT_NAME =
            Metadata.Key.of(
                    "client-name",
                    Metadata.ASCII_STRING_MARSHALLER
            );

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        String clientName = headers.get(CLIENT_NAME);

        System.out.println("Client name: " + clientName);

        return next.startCall(call, headers);
    }
}