package com.nicoferreyra.picadito;

import com.nicoferreyra.picadito.config.MyTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(MyTestConfiguration.class)
class PicaditoApplicationTests {

	@Test
	void contextLoads() {
	}

}
