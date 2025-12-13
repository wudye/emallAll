package com.mwu.autoConfig.demo.fieldObjectError;

public class UserDTODEMO {
    private String name;
    private Integer age;
    private String password;
    private String confirmPassword;

    public UserDTODEMO(String name, Integer age, String password, String confirmPassword) {
        this.name = name;
        this.age = age;
        this.password = password;
        this.confirmPassword = confirmPassword;
    }

    public String getName() { return name; }
    public Integer getAge() { return age; }
    public String getPassword() { return password; }
    public String getConfirmPassword() { return confirmPassword; }
}
