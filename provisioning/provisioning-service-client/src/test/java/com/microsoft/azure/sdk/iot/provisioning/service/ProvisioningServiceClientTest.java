// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service;

import com.microsoft.azure.sdk.iot.provisioning.service.*;
import com.microsoft.azure.sdk.iot.provisioning.service.auth.ProvisioningConnectionString;
import com.microsoft.azure.sdk.iot.provisioning.service.auth.ProvisioningConnectionStringBuilder;
import com.microsoft.azure.sdk.iot.provisioning.service.configs.*;
import com.microsoft.azure.sdk.iot.provisioning.service.contract.ContractApiHttp;
import com.microsoft.azure.sdk.iot.provisioning.service.exceptions.ProvisioningServiceClientException;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import java.util.LinkedList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for Provisioning Service Client public API.
 * 100% methods, 100% lines covered
 */
public class ProvisioningServiceClientTest
{
    private ProvisioningConnectionString mockedProvisioningConnectionString = mock(ProvisioningConnectionString.class);

    private ContractApiHttp mockedContractApiHttp = mock(ContractApiHttp.class);

    private ProvisioningConnectionStringBuilder mockedProvisioningConnectionStringBuilder = mock(ProvisioningConnectionStringBuilder.class);

    private IndividualEnrollmentManager mockedIndividualEnrollmentManager = mock(IndividualEnrollmentManager.class);

    private EnrollmentGroupManager mockedEnrollmentGroupManager = mock(EnrollmentGroupManager.class);

    private RegistrationStatusManager mockedRegistrationStatusManager = mock(RegistrationStatusManager.class);

    private ProvisioningServiceClient createClient()
    {
        ProvisioningServiceClient client = new ProvisioningServiceClient(PROVISIONING_CONNECTION_STRING);
        TestReflection.setField(client, "individualEnrollmentManager", mockedIndividualEnrollmentManager);
        TestReflection.setField(client, "enrollmentGroupManager", mockedEnrollmentGroupManager);
        TestReflection.setField(client, "registrationStatusManager", mockedRegistrationStatusManager);
        when(mockedIndividualEnrollmentManager.createQuery(any(), anyInt())).thenReturn(mock(Query.class));
        when(mockedEnrollmentGroupManager.createQuery(any(), anyInt())).thenReturn(mock(Query.class));
        when(mockedRegistrationStatusManager.createEnrollmentGroupQuery(any(), anyString(), anyInt())).thenReturn(mock(Query.class));
        return client;
    }


    private static final String PROVISIONING_CONNECTION_STRING = "HostName=valid-host-name.azure-devices-provisioning.net;SharedAccessKeyName=valid-key-name;SharedAccessKey=0000000000000000000000000000000000000000000=";

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_001: [The createFromConnectionString shall create a new instance of this class using the provided connectionString.] */
    /* SRS_PROVISIONING_SERVICE_CLIENT_21_004: [The constructor shall create a new instance of the contractApiHttp class using the provided connectionString.] */
    /* SRS_PROVISIONING_SERVICE_CLIENT_21_005: [The constructor shall create a new instance of the IndividualEnrollmentManger.] */
    /* SRS_PROVISIONING_SERVICE_CLIENT_21_006: [The constructor shall create a new instance of the EnrollmentGroupManager.] */
    /* SRS_PROVISIONING_SERVICE_CLIENT_21_007: [The constructor shall create a new instance of the RegistrationStatusManager.] */
    @Test
    public void factorySucceed() throws Exception
    {
        // arrange


        try (MockedStatic<ProvisioningConnectionStringBuilder> staticProvisioningConnectionStringBuilder = mockStatic(ProvisioningConnectionStringBuilder.class);
             MockedStatic<ContractApiHttp> staticContractApiHttp = mockStatic(ContractApiHttp.class);
             MockedStatic<IndividualEnrollmentManager> staticIndividualEnrollmentManager = mockStatic(IndividualEnrollmentManager.class);
             MockedStatic<EnrollmentGroupManager> staticEnrollmentGroupManager = mockStatic(EnrollmentGroupManager.class);
             MockedStatic<RegistrationStatusManager> staticRegistrationStatusManager = mockStatic(RegistrationStatusManager.class))
        {

        staticProvisioningConnectionStringBuilder.when(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING)).thenReturn(mockedProvisioningConnectionString);
        staticContractApiHttp.when(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString)).thenReturn(mockedContractApiHttp);
        staticIndividualEnrollmentManager.when(() -> IndividualEnrollmentManager.createFromContractApiHttp(mockedContractApiHttp)).thenReturn(mockedIndividualEnrollmentManager);
        staticEnrollmentGroupManager.when(() -> EnrollmentGroupManager.createFromContractApiHttp(mockedContractApiHttp)).thenReturn(mockedEnrollmentGroupManager);
        staticRegistrationStatusManager.when(() -> RegistrationStatusManager.createFromContractApiHttp(mockedContractApiHttp)).thenReturn(mockedRegistrationStatusManager);

        try
        {


        // act
        ProvisioningServiceClient provisioningServiceClient = new ProvisioningServiceClient(PROVISIONING_CONNECTION_STRING);

        // assert
        assertNotNull(provisioningServiceClient);

        }
        finally
        {
            staticProvisioningConnectionStringBuilder.verify(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING), times(1));
            staticContractApiHttp.verify(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString), times(1));
            staticIndividualEnrollmentManager.verify(() -> IndividualEnrollmentManager.createFromContractApiHttp(mockedContractApiHttp), times(1));
            staticEnrollmentGroupManager.verify(() -> EnrollmentGroupManager.createFromContractApiHttp(mockedContractApiHttp), times(1));
            staticRegistrationStatusManager.verify(() -> RegistrationStatusManager.createFromContractApiHttp(mockedContractApiHttp), times(1));
        }

        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_002: [The constructor shall throw IllegalArgumentException if the provided connectionString is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void factoryThrowsOnConnectionStringNull() throws Exception
    {
        // arrange
        // act
        new ProvisioningServiceClient(null);

        // assert
    }

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_002: [The constructor shall throw IllegalArgumentException if the provided connectionString is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void factoryThrowsOnConnectionStringEmpty() throws Exception
    {
        // arrange
        // act
        new ProvisioningServiceClient("");

        // assert
    }

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_003: [The constructor shall throw IllegalArgumentException if the ProvisioningConnectionString or one of the inner Managers failed to create a new instance.] */
    @Test (expected = IllegalArgumentException.class)
    public void factoryThrowsOnProvisioningConnectionStringFail() throws Exception
    {
        // arrange


        try (MockedStatic<ProvisioningConnectionStringBuilder> staticProvisioningConnectionStringBuilder = mockStatic(ProvisioningConnectionStringBuilder.class))
        {

        staticProvisioningConnectionStringBuilder.when(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING)).thenThrow(new IllegalArgumentException());

        try
        {


        // act
        ProvisioningServiceClient provisioningServiceClient = new ProvisioningServiceClient(PROVISIONING_CONNECTION_STRING);

        // assert
        assertNotNull(provisioningServiceClient);

        }
        finally
        {
            staticProvisioningConnectionStringBuilder.verify(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING), times(1));
        }

        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_003: [The constructor shall throw IllegalArgumentException if the ProvisioningConnectionString or one of the inner Managers failed to create a new instance.] */
    @Test (expected = IllegalArgumentException.class)
    public void factoryThrowsOnContractApiHttpFail() throws Exception
    {
        // arrange


        try (MockedStatic<ProvisioningConnectionStringBuilder> staticProvisioningConnectionStringBuilder = mockStatic(ProvisioningConnectionStringBuilder.class);
             MockedStatic<ContractApiHttp> staticContractApiHttp = mockStatic(ContractApiHttp.class))
        {

        staticProvisioningConnectionStringBuilder.when(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING)).thenReturn(mockedProvisioningConnectionString);
        staticContractApiHttp.when(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString)).thenThrow(new IllegalArgumentException());

        try
        {


        // act
        ProvisioningServiceClient provisioningServiceClient = new ProvisioningServiceClient(PROVISIONING_CONNECTION_STRING);

        // assert
        assertNotNull(provisioningServiceClient);

        }
        finally
        {
            staticProvisioningConnectionStringBuilder.verify(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING), times(1));
            staticContractApiHttp.verify(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString), times(1));
        }

        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_003: [The constructor shall throw IllegalArgumentException if the ProvisioningConnectionString or one of the inner Managers failed to create a new instance.] */
    @Test (expected = IllegalArgumentException.class)
    public void factoryThrowsOnIndividualEnrollmentManagerFail() throws Exception
    {
        // arrange


        try (MockedStatic<ProvisioningConnectionStringBuilder> staticProvisioningConnectionStringBuilder = mockStatic(ProvisioningConnectionStringBuilder.class);
             MockedStatic<ContractApiHttp> staticContractApiHttp = mockStatic(ContractApiHttp.class);
             MockedStatic<IndividualEnrollmentManager> staticIndividualEnrollmentManager = mockStatic(IndividualEnrollmentManager.class))
        {

        staticProvisioningConnectionStringBuilder.when(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING)).thenReturn(mockedProvisioningConnectionString);
        staticContractApiHttp.when(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString)).thenReturn(mockedContractApiHttp);
        staticIndividualEnrollmentManager.when(() -> IndividualEnrollmentManager.createFromContractApiHttp(mockedContractApiHttp)).thenThrow(new IllegalArgumentException());

        try
        {


        // act
        ProvisioningServiceClient provisioningServiceClient = new ProvisioningServiceClient(PROVISIONING_CONNECTION_STRING);

        // assert
        assertNotNull(provisioningServiceClient);

        }
        finally
        {
            staticProvisioningConnectionStringBuilder.verify(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING), times(1));
            staticContractApiHttp.verify(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString), times(1));
            staticIndividualEnrollmentManager.verify(() -> IndividualEnrollmentManager.createFromContractApiHttp(mockedContractApiHttp), times(1));
        }

        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_003: [The constructor shall throw IllegalArgumentException if the ProvisioningConnectionString or one of the inner Managers failed to create a new instance.] */
    @Test (expected = IllegalArgumentException.class)
    public void factoryThrowsOnEnrollmentGroupManagerFail() throws Exception
    {
        // arrange


        try (MockedStatic<ProvisioningConnectionStringBuilder> staticProvisioningConnectionStringBuilder = mockStatic(ProvisioningConnectionStringBuilder.class);
             MockedStatic<ContractApiHttp> staticContractApiHttp = mockStatic(ContractApiHttp.class);
             MockedStatic<IndividualEnrollmentManager> staticIndividualEnrollmentManager = mockStatic(IndividualEnrollmentManager.class);
             MockedStatic<EnrollmentGroupManager> staticEnrollmentGroupManager = mockStatic(EnrollmentGroupManager.class))
        {

        staticProvisioningConnectionStringBuilder.when(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING)).thenReturn(mockedProvisioningConnectionString);
        staticContractApiHttp.when(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString)).thenReturn(mockedContractApiHttp);
        staticIndividualEnrollmentManager.when(() -> IndividualEnrollmentManager.createFromContractApiHttp(mockedContractApiHttp)).thenReturn(mockedIndividualEnrollmentManager);
        staticEnrollmentGroupManager.when(() -> EnrollmentGroupManager.createFromContractApiHttp(mockedContractApiHttp)).thenThrow(new IllegalArgumentException());

        try
        {


        // act
        ProvisioningServiceClient provisioningServiceClient = new ProvisioningServiceClient(PROVISIONING_CONNECTION_STRING);

        // assert
        assertNotNull(provisioningServiceClient);

        }
        finally
        {
            staticProvisioningConnectionStringBuilder.verify(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING), times(1));
            staticContractApiHttp.verify(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString), times(1));
            staticIndividualEnrollmentManager.verify(() -> IndividualEnrollmentManager.createFromContractApiHttp(mockedContractApiHttp), times(1));
            staticEnrollmentGroupManager.verify(() -> EnrollmentGroupManager.createFromContractApiHttp(mockedContractApiHttp), times(1));
        }

        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_003: [The constructor shall throw IllegalArgumentException if the ProvisioningConnectionString or one of the inner Managers failed to create a new instance.] */
    @Test (expected = IllegalArgumentException.class)
    public void factoryThrowsOnRegistrationStatusManagerFail() throws Exception
    {
        // arrange


        try (MockedStatic<ProvisioningConnectionStringBuilder> staticProvisioningConnectionStringBuilder = mockStatic(ProvisioningConnectionStringBuilder.class);
             MockedStatic<ContractApiHttp> staticContractApiHttp = mockStatic(ContractApiHttp.class);
             MockedStatic<IndividualEnrollmentManager> staticIndividualEnrollmentManager = mockStatic(IndividualEnrollmentManager.class);
             MockedStatic<EnrollmentGroupManager> staticEnrollmentGroupManager = mockStatic(EnrollmentGroupManager.class);
             MockedStatic<RegistrationStatusManager> staticRegistrationStatusManager = mockStatic(RegistrationStatusManager.class))
        {

        staticProvisioningConnectionStringBuilder.when(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING)).thenReturn(mockedProvisioningConnectionString);
        staticContractApiHttp.when(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString)).thenReturn(mockedContractApiHttp);
        staticIndividualEnrollmentManager.when(() -> IndividualEnrollmentManager.createFromContractApiHttp(mockedContractApiHttp)).thenReturn(mockedIndividualEnrollmentManager);
        staticEnrollmentGroupManager.when(() -> EnrollmentGroupManager.createFromContractApiHttp(mockedContractApiHttp)).thenReturn(mockedEnrollmentGroupManager);
        staticRegistrationStatusManager.when(() -> RegistrationStatusManager.createFromContractApiHttp(mockedContractApiHttp)).thenThrow(new IllegalArgumentException());

        try
        {


        // act
        ProvisioningServiceClient provisioningServiceClient = new ProvisioningServiceClient(PROVISIONING_CONNECTION_STRING);

        // assert
        assertNotNull(provisioningServiceClient);

        }
        finally
        {
            staticProvisioningConnectionStringBuilder.verify(() -> ProvisioningConnectionStringBuilder.createConnectionString(PROVISIONING_CONNECTION_STRING), times(1));
            staticContractApiHttp.verify(() -> ContractApiHttp.createFromConnectionString(mockedProvisioningConnectionString), times(1));
            staticIndividualEnrollmentManager.verify(() -> IndividualEnrollmentManager.createFromContractApiHttp(mockedContractApiHttp), times(1));
            staticEnrollmentGroupManager.verify(() -> EnrollmentGroupManager.createFromContractApiHttp(mockedContractApiHttp), times(1));
            staticRegistrationStatusManager.verify(() -> RegistrationStatusManager.createFromContractApiHttp(mockedContractApiHttp), times(1));
        }

        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_008: [The createOrUpdateIndividualEnrollment shall create a new Provisioning enrollment by calling the createOrUpdate in the individualEnrollmentManager.] */
    @Test
    public void createOrUpdateIndividualEnrollmentSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        ProvisioningServiceClient provisioningServiceClient = createClient();

        when(mockedIndividualEnrollmentManager.createOrUpdate(mockedIndividualEnrollment)).thenReturn(mockedIndividualEnrollment);

        try
        {


        // act
        IndividualEnrollment result = provisioningServiceClient.createOrUpdateIndividualEnrollment(mockedIndividualEnrollment);

        // assert
        assertNotNull(result);

        }
        finally
        {
            verify(mockedIndividualEnrollmentManager, times(1)).createOrUpdate(mockedIndividualEnrollment);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_009: [The runBulkEnrollmentOperation shall do a Provisioning operation over individualEnrollment by calling the bulkOperation in the individualEnrollmentManager.] */
    @Test
    public void runBulkEnrollmentOperationSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);
        final BulkEnrollmentOperationResult mockedBulkEnrollmentOperationResult = mock(BulkEnrollmentOperationResult.class);

        // arrange
        final List<IndividualEnrollment> individualEnrollments = new LinkedList<>();
        individualEnrollments.add(mockedIndividualEnrollment);
        ProvisioningServiceClient provisioningServiceClient = createClient();

        when(mockedIndividualEnrollmentManager.bulkOperation(BulkOperationMode.CREATE, individualEnrollments)).thenReturn(mockedBulkEnrollmentOperationResult);

        try
        {


        // act
        BulkEnrollmentOperationResult result = provisioningServiceClient.runBulkEnrollmentOperation(BulkOperationMode.CREATE, individualEnrollments);

        // assert
        assertNotNull(result);

        }
        finally
        {
            verify(mockedIndividualEnrollmentManager, times(1)).bulkOperation(BulkOperationMode.CREATE, individualEnrollments);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_010: [The getIndividualEnrollment shall retrieve the individualEnrollment information for the provided registrationId by calling the get in the individualEnrollmentManager.] */
    @Test
    public void getIndividualEnrollmentSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        final String registrationId = "valid-registration-id";
        ProvisioningServiceClient provisioningServiceClient = createClient();

        when(mockedIndividualEnrollmentManager.get(registrationId)).thenReturn(mockedIndividualEnrollment);

        try
        {


        // act
        IndividualEnrollment result = provisioningServiceClient.getIndividualEnrollment(registrationId);

        // assert
        assertNotNull(result);

        }
        finally
        {
            verify(mockedIndividualEnrollmentManager, times(1)).get(registrationId);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_011: [The deleteIndividualEnrollment shall delete the individualEnrollment for the provided enrollment by calling the delete in the individualEnrollmentManager.] */
    @Test
    public void deleteIndividualEnrollmentWithEnrollmentSucceed() throws Exception
    {
        final IndividualEnrollment mockedIndividualEnrollment = mock(IndividualEnrollment.class);

        // arrange
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        provisioningServiceClient.deleteIndividualEnrollment(mockedIndividualEnrollment);

        // assert

        }
        finally
        {
            verify(mockedIndividualEnrollmentManager, times(1)).delete(mockedIndividualEnrollment);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_012: [The deleteIndividualEnrollment shall delete the individualEnrollment for the provided registrationId by calling the delete in the individualEnrollmentManager.] */
    @Test
    public void deleteIndividualEnrollmentWithRegistrationIdSucceed() throws Exception
    {
        // arrange
        final String registrationId = "valid-registration-id";
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        provisioningServiceClient.deleteIndividualEnrollment(registrationId);

        // assert

        }
        finally
        {
            verify(mockedIndividualEnrollmentManager, times(1)).delete(registrationId, null);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_013: [The deleteIndividualEnrollment shall delete the individualEnrollment for the provided registrationId and etag by calling the delete in the individualEnrollmentManager.] */
    @Test
    public void deleteIndividualEnrollmentWithRegistrationIdAndEtagSucceed() throws Exception
    {
        // arrange
        final String registrationId = "valid-registration-id";
        final String eTag = "valid-eTag";
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        provisioningServiceClient.deleteIndividualEnrollment(registrationId, eTag);

        // assert

        }
        finally
        {
            verify(mockedIndividualEnrollmentManager, times(1)).delete(registrationId, eTag);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_014: [The createIndividualEnrollmentQuery shall create a new individual enrolment query by calling the createQuery in the individualEnrollmentManager.] */
    @Test
    public void createIndividualEnrollmentQuerySucceed() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        Query query = provisioningServiceClient.createIndividualEnrollmentQuery(mockedQuerySpecification);

        // assert
        assertNotNull(query);

        }
        finally
        {
            verify(mockedIndividualEnrollmentManager, times(1)).createQuery(mockedQuerySpecification, 0);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_015: [The createIndividualEnrollmentQuery shall create a new individual enrolment query by calling the createQuery in the individualEnrollmentManager.] */
    @Test
    public void createIndividualEnrollmentQueryWithPageSizeSucceed() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        Query query = provisioningServiceClient.createIndividualEnrollmentQuery(mockedQuerySpecification, 10);

        // assert
        assertNotNull(query);

        }
        finally
        {
            verify(mockedIndividualEnrollmentManager, times(1)).createQuery(mockedQuerySpecification, 10);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_016: [The createOrUpdateEnrollmentGroup shall create a new Provisioning enrollmentGroup by calling the createOrUpdate in the enrollmentGroupManager.] */
    @Test
    public void createOrUpdateEnrollmentGroupSucceed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        ProvisioningServiceClient provisioningServiceClient = createClient();

        when(mockedEnrollmentGroupManager.createOrUpdate(mockedEnrollmentGroup)).thenReturn(mockedEnrollmentGroup);

        try
        {


        // act
        EnrollmentGroup result = provisioningServiceClient.createOrUpdateEnrollmentGroup(mockedEnrollmentGroup);

        // assert
        assertNotNull(result);

        }
        finally
        {
            verify(mockedEnrollmentGroupManager, times(1)).createOrUpdate(mockedEnrollmentGroup);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_017: [The getEnrollmentGroup shall retrieve the enrollmentGroup information for the provided enrollmentGroupId by calling the get in the enrollmentGroupManager.] */
    @Test
    public void getEnrollmentGroupSucceed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        final String enrollmentGroupId = "valid-enrollmentGroupId";
        ProvisioningServiceClient provisioningServiceClient = createClient();

        when(mockedEnrollmentGroupManager.get(enrollmentGroupId)).thenReturn(mockedEnrollmentGroup);

        try
        {


        // act
        EnrollmentGroup result = provisioningServiceClient.getEnrollmentGroup(enrollmentGroupId);

        // assert
        assertNotNull(result);

        }
        finally
        {
            verify(mockedEnrollmentGroupManager, times(1)).get(enrollmentGroupId);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_018: [The deleteEnrollmentGroup shall delete the enrollmentGroup for the provided enrollmentGroup by calling the delete in the enrollmentGroupManager.] */
    @Test
    public void deleteEnrollmentGroupWithEnrollmentGroupSucceed() throws Exception
    {
        final EnrollmentGroup mockedEnrollmentGroup = mock(EnrollmentGroup.class);

        // arrange
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        provisioningServiceClient.deleteEnrollmentGroup(mockedEnrollmentGroup);

        // assert

        }
        finally
        {
            verify(mockedEnrollmentGroupManager, times(1)).delete(mockedEnrollmentGroup);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_019: [The deleteEnrollmentGroup shall delete the enrollmentGroup for the provided enrollmentGroupId by calling the delete in the enrollmentGroupManager.] */
    @Test
    public void deleteEnrollmentGroupWithEnrollmentGroupIdSucceed() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "valid-enrollmentGroupId";
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        provisioningServiceClient.deleteEnrollmentGroup(enrollmentGroupId);

        // assert

        }
        finally
        {
            verify(mockedEnrollmentGroupManager, times(1)).delete(enrollmentGroupId, null);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_020: [The deleteEnrollmentGroup shall delete the enrollmentGroup for the provided enrollmentGroupId and eTag by calling the delete in the enrollmentGroupManager.] */
    @Test
    public void deleteEnrollmentGroupWithEnrollmentGroupIdAndEtagSucceed() throws Exception
    {
        // arrange
        final String enrollmentGroupId = "valid-enrollmentGroupId";
        final String eTag = "valid-eTag";
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        provisioningServiceClient.deleteEnrollmentGroup(enrollmentGroupId, eTag);

        // assert

        }
        finally
        {
            verify(mockedEnrollmentGroupManager, times(1)).delete(enrollmentGroupId, eTag);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_021: [The createEnrollmentGroupQuery shall create a new enrolmentGroup query by calling the createQuery in the enrollmentGroupManager.] */
    @Test
    public void createEnrollmentGroupQuerySucceed() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        Query query = provisioningServiceClient.createEnrollmentGroupQuery(mockedQuerySpecification);

        // assert
        assertNotNull(query);

        }
        finally
        {
            verify(mockedEnrollmentGroupManager, times(1)).createQuery(mockedQuerySpecification, 0);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_022: [The createEnrollmentGroupQuery shall create a new enrolmentGroup query by calling the createQuery in the enrollmentGroupManager.] */
    @Test
    public void createEnrollmentGroupQueryWithPageSizeSucceed() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        Query query = provisioningServiceClient.createEnrollmentGroupQuery(mockedQuerySpecification, 10);

        // assert
        assertNotNull(query);

        }
        finally
        {
            verify(mockedEnrollmentGroupManager, times(1)).createQuery(mockedQuerySpecification, 10);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_023: [The getDeviceRegistrationState shall retrieve the deviceRegistrationState information for the provided id by calling the get in the registrationStatusManager.] */
    @Test
    public void getDeviceRegistrationStateSucceed() throws Exception
    {
        final DeviceRegistrationState mockedDeviceRegistrationState = mock(DeviceRegistrationState.class);

        // arrange
        final String id = "valid-id";
        ProvisioningServiceClient provisioningServiceClient = createClient();

        when(mockedRegistrationStatusManager.get(id)).thenReturn(mockedDeviceRegistrationState);

        try
        {


        // act
        DeviceRegistrationState result = provisioningServiceClient.getDeviceRegistrationState(id);

        // assert
        assertNotNull(result);

        }
        finally
        {
            verify(mockedRegistrationStatusManager, times(1)).get(id);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_024: [The deleteDeviceRegistrationState shall delete the deviceRegistrationState for the provided DeviceRegistrationState by calling the delete in the registrationStatusManager.] */
    @Test
    public void deleteDeviceRegistrationStateWithDeviceRegistrationStateSucceed() throws Exception
    {
        final DeviceRegistrationState mockedDeviceRegistrationState = mock(DeviceRegistrationState.class);

        // arrange
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        provisioningServiceClient.deleteDeviceRegistrationState(mockedDeviceRegistrationState);

        // assert

        }
        finally
        {
            verify(mockedRegistrationStatusManager, times(1)).delete(mockedDeviceRegistrationState);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_025: [The deleteDeviceRegistrationState shall delete the deviceRegistrationState for the provided id by calling the delete in the registrationStatusManager.] */
    @Test
    public void deleteDeviceRegistrationStateWithIdSucceed() throws Exception
    {
        // arrange
        final String id = "valid-id";
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        provisioningServiceClient.deleteDeviceRegistrationState(id);

        // assert

        }
        finally
        {
            verify(mockedRegistrationStatusManager, times(1)).delete(id, null);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_026: [The deleteDeviceRegistrationState shall delete the deviceRegistrationState for the provided id and eTag by calling the delete in the registrationStatusManager.] */
    @Test
    public void deleteDeviceRegistrationStateWithIdAndEtagSucceed() throws Exception
    {
        // arrange
        final String id = "valid-id";
        final String eTag = "valid-eTag";
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        provisioningServiceClient.deleteDeviceRegistrationState(id, eTag);

        // assert

        }
        finally
        {
            verify(mockedRegistrationStatusManager, times(1)).delete(id, eTag);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_027: [The createEnrollmentGroupRegistrationStateQuery shall create a new deviceRegistrationState query by calling the createQuery in the registrationStatusManager.] */
    @Test
    public void createRegistrationStateQuerySucceed() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        final String enrollmentGroupId = "valid-enrollmentGroupId";
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        Query query = provisioningServiceClient.createEnrollmentGroupRegistrationStateQuery(mockedQuerySpecification, enrollmentGroupId);

        // assert
        assertNotNull(query);

        }
        finally
        {
            verify(mockedRegistrationStatusManager, times(1)).createEnrollmentGroupQuery(mockedQuerySpecification, enrollmentGroupId, 0);
        }
}

    /* SRS_PROVISIONING_SERVICE_CLIENT_21_028: [The createEnrollmentGroupRegistrationStateQuery shall create a new deviceRegistrationState query by calling the createQuery in the registrationStatusManager.] */
    @Test
    public void createRegistrationStateQueryWithPageSizeSucceed() throws Exception
    {
        final QuerySpecification mockedQuerySpecification = mock(QuerySpecification.class);

        // arrange
        final String enrollmentGroupId = "valid-enrollmentGroupId";
        ProvisioningServiceClient provisioningServiceClient = createClient();



        try
        {


        // act
        Query query = provisioningServiceClient.createEnrollmentGroupRegistrationStateQuery(mockedQuerySpecification, enrollmentGroupId,10);

        // assert
        assertNotNull(query);

        }
        finally
        {
            verify(mockedRegistrationStatusManager, times(1)).createEnrollmentGroupQuery(mockedQuerySpecification, enrollmentGroupId, 10);
        }
}
}
