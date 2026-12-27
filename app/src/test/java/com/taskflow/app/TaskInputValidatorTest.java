package com.taskflow.app;

import org.junit.Test;
import static org.junit.Assert.*;

public class TaskInputValidatorTest {
    @Test public void trimsWhitespace() {
        assertEquals("Buy groceries", TaskInputValidator.normalize("  Buy groceries  "));
    }

    @Test public void rejectsBlankInput() {
        assertFalse(TaskInputValidator.isValid("   "));
    }

    @Test public void acceptsNormalTask() {
        assertTrue(TaskInputValidator.isValid("Learn Android development"));
    }

    @Test public void rejectsMoreThan160Characters() {
        assertFalse(TaskInputValidator.isValid(new String(new char[161]).replace('\0', 'a')));
    }

    @Test public void acceptsExactly160Characters() {
        assertTrue(TaskInputValidator.isValid(new String(new char[160]).replace('\0', 'a')));
    }
}
