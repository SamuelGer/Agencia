package org.example.agencia;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class AgenciaApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgenciaApplication.class, args);
    }

}
