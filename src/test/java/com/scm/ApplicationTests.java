package com.scm;

import com.scm.services.EmailService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApplicationTests {

    @Test
    void contextLoads() {
    }

    @Autowired
    private EmailService emailService;

    @Test
    void sendEmailTest() {
        emailService.sedEmail("abhishekkushwaha5331@gmail.com", "verify your account",
                "chick here to verify your account.");
    }
}
