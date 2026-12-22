package com.example.basics.security;

import io.grpc.Context;

public class JwtContext {

    public static final Context.Key<String> USER_ID =
            Context.key("userId"); //Creates a key used to store and retrieve a value associated with the current RPC context.

    public static final Context.Key<String> USER_ROLE =
            Context.key("userRole");
}