package com.mapler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

//@SpringBootApplication(scanBasePackages = {"com.mapler"})
@SpringBootApplication(scanBasePackages = {"com.mapler"}, exclude = DataSourceAutoConfiguration.class)
//@MapperScan(basePackages = {"com.mapler.com.mapler.mappers"})
public class WxLoginJavaApplication {
    public static void main(String[] args) {
        SpringApplication.run(WxLoginJavaApplication.class, args);
    }
}
