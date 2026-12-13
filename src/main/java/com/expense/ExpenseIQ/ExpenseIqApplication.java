package com.expense.ExpenseIQ;

import com.expense.ExpenseIQ.Config.AuthProperties;
import com.expense.ExpenseIQ.Config.UpstashRedisProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({AuthProperties.class, UpstashRedisProperties.class})
public class ExpenseIqApplication {

	public static void main(String[] args) {
		SpringApplication.run(ExpenseIqApplication.class, args);
	}

}
