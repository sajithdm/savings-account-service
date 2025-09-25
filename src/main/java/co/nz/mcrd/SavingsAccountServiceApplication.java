package co.nz.mcrd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SavingsAccountServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(SavingsAccountServiceApplication.class, args);
	}
}
