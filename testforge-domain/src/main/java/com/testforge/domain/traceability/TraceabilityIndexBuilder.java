package com.testforge.domain.traceability;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class TraceabilityIndexBuilder {

    private TraceabilityIndexBuilder() {
    }

    /**
     * Builds requirement -> test-case adjacency sets.
     * HashMap and HashSet avoid repeated linear scans and collapse duplicate links.
     */
    public static Map<Long, Set<Long>> build(Collection<TraceabilityLink> links) {
        Objects.requireNonNull(links, "links are required");

        Map<Long, Set<Long>> mutableIndex = new HashMap<>();
        for (TraceabilityLink link : links) {
            Objects.requireNonNull(link, "links cannot contain null");
            mutableIndex.computeIfAbsent(link.requirementId(), ignored -> new HashSet<>())
                    .add(link.testCaseId());
        }

        Map<Long, Set<Long>> result = mutableIndex.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> Collections.unmodifiableSet(new HashSet<>(entry.getValue()))
                ));
        return Collections.unmodifiableMap(result);
    }
}
