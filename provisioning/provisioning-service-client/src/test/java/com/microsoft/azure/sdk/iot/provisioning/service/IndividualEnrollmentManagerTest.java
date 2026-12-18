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
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for IndividualEnrollment Manager.
 * 100% methods, 100% lines covered
 */
public class IndividualEnrollmentManagerTest
{
    private ContractApiHttp mockedContractApiHttp = mock(ContractApiHttp.class);
    
    private HttpResponse mockedHttpResponse = mock(HttpResponse.class);

    IndividualEnrollmentManager createIndividualEnrollmentManager()
    {
        return TestReflection.invoke(
                IndividualEnrollmentManager.class, "createFromContractApiHttp",
                new Class[]{ContractApiHttp.class}, mockedContractApiHttp);

    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_001: [The constructor shall throw IllegalArgumentException if the provided ContractApiHttp is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNull() throws Exception
    {
        // arrange
        // act
        TestReflection.newInstance(IndividualEnrollmentManager.class, new Class[]{ContractApiHttp.class}, (ContractApiHttp)null);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_004: [The factory shall create a new instance of this.] */
    @Test
    public void factoryCreatesNewInstanceSucceed() throws Exception
    {
        // arrange
        // act
        IndividualEnrollmentManager individualEnrollmentManager = TestReflection.invoke(
                IndividualEnrollmentManager.class, "createFromContractApiHttp",
                new Class[]{ContractApiHttp.class}, mockedContractApiHttp);

        // assert
        assertNotNull(individualEnrollmentManager);
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_005: [The createOrUpdate shall throw IllegalArgumentException if the provided enrollment is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void createOrUpdateThrowsOnNullEnrollment() throws Exception
    {
        // arrange
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "createOrUpdate", new Class[] {IndividualEnrollment.class}, (IndividualEnrollment)null);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_006: [The createOrUpdate shall send a Http request for the path `enrollments/[registrationId]`.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_007: [The createOrUpdate shall send a Http request with a body with the enrollment content in JSON format.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_008: [The createOrUpdate shall send a Http request with a Http verb `PUT`.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_011: [The createOrUpdate shall return an IndividualEnrollment object created from the body of the response for the Http request .] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_045: [If the individualEnrollment contains eTag, the createOrUpdate shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void createOrUpdateRequestSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);
        final IndividualEnrollment mockedIndividualEnrollmentResponse = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        final String enrollmentPayload = "validJson";
        final String resultPayload = "validJson";
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        java.util.List<MockedConstruction.Context> constructedIndividualEnrollmentContexts = new java.util.ArrayList<>();
        try (MockedConstruction<IndividualEnrollment> constructedIndividualEnrollment = mockConstruction(IndividualEnrollment.class, withSettings().defaultAnswer(delegatesTo(mockedIndividualEnrollmentResponse)), (created, context) -> constructedIndividualEnrollmentContexts.add(context)))
        {

        when(mockedIndividualEnrollment.getRegistrationId()).thenReturn(registrationId);
        when(mockedIndividualEnrollment.toJson()).thenReturn(enrollmentPayload);
        when(mockedIndividualEnrollment.getEtag()).thenReturn(null);
        when(mockedContractApiHttp.request(eq(HttpMethod.PUT), eq(enrollmentPath), any(Map.class), eq(enrollmentPayload))).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(resultPayload.getBytes(StandardCharsets.UTF_8));

        try
        {


        // act
        IndividualEnrollment response = TestReflection.invoke(individualEnrollmentManager, "createOrUpdate", new Class[] {IndividualEnrollment.class}, mockedIndividualEnrollment);

        // assert
        assertNotNull(response);

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedIndividualEnrollment, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedIndividualEnrollment, times(1)).getRegistrationId();
            order1.verify(mockedIndividualEnrollment, times(1)).toJson();
            order1.verify(mockedIndividualEnrollment, times(1)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.PUT), eq(enrollmentPath), any(Map.class), eq(enrollmentPayload));
            order1.verify(mockedHttpResponse, times(1)).getBody();
            assertEquals(1L, constructedIndividualEnrollmentContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), resultPayload)).count());
        }

        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_045: [If the individualEnrollment contains eTag, the createOrUpdate shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void createOrUpdateRequestWithEtagSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);
        final IndividualEnrollment mockedIndividualEnrollmentResponse = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        final String enrollmentPayload = "validJson";
        final String resultPayload = "validJson";
        final String eTag = "validEtag";
        final Map<String, String> headerParameters = new HashMap<String, String>()
        {
            {
                put("If-Match", eTag);
            }
        };
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        java.util.List<MockedConstruction.Context> constructedIndividualEnrollmentContexts = new java.util.ArrayList<>();
        try (MockedConstruction<IndividualEnrollment> constructedIndividualEnrollment = mockConstruction(IndividualEnrollment.class, withSettings().defaultAnswer(delegatesTo(mockedIndividualEnrollmentResponse)), (created, context) -> constructedIndividualEnrollmentContexts.add(context)))
        {

        when(mockedIndividualEnrollment.getRegistrationId()).thenReturn(registrationId);
        when(mockedIndividualEnrollment.toJson()).thenReturn(enrollmentPayload);
        when(mockedIndividualEnrollment.getEtag()).thenReturn(eTag);
        when(mockedContractApiHttp.request(HttpMethod.PUT, enrollmentPath, headerParameters, enrollmentPayload)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(resultPayload.getBytes(StandardCharsets.UTF_8));

        try
        {


        // act
        IndividualEnrollment response = TestReflection.invoke(individualEnrollmentManager, "createOrUpdate", new Class[] {IndividualEnrollment.class}, mockedIndividualEnrollment);

        // assert
        assertNotNull(response);

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedIndividualEnrollment, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedIndividualEnrollment, times(1)).getRegistrationId();
            order1.verify(mockedIndividualEnrollment, times(1)).toJson();
            order1.verify(mockedIndividualEnrollment, times(2)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.PUT, enrollmentPath, headerParameters, enrollmentPayload);
            order1.verify(mockedHttpResponse, times(1)).getBody();
            assertEquals(1L, constructedIndividualEnrollmentContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), resultPayload)).count());
        }

        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_042: [The createOrUpdate shall throw ProvisioningServiceClientServiceException if the heepResponse contains a null body.] */
    @Test (expected = ProvisioningServiceClientServiceException.class)
    public void createOrUpdateRequestThrowsOnNullBody() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        final String enrollmentPayload = "validJson";
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedIndividualEnrollment.getRegistrationId()).thenReturn(registrationId);
        when(mockedIndividualEnrollment.toJson()).thenReturn(enrollmentPayload);
        when(mockedIndividualEnrollment.getEtag()).thenReturn(null);
        when(mockedContractApiHttp.request(eq(HttpMethod.PUT), eq(enrollmentPath), any(Map.class), eq(enrollmentPayload))).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(null);

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "createOrUpdate", new Class[] {IndividualEnrollment.class}, mockedIndividualEnrollment);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedIndividualEnrollment, mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedIndividualEnrollment, times(1)).getRegistrationId();
            order1.verify(mockedIndividualEnrollment, times(1)).toJson();
            order1.verify(mockedIndividualEnrollment, times(1)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.PUT), eq(enrollmentPath), any(Map.class), eq(enrollmentPayload));
            order1.verify(mockedHttpResponse, times(1)).getBody();
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_009: [The createOrUpdate shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void createOrUpdateRequestTransportFailed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        final String enrollmentPayload = "validJson";
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedIndividualEnrollment.getRegistrationId()).thenReturn(registrationId);
        when(mockedIndividualEnrollment.toJson()).thenReturn(enrollmentPayload);
        when(mockedIndividualEnrollment.getEtag()).thenReturn(null);
        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(eq(HttpMethod.PUT), eq(enrollmentPath), any(Map.class), eq(enrollmentPayload));

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "createOrUpdate", new Class[] {IndividualEnrollment.class}, mockedIndividualEnrollment);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.PUT), eq(enrollmentPath), any(Map.class), eq(enrollmentPayload));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_010: [The createOrUpdate shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientInternalServerErrorException.class)
    public void createOrUpdateServiceReportedFail() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        final String enrollmentPayload = "validJson";
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedIndividualEnrollment.getRegistrationId()).thenReturn(registrationId);
        when(mockedIndividualEnrollment.toJson()).thenReturn(enrollmentPayload);
        when(mockedIndividualEnrollment.getEtag()).thenReturn(null);
        doThrow(new ProvisioningServiceClientInternalServerErrorException()).when(mockedContractApiHttp).request(eq(HttpMethod.PUT), eq(enrollmentPath), any(Map.class), eq(enrollmentPayload));

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "createOrUpdate", new Class[] {IndividualEnrollment.class}, mockedIndividualEnrollment);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.PUT), eq(enrollmentPath), any(Map.class), eq(enrollmentPayload));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_012: [The bulkOperation shall throw IllegalArgumentException if the provided bulkOperationMode is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void bulkOperationThrowsOnNullbulkOperationMode() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        final Collection<IndividualEnrollment> individualEnrollments = new LinkedList<>();
        individualEnrollments.add(mockedIndividualEnrollment);
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "bulkOperation", new Class[] {BulkOperationMode.class, Collection.class}, (BulkOperationMode)null, individualEnrollments);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_013: [The bulkOperation shall throw IllegalArgumentException if the provided enrollments is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void bulkOperationThrowsOnNullEnrollments() throws Exception
    {
        // arrange
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "bulkOperation", new Class[] {BulkOperationMode.class, Collection.class}, BulkOperationMode.CREATE, null);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_013: [The bulkOperation shall throw IllegalArgumentException if the provided enrollments is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void bulkOperationThrowsOnEmptyEnrollments() throws Exception
    {
        // arrange
        final Collection<IndividualEnrollment> individualEnrollments = new LinkedList<>();
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "bulkOperation", new Class[] {BulkOperationMode.class, Collection.class}, BulkOperationMode.CREATE, individualEnrollments);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_014: [The bulkOperation shall send a Http request for the path `enrollments`.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_015: [The bulkOperation shall send a Http request with a body with the enrollments content in JSON format.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_016: [The bulkOperation shall send a Http request with a Http verb `POST`.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_019: [The bulkOperation shall return a BulkEnrollmentOperationResult object created from the body of the response for the Http request .] */
    @Test
    public void bulkOperationRequestSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);
        final BulkEnrollmentOperation mockedBulkOperation = mock(BulkEnrollmentOperation.class);
        final BulkEnrollmentOperationResult mockedBulkEnrollmentOperationResult = mock(BulkEnrollmentOperationResult.class);

        // arrange
        final String bulkEnrollmentPath = "enrollments";
        final String bulkEnrollmentPayload = "validJson";
        final String resultPayload = "validJson";
        final Collection<IndividualEnrollment> individualEnrollments = new LinkedList<>();
        individualEnrollments.add(mockedIndividualEnrollment);
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        java.util.List<MockedConstruction.Context> constructedBulkEnrollmentOperationResultContexts = new java.util.ArrayList<>();
        try (MockedStatic<BulkEnrollmentOperation> staticBulkEnrollmentOperation = mockStatic(BulkEnrollmentOperation.class);
             MockedConstruction<BulkEnrollmentOperationResult> constructedBulkEnrollmentOperationResult = mockConstruction(BulkEnrollmentOperationResult.class, withSettings().defaultAnswer(delegatesTo(mockedBulkEnrollmentOperationResult)), (created, context) -> constructedBulkEnrollmentOperationResultContexts.add(context)))
        {

        staticBulkEnrollmentOperation.when(() -> BulkEnrollmentOperation.toJson(BulkOperationMode.CREATE, individualEnrollments)).thenReturn(bulkEnrollmentPayload);
        when(mockedContractApiHttp.request(HttpMethod.POST, bulkEnrollmentPath, null, bulkEnrollmentPayload)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(resultPayload.getBytes(StandardCharsets.UTF_8));

        try
        {


        // act
        BulkEnrollmentOperationResult bulkEnrollmentOperationResult = TestReflection.invoke(
                individualEnrollmentManager, "bulkOperation", 
                new Class[] {BulkOperationMode.class, Collection.class}, BulkOperationMode.CREATE, individualEnrollments);

        // assert
        assertNotNull(bulkEnrollmentOperationResult);

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp, mockedHttpResponse);
            staticBulkEnrollmentOperation.verify(() -> BulkEnrollmentOperation.toJson(BulkOperationMode.CREATE, individualEnrollments), times(1));
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, bulkEnrollmentPath, null, bulkEnrollmentPayload);
            order1.verify(mockedHttpResponse, times(1)).getBody();
            assertEquals(1L, constructedBulkEnrollmentOperationResultContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), resultPayload)).count());
        }

        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_043: [The bulkOperation shall throw ProvisioningServiceClientServiceException if the heepResponse contains a null body.] */
    @Test (expected = ProvisioningServiceClientServiceException.class)
    public void bulkOperationRequestThrowsOnNullBody() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);
        final BulkEnrollmentOperation mockedBulkOperation = mock(BulkEnrollmentOperation.class);

        // arrange
        final String bulkEnrollmentPath = "enrollments";
        final String bulkEnrollmentPayload = "validJson";
        final Collection<IndividualEnrollment> individualEnrollments = new LinkedList<>();
        individualEnrollments.add(mockedIndividualEnrollment);
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();


        try (MockedStatic<BulkEnrollmentOperation> staticBulkEnrollmentOperation = mockStatic(BulkEnrollmentOperation.class))
        {

        staticBulkEnrollmentOperation.when(() -> BulkEnrollmentOperation.toJson(BulkOperationMode.CREATE, individualEnrollments)).thenReturn(bulkEnrollmentPayload);
        when(mockedContractApiHttp.request(HttpMethod.POST, bulkEnrollmentPath, null, bulkEnrollmentPayload)).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(null);

        try
        {


        // act
        TestReflection.invoke(
                individualEnrollmentManager, "bulkOperation",
                new Class[] {BulkOperationMode.class, Collection.class}, BulkOperationMode.CREATE, individualEnrollments);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp, mockedHttpResponse);
            staticBulkEnrollmentOperation.verify(() -> BulkEnrollmentOperation.toJson(BulkOperationMode.CREATE, individualEnrollments), times(1));
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, bulkEnrollmentPath, null, bulkEnrollmentPayload);
            order1.verify(mockedHttpResponse, times(1)).getBody();
        }

        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_017: [The bulkOperation shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void bulkOperationRequestTransportFailed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);
        final BulkEnrollmentOperation mockedBulkOperation = mock(BulkEnrollmentOperation.class);

        // arrange
        final String bulkEnrollmentPath = "enrollments";
        final String bulkEnrollmentPayload = "validJson";
        final Collection<IndividualEnrollment> individualEnrollments = new LinkedList<>();
        individualEnrollments.add(mockedIndividualEnrollment);
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();


        try (MockedStatic<BulkEnrollmentOperation> staticBulkEnrollmentOperation = mockStatic(BulkEnrollmentOperation.class))
        {

        staticBulkEnrollmentOperation.when(() -> BulkEnrollmentOperation.toJson(BulkOperationMode.CREATE, individualEnrollments)).thenReturn(bulkEnrollmentPayload);
        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(HttpMethod.POST, bulkEnrollmentPath, null, bulkEnrollmentPayload);

        try
        {


        // act
        TestReflection.invoke(
                individualEnrollmentManager, "bulkOperation",
                new Class[] {BulkOperationMode.class, Collection.class}, BulkOperationMode.CREATE, individualEnrollments);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            staticBulkEnrollmentOperation.verify(() -> BulkEnrollmentOperation.toJson(BulkOperationMode.CREATE, individualEnrollments), times(1));
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, bulkEnrollmentPath, null, bulkEnrollmentPayload);
        }

        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_018: [The bulkOperation shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void bulkOperationServiceReportedFail() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);
        final BulkEnrollmentOperation mockedBulkOperation = mock(BulkEnrollmentOperation.class);

        // arrange
        final String bulkEnrollmentPath = "enrollments";
        final String bulkEnrollmentPayload = "validJson";
        final Collection<IndividualEnrollment> individualEnrollments = new LinkedList<>();
        individualEnrollments.add(mockedIndividualEnrollment);
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();


        try (MockedStatic<BulkEnrollmentOperation> staticBulkEnrollmentOperation = mockStatic(BulkEnrollmentOperation.class))
        {

        staticBulkEnrollmentOperation.when(() -> BulkEnrollmentOperation.toJson(BulkOperationMode.CREATE, individualEnrollments)).thenReturn(bulkEnrollmentPayload);
        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(HttpMethod.POST, bulkEnrollmentPath, null, bulkEnrollmentPayload);

        try
        {


        // act
        TestReflection.invoke(
                individualEnrollmentManager, "bulkOperation",
                new Class[] {BulkOperationMode.class, Collection.class}, BulkOperationMode.CREATE, individualEnrollments);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            staticBulkEnrollmentOperation.verify(() -> BulkEnrollmentOperation.toJson(BulkOperationMode.CREATE, individualEnrollments), times(1));
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.POST, bulkEnrollmentPath, null, bulkEnrollmentPayload);
        }

        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_020: [The get shall throw IllegalArgumentException if the provided registrationId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void getThrowsOnNullRegistrationId() throws Exception
    {
        // arrange
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "get", new Class[] {String.class}, (String)null);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_020: [The get shall throw IllegalArgumentException if the provided registrationId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void getThrowsOnEmptyRegistrationId() throws Exception
    {
        // arrange
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "get", new Class[] {String.class}, (String)"");

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_021: [The get shall send a Http request for the path `enrollments/[registrationId]`.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_022: [The get shall send a Http request with a Http verb `GET`.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_025: [The get shall return an IndividualEnrollment object created from the body of the response for the Http request .] */
    @Test
    public void getRequestSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollmentResponse = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        final String resultPayload = "validJson";
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        java.util.List<MockedConstruction.Context> constructedIndividualEnrollmentContexts = new java.util.ArrayList<>();
        try (MockedConstruction<IndividualEnrollment> constructedIndividualEnrollment = mockConstruction(IndividualEnrollment.class, withSettings().defaultAnswer(delegatesTo(mockedIndividualEnrollmentResponse)), (created, context) -> constructedIndividualEnrollmentContexts.add(context)))
        {

        when(mockedContractApiHttp.request(HttpMethod.GET, enrollmentPath, null, "")).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(resultPayload.getBytes(StandardCharsets.UTF_8));

        try
        {


        // act
        IndividualEnrollment response = TestReflection.invoke(individualEnrollmentManager, "get", new Class[] {String.class}, registrationId);

        // assert
        assertNotNull(response);

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, enrollmentPath, null, "");
            order1.verify(mockedHttpResponse, times(1)).getBody();
            assertEquals(1L, constructedIndividualEnrollmentContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), resultPayload)).count());
        }

        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_044: [The get shall throw ProvisioningServiceClientServiceException if the heepResponse contains a null body.] */
    @Test (expected = ProvisioningServiceClientServiceException.class)
    public void getRequestThrowsOnNullBody() throws Exception
    {
        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedContractApiHttp.request(HttpMethod.GET, enrollmentPath, null, "")).thenReturn(mockedHttpResponse);
        when(mockedHttpResponse.getBody()).thenReturn(null);

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "get", new Class[] {String.class}, registrationId);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp, mockedHttpResponse);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, enrollmentPath, null, "");
            order1.verify(mockedHttpResponse, times(1)).getBody();
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_023: [The get shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void getRequestTransportFailed() throws Exception
    {
        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(HttpMethod.GET, enrollmentPath, null, "");

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "get", new Class[] {String.class}, registrationId);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, enrollmentPath, null, "");
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_024: [The get shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void getRequestServiceReportedFail() throws Exception
    {
        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(HttpMethod.GET, enrollmentPath, null, "");

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "get", new Class[] {String.class}, registrationId);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.GET, enrollmentPath, null, "");
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_026: [The delete shall throw IllegalArgumentException if the provided enrollment is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void deleteEnrollmentThrowsOnNullEnrollment() throws Exception
    {
        // arrange
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {IndividualEnrollment.class}, (IndividualEnrollment)null);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_027: [The delete shall send a Http request for the path `enrollments/[registrationId]`.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_028: [If the enrollment contains eTag, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_029: [The delete shall send a Http request with a Http verb `DELETE`.] */
    @Test
    public void deleteEnrollmentRequestWithEtagSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String eTag = "validETag";
        final String enrollmentPath = "enrollments/" + registrationId;
        final Map<String, String> headerParameters = new HashMap<String, String>()
        {
            {
                put("If-Match", eTag);
            }
        };
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedIndividualEnrollment.getRegistrationId()).thenReturn(registrationId);
        when(mockedIndividualEnrollment.getEtag()).thenReturn(eTag);
        when(mockedContractApiHttp.request(HttpMethod.DELETE, enrollmentPath, headerParameters, "")).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {IndividualEnrollment.class}, mockedIndividualEnrollment);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedIndividualEnrollment, mockedContractApiHttp);
            order1.verify(mockedIndividualEnrollment, times(1)).getRegistrationId();
            order1.verify(mockedIndividualEnrollment, times(2)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(HttpMethod.DELETE, enrollmentPath, headerParameters, "");
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_028: [If the enrollment contains eTag, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void deleteEnrollmentRequestWithoutEtagSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedIndividualEnrollment.getRegistrationId()).thenReturn(registrationId);
        when(mockedIndividualEnrollment.getEtag()).thenReturn(null);
        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {IndividualEnrollment.class}, mockedIndividualEnrollment);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedIndividualEnrollment, mockedContractApiHttp);
            order1.verify(mockedIndividualEnrollment, times(1)).getRegistrationId();
            order1.verify(mockedIndividualEnrollment, times(1)).getEtag();
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_030: [The delete shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void deleteEnrollmentRequestTransportFailed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String eTag = "validETag";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedIndividualEnrollment.getRegistrationId()).thenReturn(registrationId);
        when(mockedIndividualEnrollment.getEtag()).thenReturn(eTag);
        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {IndividualEnrollment.class}, mockedIndividualEnrollment);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_031: [The delete shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void deleteEnrollmentServiceReportedFail() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "registrationId-1";
        final String eTag = "validETag";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedIndividualEnrollment.getRegistrationId()).thenReturn(registrationId);
        when(mockedIndividualEnrollment.getEtag()).thenReturn(eTag);
        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {IndividualEnrollment.class}, mockedIndividualEnrollment);

        // assert

        }
        finally
        {
            verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_032: [The delete shall throw IllegalArgumentException if the provided registrationId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void deleteRegistrationIdAndETagThrowsOnNullRegistrationId() throws Exception
    {
        // arrange
        final String eTag = "validEtag";
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {String.class, String.class}, (String)null, eTag);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_032: [The delete shall throw IllegalArgumentException if the provided registrationId is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void deleteRegistrationIdAndETagThrowsOnEmptyRegistrationId() throws Exception
    {
        // arrange
        final String eTag = "validEtag";
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {String.class, String.class}, (String)"", eTag);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_033: [The delete shall send a Http request for the path `enrollments/[registrationId]`.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_034: [If the eTag is not null or empty, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_035: [The delete shall send a Http request with a Http verb `DELETE`.] */
    @Test
    public void deleteRegistrationIdAndETagRequestWithEtagSucceed() throws Exception
    {
        // arrange
        final String registrationId = "registrationId-1";
        final String eTag = "validETag";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {String.class, String.class}, registrationId, eTag);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_034: [If the eTag is not null or empty, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void deleteRegistrationIdAndETagRequestWithNullEtagSucceed() throws Exception
    {
        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {String.class, String.class}, registrationId, null);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_034: [If the eTag is not null or empty, the delete shall send a Http request with `If-Match` the eTag in the header.] */
    @Test
    public void deleteRegistrationIdAndETagRequestWithEmptyEtagSucceed() throws Exception
    {
        // arrange
        final String registrationId = "registrationId-1";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        when(mockedContractApiHttp.request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""))).thenReturn(mockedHttpResponse);

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {String.class, String.class}, registrationId, "");

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_036: [The delete shall throw ProvisioningServiceClientTransportException if the request failed. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientTransportException.class)
    public void deleteRegistrationIdAndETagRequestTransportFailed() throws Exception
    {
        // arrange
        final String registrationId = "registrationId-1";
        final String eTag = "validETag";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        doThrow(new ProvisioningServiceClientTransportException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {String.class, String.class}, registrationId, eTag);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_037: [The delete shall throw ProvisioningServiceClientException if the Device Provisioning Service could not successfully execute the request. Threw by the callee.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void deleteRegistrationIdAndETagRequestServiceReportedFail() throws Exception
    {
        // arrange
        final String registrationId = "registrationId-1";
        final String eTag = "validETag";
        final String enrollmentPath = "enrollments/" + registrationId;
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        doThrow(new ProvisioningServiceClientBadFormatException()).when(mockedContractApiHttp).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));

        try
        {


        // act
        TestReflection.invoke(individualEnrollmentManager, "delete", new Class[] {String.class, String.class}, registrationId, eTag);

        // assert

        }
        finally
        {
            org.mockito.InOrder order1 = inOrder(mockedContractApiHttp);
            order1.verify(mockedContractApiHttp, times(1)).request(eq(HttpMethod.DELETE), eq(enrollmentPath), any(Map.class), eq(""));
        }
}

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_038: [The createQuery shall throw IllegalArgumentException if the provided querySpecification is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void createQueryThrowsOnNullQuerySpecification() throws Exception
    {
        // arrange
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "createQuery", new Class[] {QuerySpecification.class, Integer.class},
                null, 0);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_039: [The createQuery shall throw IllegalArgumentException if the provided pageSize is negative.] */
    @Test (expected = IllegalArgumentException.class)
    public void createQueryThrowsOnNegativePageSize() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        // act
        TestReflection.invoke(individualEnrollmentManager, "createQuery", new Class[] {QuerySpecification.class, Integer.class},
                mockedQuerySpecification, -10);

        // assert
    }

    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_040: [The createQuery shall create Query iterator with a Http path `enrollments`.] */
    /* SRS_INDIVIDUAL_ENROLLMENT_MANAGER_21_041: [The createQuery shall create and return a new instance of the Query iterator.] */
    @Test
    public void createQuerySucceed() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);
        final Query mockedQuery = mock(Query.class);

        // arrange
        final String enrollmentPath = "enrollments";
        IndividualEnrollmentManager individualEnrollmentManager = createIndividualEnrollmentManager();

        java.util.List<MockedConstruction.Context> constructedQueryContexts = new java.util.ArrayList<>();
        try (MockedConstruction<Query> constructedQuery = mockConstruction(Query.class, withSettings().defaultAnswer(delegatesTo(mockedQuery)), (created, context) -> constructedQueryContexts.add(context)))
        {



        try
        {


        // act
        Query query = TestReflection.invoke(individualEnrollmentManager, "createQuery", new Class[] {QuerySpecification.class, Integer.class},
                mockedQuerySpecification, 0);

        // assert
        assertNotNull(query);

        }
        finally
        {
            assertEquals(1L, constructedQueryContexts.stream().filter(context -> context.arguments().size() == 4 && java.util.Objects.deepEquals(context.arguments().get(0), mockedContractApiHttp) && java.util.Objects.deepEquals(context.arguments().get(1), enrollmentPath) && java.util.Objects.deepEquals(context.arguments().get(2), mockedQuerySpecification) && java.util.Objects.deepEquals(context.arguments().get(3), 0)).count());
        }

        }
}
}
