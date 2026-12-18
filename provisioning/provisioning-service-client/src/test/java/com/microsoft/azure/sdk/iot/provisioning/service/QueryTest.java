// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service;

import com.microsoft.azure.sdk.iot.provisioning.service.transport.https.HttpMethod;
import com.microsoft.azure.sdk.iot.provisioning.service.transport.https.HttpResponse;
import com.microsoft.azure.sdk.iot.provisioning.service.configs.*;
import com.microsoft.azure.sdk.iot.provisioning.service.contract.ContractApiHttp;
import com.microsoft.azure.sdk.iot.provisioning.service.exceptions.*;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

/**
 * Unit tests for Query iterator.
 * 100% methods, 100% lines covered
 */
public class QueryTest
{
    private ContractApiHttp mockedContractApiHttp = mock(ContractApiHttp.class);

    private QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

    private QueryResult mockedQueryResult = mock(QueryResult.class);

    private HttpResponse mockedHttpResponse = mock(HttpResponse.class);

    /* SRS_QUERY_21_001: [The constructor shall throw IllegalArgumentException if the provided contractApiHttp is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnContractApiHttpNull() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = null;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final int pageSize = 10;

        // act
        TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // assert

        }
}

    /* SRS_QUERY_21_002: [The constructor shall throw IllegalArgumentException if the provided targetPath is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnTargetPathNull() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = null;
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final int pageSize = 10;

        // act
        TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // assert

        }
}

    /* SRS_QUERY_21_002: [The constructor shall throw IllegalArgumentException if the provided targetPath is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnTargetPathEmpty() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final int pageSize = 10;

        // act
        TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // assert

        }
}

    /* SRS_QUERY_21_003: [The constructor shall throw IllegalArgumentException if the provided querySpecification is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnQuerySpecificationNull() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = null;
        final int pageSize = 10;

        // act
        TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // assert

        }
}

    /* SRS_QUERY_21_004: [The constructor shall throw IllegalArgumentException if the provided pageSize is negative.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnPageSizeNegative() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final int pageSize = -10;

        // act
        TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // assert

        }
}

    /* SRS_QUERY_21_005: [The constructor shall store the provided `contractApiHttp` and `pageSize`.] */
    /* SRS_QUERY_21_006: [The constructor shall create and store a JSON from the provided querySpecification.] */
    /* SRS_QUERY_21_007: [The constructor shall create and store a queryPath adding `/query` to the provided `targetPath`.] */
    /* SRS_QUERY_21_008: [The constructor shall set continuationToken as null.] */
    /* SRS_QUERY_21_009: [The constructor shall set hasNext as true.] */
    @Test
    public void constructorStoresContractApiHttpAndPageSize() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final int pageSize = 10;


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);

        try
        {


        // act
        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // assert
        assertEquals(contractApiHttp, TestReflection.getField(query, "contractApiHttp"));
        assertEquals(pageSize, (int)TestReflection.getField(query, "pageSize"));
        assertEquals(querySpecificationJson, TestReflection.getField(query, "querySpecificationJson"));
        assertEquals(queryPath, TestReflection.getField(query, "queryPath"));
        assertNull(TestReflection.getField(query, "continuationToken"));
        assertTrue(TestReflection.getField(query, "hasNext"));

        }
        finally
        {
            verify(mockedQuerySpecification, times(1)).toJson();
        }

        }
}

    /* SRS_QUERY_21_010: [The hasNext shall return the store hasNext.] */
    @Test
    public void hasNextReturnsTrue() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final int pageSize = 10;


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);


        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // act - assert
        assertTrue(query.hasNext());

        }
}

    /* SRS_QUERY_21_010: [The hasNext shall return the store hasNext.] */
    @Test
    public void hasNextReturnsFalse() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final int pageSize = 10;
        final Map<String, String> headersResult = new HashMap<String, String>()
        {
            {
                put("x-ms-item-type", "enrollment");
            }
        };


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        when(mockedContractApiHttp.request(eq(HttpMethod.POST), eq(queryPath), any(Map.class), eq(querySpecificationJson))).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn("result".getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getHeaderFields()).thenReturn(headersResult);


        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        query.next();

        // act - assert
        assertFalse(query.hasNext());

        }
}

    /* SRS_QUERY_21_011: [The next shall throw NoSuchElementException if the hasNext is false.] */
    @Test (expected = NoSuchElementException.class)
    public void nextThrowsOnFalseHasNext() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final int pageSize = 10;
        final Map<String, String> headersResult = new HashMap<String, String>()
        {
            {
                put("x-ms-item-type", "enrollment");
            }
        };


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        when(mockedContractApiHttp.request(eq(HttpMethod.POST), eq(queryPath), any(Map.class), eq(querySpecificationJson))).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn("result".getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getHeaderFields()).thenReturn(headersResult);


        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        query.next();
        assertFalse(query.hasNext());

        // act
        query.next();

        // assert

        }
}

    /* SRS_QUERY_21_012: [If the pageSize is not 0, the next shall send the Http request with `x-ms-max-item-count=[pageSize]` in the header.] */
    /* SRS_QUERY_21_013: [If the continuationToken is not null or empty, the next shall send the Http request with `x-ms-continuation=[continuationToken]` in the header.] */
    /* SRS_QUERY_21_014: [The next shall send a Http request with a Http verb `POST`.] */
    @Test
    public void nextSendPageSizeAndContinuationTokeanIntoHttpHeader() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final String continuationToken = "validToken";
        final int pageSize = 10;
        final Map<String, String> headersSend = new HashMap<String, String>()
        {
            {
                put("x-ms-max-item-count", "10");
                put("x-ms-continuation", continuationToken);
            }
        };
        final Map<String, String> headersResult = new HashMap<String, String>()
        {
            {
                put("x-ms-item-type", "enrollment");
            }
        };


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        when(mockedContractApiHttp.request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn("result".getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getHeaderFields()).thenReturn(headersResult);

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // act
        query.next(continuationToken);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson);
            order1.verify(mockedHttpResponse, times(1)).getBody();
            order1.verify(mockedHttpResponse, times(1)).getHeaderFields();
        }

        }
}

    /* SRS_QUERY_21_012: [If the pageSize is not 0, the next shall send the Http request with `x-ms-max-item-count=[pageSize]` in the header.] */
    /* SRS_QUERY_21_013: [If the continuationToken is not null or empty, the next shall send the Http request with `x-ms-continuation=[continuationToken]` in the header.] */
    @Test
    public void nextSendWithoutPageSizeOrContinuationTokenIntoHttpHeader() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final Map<String, String> headersSend = new HashMap<>();
        final Map<String, String> headersResult = new HashMap<String, String>()
        {
            {
                put("x-ms-item-type", "enrollment");
            }
        };


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        when(mockedContractApiHttp.request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn("result".getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getHeaderFields()).thenReturn(headersResult);

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, 0);

        // act
        query.next();

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson);
            order1.verify(mockedHttpResponse, times(1)).getBody();
            order1.verify(mockedHttpResponse, times(1)).getHeaderFields();
        }

        }
}

    /* SRS_QUERY_21_015: [The next shall throw IllegalArgumentException if the Http request throws any ProvisioningServiceClientException.] */
    @Test (expected = IllegalArgumentException.class)
    public void nextThrowsOnRequestFailed() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(eq(HttpMethod.POST), eq(queryPath), any(Map.class), eq(querySpecificationJson));

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, 0);

        // act
        query.next();

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification, mockedContractApiHttp);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.POST), eq(queryPath), any(Map.class), eq(querySpecificationJson));
        }

        }
}

    /* SRS_QUERY_21_016: [The next shall create and return a new instance of the QueryResult using the `x-ms-item-type` as type, `x-ms-continuation` as the next continuationToken, and the message body.] */
    /* SRS_QUERY_21_017: [The next shall set hasNext as true if the continuationToken is not null, or false if it is null.] */
    @Test
    public void nextReturnsQueryResultWithContinuationToken() throws Exception
    {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final String continuationToken = "validToken";
        final String type = "validToken";
        final String bodyResult = "result";
        final Map<String, String> headersSend = new HashMap<>();
        final Map<String, String> headersResult = new HashMap<String, String>()
        {
            {
                put("x-ms-item-type", type);
                put("x-ms-continuation", continuationToken);
            }
        };


        java.util.List<MockedConstruction.Context> constructedQueryResultContexts = new java.util.ArrayList<>();
        try (MockedConstruction<QueryResult> constructedQueryResult = mockConstruction(QueryResult.class, (created, context) -> constructedQueryResultContexts.add(context)))
        {

        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        when(mockedContractApiHttp.request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(bodyResult.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getHeaderFields()).thenReturn(headersResult);

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, 0);

        // act
        QueryResult queryResult = query.next();

        // assert
        assertNotNull(queryResult);
        assertTrue(query.hasNext());

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson);
            order1.verify(mockedHttpResponse, times(1)).getBody();
            order1.verify(mockedHttpResponse, times(1)).getHeaderFields();
            assertEquals(1L, constructedQueryResultContexts.stream().filter(context -> context.arguments().size() == 3 && java.util.Objects.deepEquals(context.arguments().get(0), type) && java.util.Objects.deepEquals(context.arguments().get(1), bodyResult) && java.util.Objects.deepEquals(context.arguments().get(2), continuationToken)).count());
        }

        }
}

    /* SRS_QUERY_21_016: [The next shall create and return a new instance of the QueryResult using the `x-ms-item-type` as type, `x-ms-continuation` as the next continuationToken, and the message body.] */
    @Test
    public void nextSucceedOnNullType() throws Exception
    {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final String continuationToken = "validToken";
        final String type = "validToken";
        final String bodyResult = "result";
        final Map<String, String> headersSend = new HashMap<>();
        final Map<String, String> headersResult = new HashMap<String, String>()
        {
            {
                put("x-ms-item-type", null);
                put("x-ms-continuation", continuationToken);
            }
        };


        java.util.List<MockedConstruction.Context> constructedQueryResultContexts = new java.util.ArrayList<>();
        try (MockedConstruction<QueryResult> constructedQueryResult = mockConstruction(QueryResult.class, (created, context) -> constructedQueryResultContexts.add(context)))
        {

        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        when(mockedContractApiHttp.request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(bodyResult.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getHeaderFields()).thenReturn(headersResult);

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, 0);

        // act
        QueryResult queryResult = query.next();

        // assert
        assertNotNull(queryResult);
        assertTrue(query.hasNext());

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson);
            order1.verify(mockedHttpResponse, times(1)).getBody();
            order1.verify(mockedHttpResponse, times(1)).getHeaderFields();
            assertEquals(1L, constructedQueryResultContexts.stream().filter(context -> context.arguments().size() == 3 && java.util.Objects.deepEquals(context.arguments().get(0), null) && java.util.Objects.deepEquals(context.arguments().get(1), bodyResult) && java.util.Objects.deepEquals(context.arguments().get(2), continuationToken)).count());
        }

        }
}

    /* SRS_QUERY_21_016: [The next shall create and return a new instance of the QueryResult using the `x-ms-item-type` as type, `x-ms-continuation` as the next continuationToken, and the message body.] */
    /* SRS_QUERY_21_017: [The next shall set hasNext as true if the continuationToken is not null, or false if it is null.] */
    @Test
    public void nextSucceedOnNullContinuationToken() throws Exception
    {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final String continuationToken = "validToken";
        final String type = "validToken";
        final String bodyResult = "result";
        final Map<String, String> headersSend = new HashMap<>();
        final Map<String, String> headersResult = new HashMap<String, String>()
        {
            {
                put("x-ms-item-type", type);
                put("x-ms-continuation", null);
            }
        };


        java.util.List<MockedConstruction.Context> constructedQueryResultContexts = new java.util.ArrayList<>();
        try (MockedConstruction<QueryResult> constructedQueryResult = mockConstruction(QueryResult.class, (created, context) -> constructedQueryResultContexts.add(context)))
        {

        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        when(mockedContractApiHttp.request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(bodyResult.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getHeaderFields()).thenReturn(headersResult);

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, 0);

        // act
        QueryResult queryResult = query.next();

        // assert
        assertNotNull(queryResult);
        assertFalse(query.hasNext());

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson);
            order1.verify(mockedHttpResponse, times(1)).getBody();
            order1.verify(mockedHttpResponse, times(1)).getHeaderFields();
            assertEquals(1L, constructedQueryResultContexts.stream().filter(context -> context.arguments().size() == 3 && java.util.Objects.deepEquals(context.arguments().get(0), type) && java.util.Objects.deepEquals(context.arguments().get(1), bodyResult) && java.util.Objects.deepEquals(context.arguments().get(2), null)).count());
        }

        }
}

    /* SRS_QUERY_21_024: [The next shall throw IllegalArgumentException if the heepResponse contains a null body.] */
    @Test (expected = IllegalArgumentException.class)
    public void nextThrowsOnNullBody() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final Map<String, String> headersSend = new HashMap<>();


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        when(mockedContractApiHttp.request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(null);

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, 0);

        // act
        query.next();

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson);
            order1.verify(mockedHttpResponse, times(1)).getBody();
        }

        }
}

    /* SRS_QUERY_21_017: [The next shall set hasNext as true if the continuationToken is not null, or false if it is null.] */
    /* SRS_QUERY_21_017: [The next shall set hasNext as true if the continuationToken is not null, or false if it is null.] */
    @Test
    public void nextReturnsQueryResultWithoutContinuationToken() throws Exception
    {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final String queryPath = targetPath + "/query";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final String type = "validToken";
        final String bodyResult = "result";
        final Map<String, String> headersSend = new HashMap<>();
        final Map<String, String> headersResult = new HashMap<String, String>()
        {
            {
                put("x-ms-item-type", type);
            }
        };


        java.util.List<MockedConstruction.Context> constructedQueryResultContexts = new java.util.ArrayList<>();
        try (MockedConstruction<QueryResult> constructedQueryResult = mockConstruction(QueryResult.class, (created, context) -> constructedQueryResultContexts.add(context)))
        {

        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);
        when(mockedContractApiHttp.request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(bodyResult.getBytes(StandardCharsets.UTF_8));
        when(mockedHttpResponse.getHeaderFields()).thenReturn(headersResult);

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, 0);

        // act
        QueryResult queryResult = query.next();

        // assert
        assertNotNull(queryResult);
        assertFalse(query.hasNext());

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, queryPath, headersSend, querySpecificationJson);
            order1.verify(mockedHttpResponse, times(1)).getBody();
            order1.verify(mockedHttpResponse, times(1)).getHeaderFields();
            assertEquals(1L, constructedQueryResultContexts.stream().filter(context -> context.arguments().size() == 3 && java.util.Objects.deepEquals(context.arguments().get(0), type) && java.util.Objects.deepEquals(context.arguments().get(1), bodyResult) && java.util.Objects.deepEquals(context.arguments().get(2), null)).count());
        }

        }
}

    /* SRS_QUERY_21_018: [The next shall throw NoSuchElementException if the provided continuationToken is null or empty.] */
    @Test (expected = NoSuchElementException.class)
    public void nextThrowsOnNullContinuationToken() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, 0);

        // act
        query.next(null);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
        }

        }
}

    /* SRS_QUERY_21_018: [The next shall throw NoSuchElementException if the provided continuationToken is null or empty.] */
    @Test (expected = NoSuchElementException.class)
    public void nextThrowsOnEmptyContinuationToken() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);

        try
        {

        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, 0);

        // act
        query.next("");

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
        }

        }
}

    /* SRS_QUERY_21_019: [The next shall store the provided continuationToken.] */
    /* SRS_QUERY_21_020: [The next shall return the next page of results by calling the next().] */
    @Test
    public void nextStoreContinuationToken() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String continuationToken = "validToken";
        final String querySpecificationJson = "validJson";

        class MockedQuery extends Query
        {
            MockedQuery()
            {
                super(contractApiHttp, targetPath, querySpecification, 0);
            }

            @Override
            public QueryResult next()
            {
                return mockedQueryResult;
            }
        }


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);

        try
        {

        MockedQuery mockedQuery = new MockedQuery();

        // act
        QueryResult queryResult = mockedQuery.next(continuationToken);

        // assert
        assertEquals(continuationToken, TestReflection.getField(mockedQuery, "continuationToken"));
        assertEquals(mockedQueryResult, queryResult);

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedQuerySpecification);
            order1.verify(mockedQuerySpecification, times(1)).toJson();
        }

        }
}

    /* SRS_QUERY_21_021: [The getPageSize shall return the stored pageSize.] */
    @Test
    public void getPageSizeReturnsPageSize() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final int pageSize = 10;


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);


        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // act - assert
        assertEquals(pageSize, query.getPageSize());

        }
}

    /* SRS_QUERY_21_022: [The setPageSize shall throw IllegalArgumentException if the provided pageSize is negative.] */
    @Test (expected = IllegalArgumentException.class)
    public void setPageSizeThrowsOnNegativePageSize() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final int pageSize = 10;


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);


        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // act
        query.setPageSize(-10);

        // assert

        }
}

    /* SRS_QUERY_21_023: [The setPageSize shall store the new pageSize value.] */
    @Test
    public void setPageSizeChangePageSize() throws Exception
    {
        try (MockedConstruction<QueryResult> results = mockConstruction(QueryResult.class,
                withSettings().defaultAnswer(delegatesTo(mockedQueryResult))))
        {
        // arrange
        final ContractApiHttp contractApiHttp = mockedContractApiHttp;
        final String targetPath = "enrollments";
        final QuerySpecification querySpecification = mockedQuerySpecification;
        final String querySpecificationJson = "validJson";
        final int pageSize = 10;


        when(mockedQuerySpecification.toJson()).thenReturn(querySpecificationJson);


        Query query = TestReflection.newInstance(Query.class, new Class[]{ContractApiHttp.class, String.class, QuerySpecification.class, Integer.class},
                contractApiHttp, targetPath, querySpecification, pageSize);

        // act
        query.setPageSize(20);

        // assert
        assertEquals(20, (int)TestReflection.getField(query, "pageSize"));

        }
}
}
