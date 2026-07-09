package kz.payouts.contracts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ContractsServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContractsServiceApplication.class, args);
    }
}
