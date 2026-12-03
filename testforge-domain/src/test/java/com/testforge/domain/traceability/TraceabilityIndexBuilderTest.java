package com.testforge.domain.traceability;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class TraceabilityIndexBuilderTest {

    @Test
    void groupsTestCasesByRequirementAndRemovesDuplicateLinks() {
        var index = TraceabilityIndexBuilder.build(List.of(
                new TraceabilityLink(1, 10),
                new TraceabilityLink(1, 11),
                new TraceabilityLink(1, 10),
                new TraceabilityLink(2, 10)
        ));

        assertEquals(Set.of(10L, 11L), index.get(1L));
        assertEquals(Set.of(10L), index.get(2L));
        assertEquals(2, index.size());
    }
}
