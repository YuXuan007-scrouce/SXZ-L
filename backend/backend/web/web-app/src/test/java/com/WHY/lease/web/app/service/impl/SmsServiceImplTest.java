package com.WHY.lease.web.app.service.impl;

import com.WHY.lease.web.app.service.SmsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;

@SpringBootTest
class SmsServiceImplTest {

    @Autowired
    private SmsService service;

    @Test
    void sendCode() {
        service.sendCode("18628861187","1234");
    }

    @Test
    void sendCode2() {
        HashMap<Object, Object> map = new HashMap<>();
    }
}