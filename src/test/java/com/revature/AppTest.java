package com.revature;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static com.revature.App.createGreeting;

public class AppTest {

    @Test
    public void greetingWorks(){
        String result = createGreeting();
        Assertions.assertEquals("Hello world!", result);
    }

}
