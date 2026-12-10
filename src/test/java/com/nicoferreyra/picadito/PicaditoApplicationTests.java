package com.nicoferreyra.picadito;

import com.nicoferreyra.picadito.config.MyTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@Import(MyTestConfiguration.class)
@ActiveProfiles("test")
class PicaditoApplicationTests {

	@Test
	void contextLoads() {
	}

}
