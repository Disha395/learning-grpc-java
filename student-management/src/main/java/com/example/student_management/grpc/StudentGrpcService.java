package com.example.student_management.grpc;

import com.example.student_management.entity.Student;
import com.example.student_management.service.StudentService;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;
import com.example.studentmanagement.proto.StudentServiceGrpc;
import com.example.studentmanagement.proto.CreateStudentRequest;
import com.example.studentmanagement.proto.CreateStudentResponse;
import com.example.studentmanagement.proto.GetStudentRequest;
import com.example.studentmanagement.proto.GetStudentResponse;
import com.example.studentmanagement.proto.GetAllStudentsRequest;
import com.example.studentmanagement.proto.GetAllStudentsResponse;
import com.example.studentmanagement.proto.UpdateStudentRequest;
import com.example.studentmanagement.proto.UpdateStudentResponse;
import com.example.studentmanagement.proto.DeleteStudentRequest;
import com.example.studentmanagement.proto.DeleteStudentResponse;

import java.util.List;


@GrpcService
public class StudentGrpcService
        extends StudentServiceGrpc.StudentServiceImplBase {

    private final StudentService studentService;

    private com.example.studentmanagement.proto.Student toProtoStudent(
            Student student) {

        return com.example.studentmanagement.proto.Student.newBuilder()
                .setId(student.getId())
                .setName(student.getName())
                .setAge(student.getAge())
                .setEmail(student.getEmail())
                .setDepartment(student.getDepartment())
                .build();
    }

    public StudentGrpcService(StudentService studentService) {
        this.studentService = studentService;
    }

    @Override
    public void createStudent(
            CreateStudentRequest request,
            StreamObserver<CreateStudentResponse> responseObserver) {

        Student student = new Student();

        student.setName(request.getName());
        student.setAge(request.getAge());
        student.setEmail(request.getEmail());
        student.setDepartment(request.getDepartment());

        Student savedStudent = studentService.createStudent(student);

        var protoStudent = toProtoStudent(savedStudent);

        CreateStudentResponse response = CreateStudentResponse.newBuilder()
                .setStudent(protoStudent)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getStudent(
            GetStudentRequest request,
            StreamObserver<GetStudentResponse> responseObserver) {

        Long id = request.getId();
        Student student = studentService.getStudentById(id);

        var protoStudent = toProtoStudent(student);

        GetStudentResponse response = GetStudentResponse.newBuilder()
                .setStudent(protoStudent)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();



    }

    @Override
    public void getAllStudents(
            GetAllStudentsRequest request,
            StreamObserver<GetAllStudentsResponse> responseObserver) {

        List<Student> students = studentService.getAllStudents();

        GetAllStudentsResponse.Builder responseBuilder = GetAllStudentsResponse.newBuilder();

        for(Student student : students) {
            responseBuilder.addStudents(toProtoStudent(student));
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();

    }

    @Override
    public void updateStudent(
            UpdateStudentRequest request,
            StreamObserver<UpdateStudentResponse> responseObserver) {
        Long id = request.getId();

        Student updatedStudent = new Student();

        updatedStudent.setName(request.getName());
        updatedStudent.setAge(request.getAge());
        updatedStudent.setEmail(request.getEmail());
        updatedStudent.setDepartment(request.getDepartment());

        Student savedStudent = studentService.updateStudent(id, updatedStudent);

        var protoStudent = toProtoStudent(savedStudent);

        UpdateStudentResponse response = UpdateStudentResponse.newBuilder()
                .setStudent(protoStudent)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();


    }

    @Override
    public void deleteStudent(
            DeleteStudentRequest request,
            StreamObserver<DeleteStudentResponse> responseObserver
    ){
        Long id = request.getId();

        studentService.deleteStudent(id);

        DeleteStudentResponse response = DeleteStudentResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Student deleted successfully")
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();    }


}