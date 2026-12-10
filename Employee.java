package com.shiguang.takeout.entity;

import lombok.Data;

@Data
public class Employee {
    private Long id;
    private String username;
    private String password;
    private String name;
    private String phone;
}