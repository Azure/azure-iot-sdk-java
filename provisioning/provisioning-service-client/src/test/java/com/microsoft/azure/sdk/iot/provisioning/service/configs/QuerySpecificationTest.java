// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.configs;

import com.google.gson.JsonElement;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.provisioning.service.Helpers;

import static org.junit.Assert.*;

/**
 * Unit tests for Device Provisioning Service query Specification serializer
 * 100% methods, 100% lines covered
 */
public class QuerySpecificationTest
{
    private static final String VALID_QUERY = "SELECT * FROM enrollments";
    private static final String QUERY_JSON = "{\"query\":\"" + VALID_QUERY + "\"}";
    private static final int VALID_PAGE_SIZE = 20;
    private static final String VALID_CONTINUATION_TOKEN = "{\"token\":\"+RID:Defghij6KLMNOPQ==#RS:1#TRC:2#FPC:AUAAAAAAAAAJQABAAAAAAAk=\",\"range\":{\"min\":\"0123456789abcd\",\"max\":\"FF\"}}";

    /* SRS_QUERY_SPECIFICATION_21_001: [The constructor shall throw IllegalArgumentException if the provided query is null, empty, or invalid.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNullQuery() throws Exception
    {
        // arrange

        // act
        new QuerySpecification(null);

        // assert
    }

    /* SRS_QUERY_SPECIFICATION_21_001: [The constructor shall throw IllegalArgumentException if the provided query is null, empty, or invalid.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnEmptyQuery() throws Exception
    {
        // arrange

        // act
        new QuerySpecification("");

        // assert
    }

    /* SRS_QUERY_SPECIFICATION_21_001: [The constructor shall throw IllegalArgumentException if the provided query is null, empty, or invalid.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnInvalidQuery() throws Exception
    {
        // arrange

        // act
        new QuerySpecification("Invalid query");

        // assert
    }

    /* SRS_QUERY_SPECIFICATION_21_002: [The constructor shall store the provided `query`.] */
    @Test
    public void constructorStoreParameters() throws Exception
    {
        // arrange

        // act
        QuerySpecification querySpecification = new QuerySpecification(VALID_QUERY);

        // assert
        assertEquals(VALID_QUERY, TestReflection.getField(querySpecification, "query"));
    }

    /* SRS_QUERY_SPECIFICATION_21_003: [The toJsonElement shall return a JsonElement with the information in this class in a JSON format.] */
    @Test
    public void toJsonElementSucceed() throws Exception
    {
        // arrange
        QuerySpecification querySpecification = new QuerySpecification(VALID_QUERY);

        // act
        JsonElement json = querySpecification.toJsonElement();

        // assert
        Helpers.assertJson(QUERY_JSON, json.toString());
    }

    /* SRS_QUERY_SPECIFICATION_21_004: [The getQuery shall return a String with the stored query.] */
    @Test
    public void gettersSucceed() throws Exception
    {
        // arrange

        // act
        QuerySpecification querySpecification = new QuerySpecification(VALID_QUERY);

        // assert
        assertEquals(VALID_QUERY, querySpecification.getQuery());
    }

    /* SRS_QUERY_SPECIFICATION_21_005: [The QuerySpecification shall provide an empty constructor to make GSON happy.] */
    @Test
    public void emptyConstructorSucceed() throws Exception
    {
        // arrange

        // act
        QuerySpecification querySpecification = TestReflection.newInstance(QuerySpecification.class);

        // assert
        assertNotNull(querySpecification);
    }
}
