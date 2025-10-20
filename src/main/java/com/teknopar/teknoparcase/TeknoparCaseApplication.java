package com.teknopar.teknoparcase;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

@SpringBootApplication
@EntityScan(basePackages = {"com.teknopar.teknoparcase.model", "com.digerpaket.model"})
@EnableJpaRepositories(basePackages = {"com.teknopar.teknoparcase.repository"})
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
public class TeknoparCaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(TeknoparCaseApplication.class, args);
    }
}