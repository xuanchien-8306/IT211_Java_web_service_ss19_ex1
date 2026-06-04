package com.bai_01;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@SpringBootApplication
public class Bai01Application {

    public static void main(String[] args) {
        SpringApplication.run(Bai01Application.class, args);

        Date now = new Date();

        long expirationMs = TimeUnit.MINUTES.toMillis(15);

        Date expiryDate = new Date(now.getTime() + expirationMs);

        System.out.println("Thời gian hiện tại: " + now);
        System.out.println("Thời gian hết hạn: " + expiryDate);

        long diffMinutes =
                (expiryDate.getTime() - now.getTime()) / 1000 / 60;

        System.out.println("Token hết hạn sau: "
                + diffMinutes + " phút");
    }

}
