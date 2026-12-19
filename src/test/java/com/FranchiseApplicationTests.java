package com;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@Disabled("Requiere MongoDB levantado; las pruebas unitarias no lo necesitan")
@SpringBootTest
class FranchiseApplicationTests {

	@Test
	void contextLoads() {
	}

}
