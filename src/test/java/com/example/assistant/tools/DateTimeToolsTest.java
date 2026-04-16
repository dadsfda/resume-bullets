package com.example.assistant.tools;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;

import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DateTimeToolsTest {

	@AfterEach
	void clearTimeZone() {
		LocaleContextHolder.resetLocaleContext();
	}

	@Test
	void getCurrentDateTimeUsesLocaleContextTimeZone() {
		LocaleContextHolder.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));

		String result = new DateTimeTools().getCurrentDateTime();

		assertTrue(result.endsWith("[Asia/Shanghai]"), "Result should include the LocaleContextHolder timezone");
		assertTrue(result.contains("+08:00"), "Result should include the timezone offset");
	}
}
