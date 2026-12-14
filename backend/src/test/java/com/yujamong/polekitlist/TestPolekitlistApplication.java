package com.yujamong.polekitlist;

import org.springframework.boot.SpringApplication;

public class TestPolekitlistApplication {

	public static void main(String[] args) {
		SpringApplication.from(PolekitlistApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
