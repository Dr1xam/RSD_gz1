package com.ua.Brickmart;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class BrickmartApplicationTests {

	@Test
	void contextLoads() {
	}

}
