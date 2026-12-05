package com.testforge.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DefectWorkflowTest {
    @Test void allowsExpectedLifecycleTransitions(){
        assertTrue(DefectWorkflow.canTransition("NEW","CONFIRMED"));
        assertTrue(DefectWorkflow.canTransition("CONFIRMED","IN_PROGRESS"));
        assertTrue(DefectWorkflow.canTransition("IN_PROGRESS","FIXED"));
        assertTrue(DefectWorkflow.canTransition("FIXED","RETEST"));
        assertTrue(DefectWorkflow.canTransition("RETEST","CLOSED"));
        assertTrue(DefectWorkflow.canTransition("CLOSED","REOPENED"));
    }
    @Test void rejectsSkippingAndTerminalTransitions(){
        assertFalse(DefectWorkflow.canTransition("NEW","CLOSED"));
        assertFalse(DefectWorkflow.canTransition("REJECTED","IN_PROGRESS"));
        assertFalse(DefectWorkflow.canTransition(null,"NEW"));
        assertThrows(IllegalArgumentException.class,()->DefectWorkflow.requireTransition("NEW","FIXED"));
    }
}
