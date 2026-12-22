package com.example.basics.security;

import io.grpc.*;

public class JwtAuthInterceptor implements ServerInterceptor {

    private static final Metadata.Key<String> AUTHORIZATION =
            Metadata.Key.of(
                    "authorization",
                    Metadata.ASCII_STRING_MARSHALLER
            );

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        String authHeader = headers.get(AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            call.close(
                    Status.UNAUTHENTICATED
                            .withDescription("Missing or invalid Authorization header"),
                    new Metadata()
            );

            return new ServerCall.Listener<>() {};
        }

        String token = authHeader.substring(7);

        if (!JwtUtil.validateToken(token)) {
            call.close(
                    Status.UNAUTHENTICATED
                            .withDescription("Invalid or expired JWT"),
                    new Metadata()
            );

            return new ServerCall.Listener<>() {};
        }

        return next.startCall(call, headers);
    }
}