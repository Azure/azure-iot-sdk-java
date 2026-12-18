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
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for Registration Status Manager.
 * 100% methods, 100% lines covered
 */
public class RegistrationStatusManagerTest
{
    private ContractApiHttp mockedContractApiHttp = mock(ContractApiHttp.class);

    private HttpResponse mockedHttpResponse = mock(HttpResponse.class);

    RegistrationStatusManager createRegistrationStatusManager()
    {
        return TestReflection.invoke(
                RegistrationStatusManager.class, "createFromContractApiHttp",
                new Class[]{ContractApiHttp.class}, mockedContractApiHttp);

    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_001: [The constructor shall throw IllegalArgumentException if the provided ContractApiHttp is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNull() throws Exception
    {
        // arrange
        // act
        TestReflection.newInstance(RegistrationStatusManager.class, new Class[]{ContractApiHttp.class}, (ContractApiHttp)null);

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_004: [The factory shall create a new instance of this.] */
    @Test
    public void factoryCreatesNewInstanceSucceed() throws Exception
    {
        // arrange
        // act
        RegistrationStatusManager registrationStatusManager = TestReflection.invoke(
                RegistrationStatusManager.class, "createFromContractApiHttp",
                new Class[]{ContractApiHttp.class}, mockedContractApiHttp);

        // assert
        assertNotNull(registrationStatusManager);
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_005: [The get shall throw IllegalArgumentException if the provided id is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void getThrowsOnNullId() throws Exception
    {
        // arrange
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        // act
        TestReflection.invoke(registrationStatusManager, "get", new Class[] {String.class}, (String)null);

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_005: [The get shall throw IllegalArgumentException if the provided id is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void getThrowsOnEmptyId() throws Exception
    {
        // arrange
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        // act
        TestReflection.invoke(registrationStatusManager, "get", new Class[] {String.class}, (String)"");

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_006: [The get shall send a Http request for the path `registrations/[id]`.] */
    /* SRS_REGISTRATION_STATUS_MANAGER_21_007: [The get shall send a Http request with a Http verb `GET`.] */
    /* SRS_REGISTRATION_STATUS_MANAGER_21_010: [The get shall return a DeviceRegistrationState object created from the body of the response for the Http request .] */
    @Test
    public void getRequestSucceed() throws Exception
    {
        final DeviceRegistrationState mockedDeviceRegistrationState = mock(DeviceRegistrationState.class);

        // arrange
        final String id = "id-1";
        final String registrationPath = "registrations/" + id;
        final String resultPayload = "validJson";
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        java.util.List<MockedConstruction.Context> constructedDeviceRegistrationStateContexts = new java.util.ArrayList<>();
        try (MockedConstruction<DeviceRegistrationState> constructedDeviceRegistrationState = mockConstruction(DeviceRegistrationState.class, withSettings().defaultAnswer(delegatesTo(mockedDeviceRegistrationState)), (created, context) -> constructedDeviceRegistrationStateContexts.add(context)))
        {

        when(mockedContractApiHttp.request(HttpMethod.GET, registrationPath, null, "")).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(resultPayload.getBytes(StandardCharsets.UTF_8));

        try
        {


        // act
        DeviceRegistrationState response = TestReflection.invoke(registrationStatusManager, "get", new Class[] {String.class}, id);

        // assert
        assertNotNull(response);

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, registrationPath, null, "");
            order1.verify(mockedHttpResponse, times(1)).getBody();
            assertEquals(1L, constructedDeviceRegistrationStateContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), resultPayload)).count());
        }

        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_028: [The get shall throw ProvisioningServiceClientServiceException if the heepResponse contains a null body.] */
    @Test (expected = ProvisioningServiceClientServiceException.class)
    public void getRequestThrowsOnNullBody() throws Exception
    {
        // arrange
        final String id = "id-1";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        when(mockedContractApiHttp.request(HttpMethod.GET, registrationPath, null, "")).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(null);

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "get", new Class[] {String.class}, id);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, registrationPath, null, "");
            order1.verify(mockedHttpResponse, times(1)).getBody();
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_008: [The get shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void getRequestTransportFailed() throws Exception
    {
        // arrange
        final String id = "id-1";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(HttpMethod.GET, registrationPath, null, "");

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "get", new Class[] {String.class}, id);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, registrationPath, null, "");
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_009: [The get shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void getRequestServiceReportedFail() throws Exception
    {
        // arrange
        final String id = "id-1";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(HttpMethod.GET, registrationPath, null, "");

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "get", new Class[] {String.class}, id);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, registrationPath, null, "");
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_011: [The delete shall throw IllegalArgumentException if the provided DeviceRegistrationState is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void deleteDeviceRegistrationStatusThrowsOnNullDeviceRegistrationState() throws Exception
    {
        // arrange
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {DeviceRegistrationState.class}, (DeviceRegistrationState)null);

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_012: [The delete shall send a Http request for the path `registrations/[id]`.] */
    /* SRS_REGISTRATION_STATUS_MANAGER_21_013: [If the DeviceRegistrationState contains eTag, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    /* SRS_REGISTRATION_STATUS_MANAGER_21_014: [The delete shall send a Http request with a Http verb `DELETE`.] */
    @Test
    public void deleteDeviceRegistrationStatusRequestWithEtagSucceed() throws Exception
    {
        final DeviceRegistrationState mockedDeviceRegistrationState = mock(DeviceRegistrationState.class);

        // arrange
        final String id = "id-1";
        final String eTag = "validETag";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        when(mockedDeviceRegistrationState.getRegistrationId()).thenReturn(id);
        when(mockedDeviceRegistrationState.getEtag()).thenReturn(eTag);
        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {DeviceRegistrationState.class}, mockedDeviceRegistrationState);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedDeviceRegistrationState, mockedContractApiHttp);
            order1.verify(mockedDeviceRegistrationState, times(1)).getRegistrationId();
            order1.verify(mockedDeviceRegistrationState, times(2)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_013: [If the DeviceRegistrationState contains eTag, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void deleteDeviceRegistrationStatusRequestWithoutEtagSucceed() throws Exception
    {
        final DeviceRegistrationState mockedDeviceRegistrationState = mock(DeviceRegistrationState.class);

        // arrange
        final String id = "id-1";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        when(mockedDeviceRegistrationState.getRegistrationId()).thenReturn(id);
        when(mockedDeviceRegistrationState.getEtag()).thenReturn(null);
        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {DeviceRegistrationState.class}, mockedDeviceRegistrationState);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedDeviceRegistrationState, mockedContractApiHttp);
            order1.verify(mockedDeviceRegistrationState, times(1)).getRegistrationId();
            order1.verify(mockedDeviceRegistrationState, times(1)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_015: [The delete shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void deleteDeviceRegistrationStatusRequestTransportFailed() throws Exception
    {
        final DeviceRegistrationState mockedDeviceRegistrationState = mock(DeviceRegistrationState.class);

        // arrange
        final String id = "id-1";
        final String eTag = "validETag";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        when(mockedDeviceRegistrationState.getRegistrationId()).thenReturn(id);
        when(mockedDeviceRegistrationState.getEtag()).thenReturn(eTag);
        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {DeviceRegistrationState.class}, mockedDeviceRegistrationState);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_016: [The delete shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void deleteRegistrationServiceReportedFail() throws Exception
    {
        final DeviceRegistrationState mockedDeviceRegistrationState = mock(DeviceRegistrationState.class);

        // arrange
        final String id = "id-1";
        final String eTag = "validETag";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        when(mockedDeviceRegistrationState.getRegistrationId()).thenReturn(id);
        when(mockedDeviceRegistrationState.getEtag()).thenReturn(eTag);
        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {DeviceRegistrationState.class}, mockedDeviceRegistrationState);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_017: [The delete shall throw IllegalArgumentException if the provided id is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void deleteIdAndETagThrowsOnNullId() throws Exception
    {
        // arrange
        final String eTag = "validEtag";
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {String.class, String.class}, (String)null, eTag);

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_017: [The delete shall throw IllegalArgumentException if the provided id is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void deleteIdAndETagThrowsOnEmptyId() throws Exception
    {
        // arrange
        final String eTag = "validEtag";
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {String.class, String.class}, (String)"", eTag);

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_018: [The delete shall send a Http request for the path `registrations/[id]`.] */
    /* SRS_REGISTRATION_STATUS_MANAGER_21_019: [If the eTag is not null or empty, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    /* SRS_REGISTRATION_STATUS_MANAGER_21_020: [The delete shall send a Http request with a Http verb `DELETE`.] */
    @Test
    public void deleteIdAndETagRequestWithEtagSucceed() throws Exception
    {
        // arrange
        final String id = "id-1";
        final String eTag = "validETag";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {String.class, String.class}, id, eTag);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_019: [If the eTag is not null or empty, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void deleteIdAndETagRequestWithNullEtagSucceed() throws Exception
    {
        // arrange
        final String id = "id-1";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {String.class, String.class}, id, null);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_019: [If the eTag is not null or empty, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void deleteIdAndETagRequestWithEmptyEtagSucceed() throws Exception
    {
        // arrange
        final String id = "id-1";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {String.class, String.class}, id, "");

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_021: [The delete shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void deleteIdAndETagRequestTransportFailed() throws Exception
    {
        // arrange
        final String id = "id-1";
        final String eTag = "validETag";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {String.class, String.class}, id, eTag);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_022: [The delete shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void deleteIdAndETagRequestServiceReportedFail() throws Exception
    {
        // arrange
        final String id = "id-1";
        final String eTag = "validETag";
        final String registrationPath = "registrations/" + id;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(registrationStatusManager, "delete", new Class[] {String.class, String.class}, id, eTag);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(registrationPath), any(Map.class), eq(""));
        }
}

    /* SRS_REGISTRATION_STATUS_MANAGER_21_023: [The createEnrollmentGroupQuery shall throw IllegalArgumentException if the provided querySpecification is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void createEnrollmentGroupQueryThrowsOnNullQuerySpecification() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        // act
        TestReflection.invoke(registrationStatusManager, "createEnrollmentGroupQuery", new Class[] {QuerySpecification.class, String.class, Integer.class},
                null, enrollmentGroupId, 0);

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_024: [The createEnrollmentGroupQuery shall throw IllegalArgumentException if the provided enrollmentGroupId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void createEnrollmentGroupQueryThrowsOnNullEnrollmentGroupId() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        // act
        TestReflection.invoke(registrationStatusManager, "createEnrollmentGroupQuery", new Class[] {QuerySpecification.class, String.class, Integer.class},
                mockedQuerySpecification, null, 0);

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_024: [The createEnrollmentGroupQuery shall throw IllegalArgumentException if the provided enrollmentGroupId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void createEnrollmentGroupQueryThrowsOnEmptyEnrollmentGroupId() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        // act
        TestReflection.invoke(registrationStatusManager, "createEnrollmentGroupQuery", new Class[] {QuerySpecification.class, String.class, Integer.class},
                mockedQuerySpecification, "", 0);

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_025: [The createEnrollmentGroupQuery shall throw IllegalArgumentException if the provided pageSize is negative.] */
    @Test (expected = IllegalArgumentException.class)
    public void createEnrollmentGroupQueryThrowsOnNegativePageSize() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        // act
        TestReflection.invoke(registrationStatusManager, "createEnrollmentGroupQuery", new Class[] {QuerySpecification.class, String.class, Integer.class},
                mockedQuerySpecification, enrollmentGroupId, -10);

        // assert
    }

    /* SRS_REGISTRATION_STATUS_MANAGER_21_026: [The createEnrollmentGroupQuery shall create Query iterator with a Http path `registrations/[id]`.] */
    /* SRS_REGISTRATION_STATUS_MANAGER_21_027: [The createEnrollmentGroupQuery shall create and return a new instance of the Query iterator.] */
    @Test
    public void createEnrollmentGroupQuerySucceed() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);
        final Query mockedQuery = mock(Query.class);

        // arrange
        final String enrollmentGroupId = "enrollmentGroupId-1";
        final String registrationPath = "registrations/" + enrollmentGroupId;
        RegistrationStatusManager registrationStatusManager = createRegistrationStatusManager();

        java.util.List<MockedConstruction.Context> constructedQueryContexts = new java.util.ArrayList<>();
        try (MockedConstruction<Query> constructedQuery = mockConstruction(Query.class, withSettings().defaultAnswer(delegatesTo(mockedQuery)), (created, context) -> constructedQueryContexts.add(context)))
        {



        try
        {


        // act
        Query query = TestReflection.invoke(registrationStatusManager, "createEnrollmentGroupQuery", new Class[] {QuerySpecification.class, String.class, Integer.class},
                mockedQuerySpecification, enrollmentGroupId, 0);

        // assert
        assertNotNull(query);

        }
        finally
        {
            assertEquals(1L, constructedQueryContexts.stream().filter(context -> context.arguments().size() == 4 && java.util.Objects.deepEquals(context.arguments().get(0), mockedContractApiHttp) && java.util.Objects.deepEquals(context.arguments().get(1), registrationPath) && java.util.Objects.deepEquals(context.arguments().get(2), mockedQuerySpecification) && java.util.Objects.deepEquals(context.arguments().get(3), 0)).count());
        }

        }
}
}
