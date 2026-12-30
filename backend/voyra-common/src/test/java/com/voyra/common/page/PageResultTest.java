package com.voyra.common.page;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageResultTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void ofShouldBuildPageResultFromQuery() {
        PageQuery query = new PageQuery(2, 10);

        PageResult<String> result = PageResult.of(List.of("a", "b"), 25, query);

        assertEquals(List.of("a", "b"), result.records());
        assertEquals(25L, result.totalCount());
        assertEquals(2, result.pageNum());
        assertEquals(10, result.pageSize());
        assertEquals(3, result.totalPages());
    }

    @Test
    void totalPagesShouldHandleZeroExactAndSinglePageCounts() {
        PageQuery query = new PageQuery();

        assertEquals(0, PageResult.of(List.of(), 0, query).totalPages());
        assertEquals(2, PageResult.of(List.of(), 20, query).totalPages());
        assertEquals(3, PageResult.of(List.of(), 25, query).totalPages());
        assertEquals(1, PageResult.of(List.of(), 1, new PageQuery(1, 100)).totalPages());
    }

    @Test
    void emptyShouldReturnEmptyRecordsAndZeroTotals() {
        PageQuery query = new PageQuery(4, 20);

        PageResult<String> result = PageResult.empty(query);

        assertTrue(result.records().isEmpty());
        assertEquals(0L, result.totalCount());
        assertEquals(4, result.pageNum());
        assertEquals(20, result.pageSize());
        assertEquals(0, result.totalPages());
    }

    @Test
    void nullRecordsShouldBeNormalizedToEmptyList() {
        PageResult<String> result = PageResult.of(null, 0, new PageQuery());

        assertTrue(result.records().isEmpty());
    }

    @Test
    void totalPagesShouldBeDerivedFromTotalCountAndPageSize() {
        PageResult<String> result = new PageResult<>(List.of(), 25, 1, 10, 99);

        assertEquals(3, result.totalPages());
    }

    @Test
    void pageResultShouldSerializeWithContractFieldNames() throws JsonProcessingException {
        PageResult<String> result = PageResult.of(List.of("a", "b"), 25, new PageQuery(2, 10));

        JsonNode jsonNode = objectMapper.readTree(objectMapper.writeValueAsString(result));

        assertEquals(5, jsonNode.size());
        assertEquals("a", jsonNode.get("records").get(0).asText());
        assertEquals("b", jsonNode.get("records").get(1).asText());
        assertEquals(25L, jsonNode.get("totalCount").asLong());
        assertEquals(2, jsonNode.get("pageNum").asInt());
        assertEquals(10, jsonNode.get("pageSize").asInt());
        assertEquals(3, jsonNode.get("totalPages").asInt());
    }

    @Test
    void emptyPageResultShouldSerializeEmptyRecordsArray() throws JsonProcessingException {
        JsonNode jsonNode = objectMapper.readTree(
                objectMapper.writeValueAsString(PageResult.empty(new PageQuery())));

        assertTrue(jsonNode.get("records").isArray());
        assertTrue(jsonNode.get("records").isEmpty());
        assertFalse(jsonNode.has("traceId"));
    }

    @Test
    void pageResultShouldDeserializeRoundTrip() throws JsonProcessingException {
        PageResult<Item> result = PageResult.of(List.of(new Item("p1", "Product 1")), 1, new PageQuery());

        String json = objectMapper.writeValueAsString(result);
        PageResult<Item> restored = objectMapper.readValue(json, new TypeReference<PageResult<Item>>() {
        });

        assertEquals(result, restored);
    }

    record Item(String id, String name) {
    }
}
