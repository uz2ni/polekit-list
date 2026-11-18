package com.yujamong.polememo;

import org.springframework.boot.SpringApplication;

public class TestPolememoApplication {

	public static void main(String[] args) {
		SpringApplication.from(PolememoApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
