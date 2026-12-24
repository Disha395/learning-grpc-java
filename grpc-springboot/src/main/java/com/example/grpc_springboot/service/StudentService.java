package com.example.grpc_springboot.service;

import org.springframework.stereotype.Service;

@Service
public class StudentService {

    public String getStudentName(long id){
        return "Alex";
    }
}
