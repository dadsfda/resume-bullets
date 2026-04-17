package com.example.assistant.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.TimeUnit;

/**
 * Web 层通用配置。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**")
			.allowedOrigins("*")
			.allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
			.allowedHeaders("*")
			.maxAge(3600);
	}

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		// 简历优化页在开发阶段频繁调整，禁用缓存避免浏览器继续使用旧脚本。
		CacheControl noCache = CacheControl.maxAge(0, TimeUnit.SECONDS)
			.noStore()
			.mustRevalidate();

		registry.addResourceHandler("/resume-bullets.html", "/resume-bullets.css", "/resume-bullets.js")
			.addResourceLocations("classpath:/static/")
			.setCacheControl(noCache);
	}
}
