
package com.example.basics.client;

import com.example.basics.proto.GetStudentRequest;
import com.example.basics.proto.GetStudentResponse;
import com.example.basics.proto.StudentServiceGrpc;

import com.example.basics.security.JwtUtil;
import com.google.protobuf.InvalidProtocolBufferException;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.stub.ClientResponseObserver;
import io.grpc.stub.ClientCallStreamObserver;
import io.grpc.stub.MetadataUtils;
import io.grpc.stub.StreamObserver;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class GrpcClient {
    public static void main(String[] args) throws InvalidProtocolBufferException {
        //The channel represents the communication connection between the client and server
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9090)
                .usePlaintext() //disables TLS encryption for local development
                .build();

        try {
            String token = JwtUtil.generateToken("student-123");

            // Create metadata
            Metadata metadata = new Metadata();

            Metadata.Key<String> clientNameKey =
                    Metadata.Key.of(
                            "client-name",
                            Metadata.ASCII_STRING_MARSHALLER
                    );

            Metadata.Key<String> authKey =
                    Metadata.Key.of(
                            "authorization",
                            Metadata.ASCII_STRING_MARSHALLER
                    );

            metadata.put(clientNameKey, "student-portal");
//            metadata.put(authKey, "Bearer " + token);

            metadata.put(authKey, "Bearer invalid.token.here");

            // Create asynchronous stub
            StudentServiceGrpc.StudentServiceStub asyncStub =
                    StudentServiceGrpc.newStub(channel);

            // Attach metadata to stub
            StudentServiceGrpc.StudentServiceStub metadataStub =
                    asyncStub.withInterceptors(
                            MetadataUtils.newAttachHeadersInterceptor(metadata)
                    );

            CountDownLatch latch = new CountDownLatch(1);

            metadataStub.getStudent(
                    GetStudentRequest.newBuilder()
                            .setStudentId(1)
                            .build(),

                    new ClientResponseObserver<GetStudentRequest, GetStudentResponse>() {

                        @Override
                        public void beforeStart(
                                ClientCallStreamObserver<GetStudentRequest> requestStream) {
                            // Not needed for this metadata exercise
                        }

                        @Override
                        public void onNext(GetStudentResponse response) {
                            System.out.println(
                                    "Student: " + response.getStudent().getName()
                            );
                        }

                        @Override
                        public void onError(Throwable t) {
                            Status status = Status.fromThrowable(t);

                            System.out.println("Status: " + status.getCode());
                            System.out.println("Description: " + status.getDescription());

                            latch.countDown();
                        }

                        @Override
                        public void onCompleted() {
                            System.out.println("RPC completed!");
                            latch.countDown();
                        }
                    }
            );

            boolean completed = latch.await(10, TimeUnit.SECONDS);

            if (!completed) {
                System.out.println("Client timed out waiting for RPC");
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
            channel.shutdown();
        }

    }
}

//        StudentServiceGrpc.StudentServiceStub asyncStub =
//                StudentServiceGrpc.newStub(channel);
//
//
//
//        Metadata metadata = new Metadata();
//
//        /*
//        - Metadata() creates a metadata container.
//        - Metadata.Key.of() defines a metadata key.
//        - ASCII_STRING_MARSHALLER tells gRPC that the value is text.
//        - put() stores the key-value pair.
//         */
//        Metadata.Key<String> clientNameKey =
//                Metadata.Key.of(
//                        "client-name",
//                        Metadata.ASCII_STRING_MARSHALLER
//                );
//
//        metadata.put(clientNameKey, "student-portal");
//
//
//
//        try {
//            StudentServiceGrpc.StudentServiceStub asyncStub =
//                    StudentServiceGrpc.newStub(channel);
//
//            CountDownLatch latch = new CountDownLatch(1);
//            AtomicReference<ClientCallStreamObserver<GetStudentRequest>> callRef =
//                    new AtomicReference<>();
//
//            asyncStub.getStudent(
//                    GetStudentRequest.newBuilder()
//                            .setStudentId(1)
//                            .build(),
//
//                    new ClientResponseObserver<GetStudentRequest, GetStudentResponse>() {
//
//                        private ClientCallStreamObserver<GetStudentRequest> requestStream;
//
//                        @Override
//                        public void beforeStart(
//                                ClientCallStreamObserver<GetStudentRequest> requestStream) {
//
//                            callRef.set(requestStream);
//                        }
//                        @Override
//                        public void onNext(GetStudentResponse response) {
//                            System.out.println(
//                                    "Student: " + response.getStudent().getName()
//                            );
//                        }
//
//                        @Override
//                        public void onError(Throwable t) {
//                            System.out.println("RPC failed: " + t.getMessage());
//                            latch.countDown();
//                        }
//
//                        @Override
//                        public void onCompleted() {
//                            System.out.println("RPC completed!");
//                            latch.countDown();
//                        }
//                    }
//            );
//
//            Thread.sleep(1000);
//
//            callRef.get().cancel("User no longer needs this response", null);
//
//            boolean completed = latch.await(10, TimeUnit.SECONDS);
//
//            if (!completed) {
//                System.out.println("Client timed out waiting for RPC");
//            }
//
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//
//        } finally {
//            channel.shutdown();
//        }
//    }
//}



            //stub is a client-side proxy for calling the server's RPC methods
//        StudentServiceGrpc.StudentServiceBlockingStub stub =
//                StudentServiceGrpc.newBlockingStub(channel);
//
//
//        GetStudentRequest request = GetStudentRequest.newBuilder()
//                .setStudentId(1)
//                .build();
//////
//        try {
//            GetStudentResponse response = stub
//                    .withDeadlineAfter(7, TimeUnit.SECONDS)
//                    .getStudent(request);
//
//            System.out.println("Student ID: " + response.getStudent().getId());
//            System.out.println("Name: " + response.getStudent().getName());
//
//        } catch (StatusRuntimeException e) {
//            System.out.println("gRPC error: " + e.getStatus().getCode());
//            System.out.println("Description: " + e.getStatus().getDescription());
//
//        } finally {
//            channel.shutdown();
//        }



//        Iterator<Student> students = stub.getAllStudents(
//                GetStudentRequest.newBuilder().build()
//        );
//
//        while (students.hasNext()) {
//            Student student = students.next();
//
//            System.out.println("ID: " + student.getId());
//            System.out.println("Name: " + student.getName());
//            System.out.println("Email: " + student.getEmail());
//            System.out.println("----------------");
//        }

//        CountDownLatch latch = new CountDownLatch(1);
//
//        StudentServiceGrpc.StudentServiceStub asyncStub =
//                StudentServiceGrpc.newStub(channel);
//
//        StreamObserver<GetStudentResponse> responseObserver =
//                new StreamObserver<>() {
//
//                    @Override
//                    public void onNext(GetStudentResponse response) {
//                        System.out.println("Server response: "
//                                + response.getStudent().getName());
//                    }
//
//                    @Override
//                    public void onError(Throwable t) {
//                        System.out.println("Upload failed: " + t.getMessage());
//                        latch.countDown();
//                    }
//
//                    @Override
//                    public void onCompleted() {
//                        System.out.println("Upload completed!");
//                        latch.countDown();
//                    }
//                };
//
//        StreamObserver<Student> requestObserver =
//                asyncStub.uploadStudents(responseObserver);
//
//        requestObserver.onNext(
//                Student.newBuilder()
//                        .setId(1)
//                        .setName("Alex")
//                        .setEmail("alex@example.com")
//                        .setAge(22)
//                        .build()
//        );
//
//        requestObserver.onNext(
//                Student.newBuilder()
//                        .setId(2)
//                        .setName("John")
//                        .setEmail("john@example.com")
//                        .setAge(23)
//                        .build()
//        );
//
//        requestObserver.onNext(
//                Student.newBuilder()
//                        .setId(3)
//                        .setName("Sam")
//                        .setEmail("sam@example.com")
//                        .setAge(21)
//                        .build()
//        );
//
//        requestObserver.onCompleted();
//
//        try {
//            boolean completed = latch.await(10, TimeUnit.SECONDS);
//
//            if (!completed) {
//                System.out.println("Timed out waiting for server response");
//            }
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        } finally {
//            channel.shutdown();
//        }
//
//

//        StudentServiceGrpc.StudentServiceStub asyncStub =
//                StudentServiceGrpc.newStub(channel);
//        CountDownLatch latch = new CountDownLatch(1);
//
//        StreamObserver<Student> responseObserver = new StreamObserver<>() {
//
//            @Override
//            public void onNext(Student student) {
//                System.out.println("Server: " + student.getName());
//            }
//
//            @Override
//            public void onError(Throwable t) {
//                System.out.println("Chat error: " + t.getMessage());
//                latch.countDown();
//            }
//
//            @Override
//            public void onCompleted() {
//                System.out.println("Server finished sending messages!");
//                latch.countDown();
//            }        };
//
//        StreamObserver<Student> requestObserver =
//                asyncStub.chat(responseObserver);
//
//        requestObserver.onNext(
//                Student.newBuilder()
//                        .setId(1)
//                        .setName("Alex")
//                        .build()
//        );
//
//        requestObserver.onNext(
//                Student.newBuilder()
//                        .setId(2)
//                        .setName("John")
//                        .build()
//        );
//
//        requestObserver.onNext(
//                Student.newBuilder()
//                        .setId(3)
//                        .setName("Sam")
//                        .build()
//        );
//
//        requestObserver.onCompleted();
//
//        try {
//            boolean completed = latch.await(10, TimeUnit.SECONDS);
//
//            if (!completed) {
//                System.out.println("Timed out waiting for server");
//            }
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//        } finally {
//            channel.shutdown();
//        }

//        Student student = Student.newBuilder()
//                .setId(1)
//                .setName("Alex")
//                .setEmail("alex@example.com")
//                .setAge(22)
//                .build();
//
//        byte[] data = student.toByteArray(); //serialization
//        Student receivedStudent = Student.parseFrom(data); //deserialization
//
//        System.out.println("Original name: " + student.getName());
//
//        System.out.println("Serialized size: " + data.length + " bytes");
//
//        System.out.println("Deserialized name: " + receivedStudent.getName());


//        Student studentA = Student.newBuilder()
//                .setId(1)
//                .setName("Alex")
//                .build();
//
//        Student studentB = Student.newBuilder()
//                .setId(2)
//                .setName("Alexander")
//                .build();
//
//        System.out.println(studentA.toByteArray().length);
//        System.out.println(studentB.toByteArray().length);

        //encoding the field number  + wire type + field name

        //Wire type	Name	Used by
        //0	Varint	int32, int64, bool, enum
        //1	64-bit	double, fixed64
        //2	Length-delimited	string, bytes, nested messages, packed repeated fields
        //5	32-bit	float, fixed32

        /*
        Backward compatibility
Old reader + New data
New data can be read by an older version of the schema.

Example: An old Enrollment Service receives a Student message containing the newly added department field.

Forward compatibility
New reader + Old data
New data readers can understand messages produced by older versions.

Example: A new Enrollment Service receives a Student message that doesn't contain department.
         */












