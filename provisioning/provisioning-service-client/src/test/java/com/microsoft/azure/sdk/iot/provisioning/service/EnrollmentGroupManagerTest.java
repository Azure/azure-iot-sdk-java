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

import static org.junit.Assert.*;

/**
 * Unit tests for EnrollmentGroup Manager.
 * 100% methods, 100% lines covered
 */
public class EnrollmentGroupManagerTest
{
    private ContractApiHttp mockedContractApiHttp = mock(ContractApiHttp.class);

    private HttpResponse mockedHttpResponse = mock(HttpResponse.class);

    EnrollmentGroupManager createEnrollmentGroupManager()
    {
        return TestReflection.invoke(
                EnrollmentGroupManager.class, "createFromContractApiHttp",
                new Class[]{ContractApiHttp.class}, mockedContractApiHttp);

    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_001: [The constructor shall throw IllegalArgumentException if the provided ContractApiHttp is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNull() throws Exception
    {
        // arrange
        // act
        TestReflection.newInstance(EnrollmentGroupManager.class, new Class[]{ContractApiHttp.class}, (ContractApiHttp)null);

        // assert
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_004: [The factory shall create a new instance of this.] */
    @Test
    public void factoryCreatesNewInstanceSucceed() throws Exception
    {
        // arrange
        // act
        EnrollmentGroupManager enrollmentGroupManager = TestReflection.invoke(
                EnrollmentGroupManager.class, "createFromContractApiHttp",
                new Class[]{ContractApiHttp.class}, mockedContractApiHttp);

        // assert
        assertNotNull(enrollmentGroupManager);
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_005: [The createOrUpdate shall throw IllegalArgumentException if the provided enrollmentGroup is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void createOrUpdateThrowsOnNullEnrollment() throws Exception
    {
        // arrange
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        // act
        TestReflection.invoke(enrollmentGroupManager, "createOrUpdate", new Class[] {EnrollmentGroup.class}, (EnrollmentGroup)null);

        // assert
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_006: [The createOrUpdate shall send a Http request for the path `enrollmentGroups/[enrollmentGroupId]`.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_007: [The createOrUpdate shall send a Http request with a body with the enrollmentGroup content in JSON format.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_008: [The createOrUpdate shall send a Http request with a Http verb `PUT`.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_011: [The createOrUpdate shall return an EnrollmentGroup object created from the body of the response for the Http request .] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_045: [If the enrollmentGroup contains eTag, the createOrUpdate shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void createOrUpdateRequestSucceed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);
        final EnrollmentGroup mockedEnrollmentGroupResponse = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        final String enrollmentGroupPayload = "validJson";
        final String resultPayload = "validJson";
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        java.util.List<MockedConstruction.Context> constructedEnrollmentGroupContexts = new java.util.ArrayList<>();
        try (MockedConstruction<EnrollmentGroup> constructedEnrollmentGroup = mockConstruction(EnrollmentGroup.class, withSettings().defaultAnswer(delegatesTo(mockedEnrollmentGroupResponse)), (created, context) -> constructedEnrollmentGroupContexts.add(context)))
        {

        when(mockedEnrollmentGroup.getEnrollmentGroupId()).thenReturn(enrollmentGroupId);
        when(mockedEnrollmentGroup.toJson()).thenReturn(enrollmentGroupPayload);
        when(mockedEnrollmentGroup.getEtag()).thenReturn(null);
        when(mockedContractApiHttp.request(eq(HttpMethod.PUT), eq(enrollmentGroupPath), any(Map.class), eq(enrollmentGroupPayload))).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(resultPayload.getBytes(StandardCharsets.UTF_8));

        try
        {


        // act
        EnrollmentGroup response = TestReflection.invoke(enrollmentGroupManager, "createOrUpdate", new Class[] {EnrollmentGroup.class}, mockedEnrollmentGroup);

        // assert
        assertNotNull(response);

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedEnrollmentGroup, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedEnrollmentGroup, times(1)).getEnrollmentGroupId();
            order1.verify(mockedEnrollmentGroup, times(1)).toJson();
            order1.verify(mockedEnrollmentGroup, times(1)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.PUT), eq(enrollmentGroupPath), any(Map.class), eq(enrollmentGroupPayload));
            order1.verify(mockedHttpResponse, times(1)).getBody();
            assertEquals(1L, constructedEnrollmentGroupContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), resultPayload)).count());
        }

        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_045: [If the enrollmentGroup contains eTag, the createOrUpdate shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void createOrUpdateRequestWithEtagSucceed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);
        final EnrollmentGroup mockedEnrollmentGroupResponse = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        final String enrollmentGroupPayload = "validJson";
        final String resultPayload = "validJson";
        final String eTag = "validEtag";
        final Map<String, String> headerParameters = new HashMap<String, String>()
        {
            {
                put("If-Match", eTag);
            }
        };
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        java.util.List<MockedConstruction.Context> constructedEnrollmentGroupContexts = new java.util.ArrayList<>();
        try (MockedConstruction<EnrollmentGroup> constructedEnrollmentGroup = mockConstruction(EnrollmentGroup.class, withSettings().defaultAnswer(delegatesTo(mockedEnrollmentGroupResponse)), (created, context) -> constructedEnrollmentGroupContexts.add(context)))
        {

        when(mockedEnrollmentGroup.getEnrollmentGroupId()).thenReturn(enrollmentGroupId);
        when(mockedEnrollmentGroup.toJson()).thenReturn(enrollmentGroupPayload);
        when(mockedEnrollmentGroup.getEtag()).thenReturn(eTag);
        when(mockedContractApiHttp.request(HttpMethod.PUT, enrollmentGroupPath, headerParameters, enrollmentGroupPayload)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(resultPayload.getBytes(StandardCharsets.UTF_8));

        try
        {


        // act
        EnrollmentGroup response = TestReflection.invoke(enrollmentGroupManager, "createOrUpdate", new Class[] {EnrollmentGroup.class}, mockedEnrollmentGroup);

        // assert
        assertNotNull(response);

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedEnrollmentGroup, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedEnrollmentGroup, times(1)).getEnrollmentGroupId();
            order1.verify(mockedEnrollmentGroup, times(1)).toJson();
            order1.verify(mockedEnrollmentGroup, times(2)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.PUT, enrollmentGroupPath, headerParameters, enrollmentGroupPayload);
            order1.verify(mockedHttpResponse, times(1)).getBody();
            assertEquals(1L, constructedEnrollmentGroupContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), resultPayload)).count());
        }

        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_042: [The createOrUpdate shall throw ProvisioningServiceClientServiceException if the heepResponse contains a null body.] */
    @Test (expected = ProvisioningServiceClientServiceException.class)
    public void createOrUpdateRequestTrowsOnNullBody() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        final String enrollmentGroupPayload = "validJson";
        final String resultPayload = "validJson";
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedEnrollmentGroup.getEnrollmentGroupId()).thenReturn(enrollmentGroupId);
        when(mockedEnrollmentGroup.toJson()).thenReturn(enrollmentGroupPayload);
        when(mockedEnrollmentGroup.getEtag()).thenReturn(null);
        when(mockedContractApiHttp.request(eq(HttpMethod.PUT), eq(enrollmentGroupPath), any(Map.class), eq(enrollmentGroupPayload))).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(null);

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "createOrUpdate", new Class[] {EnrollmentGroup.class}, mockedEnrollmentGroup);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedEnrollmentGroup, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedEnrollmentGroup, times(1)).getEnrollmentGroupId();
            order1.verify(mockedEnrollmentGroup, times(1)).toJson();
            order1.verify(mockedEnrollmentGroup, times(1)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.PUT), eq(enrollmentGroupPath), any(Map.class), eq(enrollmentGroupPayload));
            order1.verify(mockedHttpResponse, times(1)).getBody();
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_009: [The createOrUpdate shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void createOrUpdateRequestTransportFailed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        final String enrollmentGroupPayload = "validJson";
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedEnrollmentGroup.getEnrollmentGroupId()).thenReturn(enrollmentGroupId);
        when(mockedEnrollmentGroup.toJson()).thenReturn(enrollmentGroupPayload);
        when(mockedEnrollmentGroup.getEtag()).thenReturn(null);
        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(eq(HttpMethod.PUT), eq(enrollmentGroupPath), any(Map.class), eq(enrollmentGroupPayload));

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "createOrUpdate", new Class[] {EnrollmentGroup.class}, mockedEnrollmentGroup);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.PUT), eq(enrollmentGroupPath), any(Map.class), eq(enrollmentGroupPayload));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_010: [The createOrUpdate shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientInternalServerErrorException.class)
    public void createOrUpdateServiceReportedFail() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        final String enrollmentGroupPayload = "validJson";
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedEnrollmentGroup.getEnrollmentGroupId()).thenReturn(enrollmentGroupId);
        when(mockedEnrollmentGroup.toJson()).thenReturn(enrollmentGroupPayload);
        when(mockedEnrollmentGroup.getEtag()).thenReturn(null);
        doThrow(new ProvisioningServiceClientInternalServerErrorException()).when(mockedContractApiHttp).request(eq(HttpMethod.PUT), eq(enrollmentGroupPath), any(Map.class), eq(enrollmentGroupPayload));

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "createOrUpdate", new Class[] {EnrollmentGroup.class}, mockedEnrollmentGroup);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.PUT), eq(enrollmentGroupPath), any(Map.class), eq(enrollmentGroupPayload));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_020: [The get shall throw IllegalArgumentException if the provided enrollmentGroupId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void getThrowsOnNullEnrollmentGroupId() throws Exception
    {
        // arrange
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        // act
        TestReflection.invoke(enrollmentGroupManager, "get", new Class[] {String.class}, (String)null);

        // assert
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_020: [The get shall throw IllegalArgumentException if the provided enrollmentGroupId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void getThrowsOnEmptyEnrollmentGroupId() throws Exception
    {
        // arrange
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        // act
        TestReflection.invoke(enrollmentGroupManager, "get", new Class[] {String.class}, (String)"");

        // assert
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_021: [The get shall send a Http request for the path `enrollmentGroups/[enrollmentGroupId]`.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_022: [The get shall send a Http request with a Http verb `GET`.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_025: [The get shall return an EnrollmentGroup object created from the body of the response for the Http request .] */
    @Test
    public void getRequestSucceed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroupResponse = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        final String resultPayload = "validJson";
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        java.util.List<MockedConstruction.Context> constructedEnrollmentGroupContexts = new java.util.ArrayList<>();
        try (MockedConstruction<EnrollmentGroup> constructedEnrollmentGroup = mockConstruction(EnrollmentGroup.class, withSettings().defaultAnswer(delegatesTo(mockedEnrollmentGroupResponse)), (created, context) -> constructedEnrollmentGroupContexts.add(context)))
        {

        when(mockedContractApiHttp.request(HttpMethod.GET, enrollmentGroupPath, null, "")).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(resultPayload.getBytes(StandardCharsets.UTF_8));

        try
        {


        // act
        EnrollmentGroup response = TestReflection.invoke(enrollmentGroupManager, "get", new Class[] {String.class}, enrollmentGroupId);

        // assert
        assertNotNull(response);

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, enrollmentGroupPath, null, "");
            order1.verify(mockedHttpResponse, times(1)).getBody();
            assertEquals(1L, constructedEnrollmentGroupContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), resultPayload)).count());
        }

        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_043: [The get shall throw ProvisioningServiceClientServiceException if the heepResponse contains a null body.] */
    @Test (expected = ProvisioningServiceClientServiceException.class)
    public void getRequestThrowsOnNullBody() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedContractApiHttp.request(HttpMethod.GET, enrollmentGroupPath, null, "")).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(null);

        try
        {


        // act
        EnrollmentGroup response = TestReflection.invoke(enrollmentGroupManager, "get", new Class[] {String.class}, enrollmentGroupId);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, enrollmentGroupPath, null, "");
            order1.verify(mockedHttpResponse, times(1)).getBody();
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_023: [The get shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void getRequestTransportFailed() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(HttpMethod.GET, enrollmentGroupPath, null, "");

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "get", new Class[] {String.class}, enrollmentGroupId);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, enrollmentGroupPath, null, "");
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_024: [The get shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void getRequestServiceReportedFail() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(HttpMethod.GET, enrollmentGroupPath, null, "");

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "get", new Class[] {String.class}, enrollmentGroupId);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, enrollmentGroupPath, null, "");
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_026: [The delete shall throw IllegalArgumentException if the provided enrollmentGroup is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void deleteEnrollmentThrowsOnNullEnrollment() throws Exception
    {
        // arrange
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {EnrollmentGroup.class}, (EnrollmentGroup)null);

        // assert
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_027: [The delete shall send a Http request for the path `enrollmentGroups/[enrollmentGroupId]`.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_028: [If the enrollmentGroup contains eTag, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_029: [The delete shall send a Http request with a Http verb `DELETE`.] */
    @Test
    public void deleteEnrollmentRequestWithEtagSucceed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String eTag = "validETag";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        final Map<String, String> headerParameters = new HashMap<String, String>()
        {
            {
                put("If-Match", eTag);
            }
        };
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedEnrollmentGroup.getEnrollmentGroupId()).thenReturn(enrollmentGroupId);
        when(mockedEnrollmentGroup.getEtag()).thenReturn(eTag);
        when(mockedContractApiHttp.request(HttpMethod.DELETE, enrollmentGroupPath, headerParameters, "")).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {EnrollmentGroup.class}, mockedEnrollmentGroup);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedEnrollmentGroup, mockedContractApiHttp);
            order1.verify(mockedEnrollmentGroup, times(1)).getEnrollmentGroupId();
            order1.verify(mockedEnrollmentGroup, times(2)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.DELETE, enrollmentGroupPath, headerParameters, "");
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_028: [If the enrollmentGroup contains eTag, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void deleteEnrollmentRequestWithoutEtagSucceed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedEnrollmentGroup.getEnrollmentGroupId()).thenReturn(enrollmentGroupId);
        when(mockedEnrollmentGroup.getEtag()).thenReturn(null);
        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {EnrollmentGroup.class}, mockedEnrollmentGroup);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedEnrollmentGroup, mockedContractApiHttp);
            order1.verify(mockedEnrollmentGroup, times(1)).getEnrollmentGroupId();
            order1.verify(mockedEnrollmentGroup, times(1)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_030: [The delete shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void deleteEnrollmentRequestTransportFailed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String eTag = "validETag";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedEnrollmentGroup.getEnrollmentGroupId()).thenReturn(enrollmentGroupId);
        when(mockedEnrollmentGroup.getEtag()).thenReturn(eTag);
        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {EnrollmentGroup.class}, mockedEnrollmentGroup);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_031: [The delete shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void deleteEnrollmentServiceReportedFail() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String eTag = "validETag";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedEnrollmentGroup.getEnrollmentGroupId()).thenReturn(enrollmentGroupId);
        when(mockedEnrollmentGroup.getEtag()).thenReturn(eTag);
        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {EnrollmentGroup.class}, mockedEnrollmentGroup);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_032: [The delete shall throw IllegalArgumentException if the provided enrollmentGroupId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void deleteEnrollmentGroupIdAndETagThrowsOnNullEnrollmentGroupId() throws Exception
    {
        // arrange
        final String eTag = "validEtag";
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {String.class, String.class}, (String)null, eTag);

        // assert
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_032: [The delete shall throw IllegalArgumentException if the provided enrollmentGroupId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void deleteEnrollmentGroupIdAndETagThrowsOnEmptyEnrollmentGroupId() throws Exception
    {
        // arrange
        final String eTag = "validEtag";
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {String.class, String.class}, (String)"", eTag);

        // assert
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_033: [The delete shall send a Http request for the path `enrollmentGroups/[enrollmentGroupId]`.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_034: [If the eTag is not null or empty, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_035: [The delete shall send a Http request with a Http verb `DELETE`.] */
    @Test
    public void deleteEnrollmentGroupIdAndETagRequestWithEtagSucceed() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String eTag = "validETag";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {String.class, String.class}, enrollmentGroupId, eTag);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_034: [If the eTag is not null or empty, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void deleteEnrollmentGroupIdAndETagRequestWithNullEtagSucceed() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {String.class, String.class}, enrollmentGroupId, null);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_034: [If the eTag is not null or empty, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void deleteEnrollmentGroupIdAndETagRequestWithEmptyEtagSucceed() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {String.class, String.class}, enrollmentGroupId, "");

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_036: [The delete shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void deleteEnrollmentGroupIdAndETagRequestTransportFailed() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String eTag = "validETag";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {String.class, String.class}, enrollmentGroupId, eTag);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_037: [The delete shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void deleteEnrollmentGroupIdAndETagRequestServiceReportedFail() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String eTag = "validETag";
        final String enrollmentGroupPath = "enrollmentGroups/" + enrollmentGroupId;
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(enrollmentGroupManager, "delete", new Class[] {String.class, String.class}, enrollmentGroupId, eTag);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentGroupPath), any(Map.class), eq(""));
        }
}

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_038: [The createQuery shall throw IllegalArgumentException if the provided querySpecification is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void createQueryThrowsOnNullQuerySpecification() throws Exception
    {
        // arrange
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        // act
        TestReflection.invoke(enrollmentGroupManager, "createQuery", new Class[] {QuerySpecification.class, Integer.class},
                null, 0);

        // assert
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_039: [The createQuery shall throw IllegalArgumentException if the provided pageSize is negative.] */
    @Test (expected = IllegalArgumentException.class)
    public void createQueryThrowsOnNegativePageSize() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        // act
        TestReflection.invoke(enrollmentGroupManager, "createQuery", new Class[] {QuerySpecification.class, Integer.class},
                mockedQuerySpecification, -10);

        // assert
    }

    /* SRS_ENROLLMENT_GROUP_MANAGER_21_040: [The createQuery shall create Query iterator with a Http path `enrollmentGroups`.] */
    /* SRS_ENROLLMENT_GROUP_MANAGER_21_041: [The createQuery shall create and return a new instance of the Query iterator.] */
    @Test
    public void createQuerySucceed() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);
        final Query mockedQuery = mock(Query.class);

        // arrange
        final String enrollmentGroupPath = "enrollmentGroups";
        EnrollmentGroupManager enrollmentGroupManager = createEnrollmentGroupManager();

        java.util.List<MockedConstruction.Context> constructedQueryContexts = new java.util.ArrayList<>();
        try (MockedConstruction<Query> constructedQuery = mockConstruction(Query.class, withSettings().defaultAnswer(delegatesTo(mockedQuery)), (created, context) -> constructedQueryContexts.add(context)))
        {



        try
        {


        // act
        Query query = TestReflection.invoke(enrollmentGroupManager, "createQuery", new Class[] {QuerySpecification.class, Integer.class},
                mockedQuerySpecification, 0);

        // assert
        assertNotNull(query);

        }
        finally
        {
            assertEquals(1L, constructedQueryContexts.stream().filter(context -> context.arguments().size() == 4 && java.util.Objects.deepEquals(context.arguments().get(0), mockedContractApiHttp) && java.util.Objects.deepEquals(context.arguments().get(1), enrollmentGroupPath) && java.util.Objects.deepEquals(context.arguments().get(2), mockedQuerySpecification) && java.util.Objects.deepEquals(context.arguments().get(3), 0)).count());
        }

        }
}
}
