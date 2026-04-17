package com.example.assistant.advisor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MyLoggerAdvisorTest {

	@Test
	void getNameReturnsSimpleClassName() {
		MyLoggerAdvisor advisor = new MyLoggerAdvisor();

		assertEquals("MyLoggerAdvisor", advisor.getName());
		assertEquals(0, advisor.getOrder());
	}
}
