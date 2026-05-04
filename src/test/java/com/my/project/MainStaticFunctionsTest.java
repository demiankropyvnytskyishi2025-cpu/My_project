package com.my.project;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainStaticFunctionsTest {

    @Test
    void convertsBooleanToInt() {
        assertEquals(1, Main_Static_functions.bool_to_int(true));
        assertEquals(0, Main_Static_functions.bool_to_int(false));
    }
}
