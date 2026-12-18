package com.jitu.linkedIn.APIGateway;

//import com.jitu.linkedIn.APIGateway.filter.AuthenticationFilterGatewayFilterFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}
//	@Bean
//	public AuthenticationFilterGatewayFilterFactory authenticationFilterGatewayFilterFactory(
//			JwtService jwtService) {
//
//		return new AuthenticationFilterGatewayFilterFactory(jwtService);
//	}
}
