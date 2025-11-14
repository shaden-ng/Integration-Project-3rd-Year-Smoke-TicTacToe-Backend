package com.example.tictactoeservice;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TicTacToeServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicTacToeServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner helloRunner() {
        return args -> System.out.println("Hello World & Hello Team 11");
    }

}
