package com.sitebuilder.backend;

import com.sitebuilder.backend.config.ShopeeProperties;
import com.sitebuilder.backend.config.TikTokProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({ShopeeProperties.class, TikTokProperties.class})
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}
