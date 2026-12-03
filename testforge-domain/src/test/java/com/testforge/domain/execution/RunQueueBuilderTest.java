package com.testforge.domain.execution;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class RunQueueBuilderTest {

    private record TestCaseRef(long id, String title) {
    }

    @Test
    void preservesInputOrderInFifoQueue() {
        var cases = List.of(
                new TestCaseRef(3, "Login"),
                new TestCaseRef(7, "Logout"),
                new TestCaseRef(9, "Reset password")
        );

        var queue = RunQueueBuilder.build(cases, TestCaseRef::id);

        assertEquals(3L, queue.removeFirst().id());
        assertEquals(7L, queue.removeFirst().id());
        assertEquals(9L, queue.removeFirst().id());
        assertEquals(true, queue.isEmpty());
    }

    @Test
    void rejectsDuplicateCaseIds() {
        var cases = List.of(
                new TestCaseRef(3, "First"),
                new TestCaseRef(3, "Duplicate")
        );

        assertThrows(IllegalArgumentException.class,
                () -> RunQueueBuilder.build(cases, TestCaseRef::id));
    }

    @Test
    void rejectsNonPositiveIdentifiers() {
        var cases = List.of(new TestCaseRef(0, "Invalid"));

        assertThrows(IllegalArgumentException.class,
                () -> RunQueueBuilder.build(cases, TestCaseRef::id));
    }
}
