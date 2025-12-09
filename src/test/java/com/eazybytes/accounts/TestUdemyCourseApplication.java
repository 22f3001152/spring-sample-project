package com.eazybytes.accounts;

import org.springframework.boot.SpringApplication;

public class TestUdemyCourseApplication {

    public static void main(String[] args) {
        SpringApplication.from(AccountsApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
