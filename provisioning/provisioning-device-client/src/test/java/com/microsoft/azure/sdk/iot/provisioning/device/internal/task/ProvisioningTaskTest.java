/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
*/



package com.microsoft.azure.sdk.iot.provisioning.device.internal.task;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.*;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.ProvisioningDeviceClientConfig;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.RegistrationOperationStatusParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.TpmRegistrationResultParser;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProvider;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.ProvisioningDeviceClientContract;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceClientException;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.DeviceRegistrationResultParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.*;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderTpm;
import com.microsoft.azure.sdk.iot.provisioning.security.exceptions.SecurityProviderException;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

import static com.microsoft.azure.sdk.iot.provisioning.device.ProvisioningDeviceClientStatus.*;
import static org.apache.commons.codec.binary.Base64.encodeBase64String;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/*
  Unit test for ProvisioningTask
  Coverage : 100% method, 99% line
*/

@SuppressWarnings("ThrowableNotThrown")
public class ProvisioningTaskTest
{
    private org.mockito.MockedConstruction<FutureTask> futureTaskConstruction;
    private org.mockito.MockedStatic<Executors> ExecutorsStatic;
    private org.mockito.MockedConstruction<ProvisioningDeviceClientConfig> ProvisioningDeviceClientConfigConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProvisioningDeviceClientConfigConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Authorization> AuthorizationConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> AuthorizationConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<RegisterTask> RegisterTaskConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> RegisterTaskConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<StatusTask> StatusTaskConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> StatusTaskConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<RequestData> RequestDataConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> RequestDataConstructionContexts = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedSecurityProvider = mock(SecurityProvider.class, RETURNS_DEEP_STUBS);
        mockedSecurityProviderTpm = mock(SecurityProviderTpm.class, RETURNS_DEEP_STUBS);
        mockedTpm = mock(TpmRegistrationResultParser.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientContract = mock(ProvisioningDeviceClientContract.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientConfig = mock(ProvisioningDeviceClientConfig.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientRegistrationCallback = mock(ProvisioningDeviceClientRegistrationCallback.class, RETURNS_DEEP_STUBS);
        mockedAuthorization = mock(Authorization.class, RETURNS_DEEP_STUBS);
        mockedExecutorService = mock(ExecutorService.class, RETURNS_DEEP_STUBS);
        mockedExecutors = mock(Executors.class, RETURNS_DEEP_STUBS);
        mockedRegisterTask = mock(RegisterTask.class, RETURNS_DEEP_STUBS);
        mockedStatusTask = mock(StatusTask.class, RETURNS_DEEP_STUBS);
        mockedFutureTask = mock(FutureTask.class, RETURNS_DEEP_STUBS);
        mockedRegistrationOperationStatusParser = mock(RegistrationOperationStatusParser.class, RETURNS_DEEP_STUBS);
        mockedDeviceRegistrationResultParser = mock(DeviceRegistrationResultParser.class, RETURNS_DEEP_STUBS);
        mockedFuture = mock(Future.class, RETURNS_DEEP_STUBS);
        mockedRequestData = mock(RequestData.class, RETURNS_DEEP_STUBS);
        mockedRegistrationData = mock(RegistrationResult.class, RETURNS_DEEP_STUBS);
        mockedThread = mock(Thread.class, RETURNS_DEEP_STUBS);
        mockProvisioningDeviceClientException = mock(ProvisioningDeviceClientException.class, RETURNS_DEEP_STUBS);
        mockSecurityProviderException = mock(SecurityProviderException.class, RETURNS_DEEP_STUBS);
        ExecutorsStatic = mockStatic(Executors.class);
        ExecutorsStatic.when(() -> Executors.newFixedThreadPool(anyInt())).thenReturn(mockedExecutorService);
        doReturn(mockedSecurityProvider).when(mockedProvisioningDeviceClientConfig).getSecurityProvider();
        futureTaskConstruction = mockConstruction(FutureTask.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedFutureTask)));
        ProvisioningDeviceClientConfigConstruction = mockConstruction(ProvisioningDeviceClientConfig.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedProvisioningDeviceClientConfig)), (mock, context) -> ProvisioningDeviceClientConfigConstructionContexts.add(context));
        AuthorizationConstruction = mockConstruction(Authorization.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedAuthorization)), (mock, context) -> AuthorizationConstructionContexts.add(context));
        RegisterTaskConstruction = mockConstruction(RegisterTask.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedRegisterTask)), (mock, context) -> RegisterTaskConstructionContexts.add(context));
        StatusTaskConstruction = mockConstruction(StatusTask.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedStatusTask)), (mock, context) -> StatusTaskConstructionContexts.add(context));
        RequestDataConstruction = mockConstruction(RequestData.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedRequestData)), (mock, context) -> RequestDataConstructionContexts.add(context));
    }

    @org.junit.After
    public void closeMocks() throws Throwable
    {
        try
        {
        }
        finally
        {
            if (futureTaskConstruction != null) futureTaskConstruction.close();
            if (RequestDataConstruction != null) RequestDataConstruction.close();
            if (StatusTaskConstruction != null) StatusTaskConstruction.close();
            if (RegisterTaskConstruction != null) RegisterTaskConstruction.close();
            if (AuthorizationConstruction != null) AuthorizationConstruction.close();
            if (ProvisioningDeviceClientConfigConstruction != null) ProvisioningDeviceClientConfigConstruction.close();
            if (ExecutorsStatic != null) ExecutorsStatic.close();
        }
    }

    private static final String TEST_OPERATION_ID = "testOperationId";
    private static final int MAX_TIME_TO_WAIT_FOR_REGISTRATION = 1000000;
    private static final int MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE = 10000;
    private static final String TEST_HUB = "TestHub";
    private static final String TEST_DEVICE_ID = "testDeviceId";

    SecurityProvider mockedSecurityProvider;
    SecurityProviderTpm mockedSecurityProviderTpm;
    TpmRegistrationResultParser mockedTpm;
    ProvisioningDeviceClientContract mockedProvisioningDeviceClientContract;
    ProvisioningDeviceClientConfig mockedProvisioningDeviceClientConfig;
    ProvisioningDeviceClientRegistrationCallback mockedProvisioningDeviceClientRegistrationCallback;
    Authorization mockedAuthorization;
    ExecutorService mockedExecutorService;
    Executors mockedExecutors;
    RegisterTask mockedRegisterTask;
    StatusTask mockedStatusTask;
    FutureTask mockedFutureTask;
    RegistrationOperationStatusParser mockedRegistrationOperationStatusParser;
    DeviceRegistrationResultParser mockedDeviceRegistrationResultParser;
    Future<?> mockedFuture;
    RequestData mockedRequestData;
    RegistrationResult mockedRegistrationData;
    Thread mockedThread;
    ProvisioningDeviceClientException mockProvisioningDeviceClientException;
    SecurityProviderException mockSecurityProviderException;

    private void constructorExpectations() throws Exception
    {
        doReturn(mockedProvisioningDeviceClientRegistrationCallback).when(mockedProvisioningDeviceClientConfig).getRegistrationCallback();
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getRegistrationCallbackContext();
    }

    //SRS_provisioningtask_25_001: [ Constructor shall save provisioningDeviceClientConfig , securityProvider, provisioningDeviceClientContract, provisioningDeviceClientStatusCallback, dpsStatusCallbackContext.]
    //SRS_ProvisioningTask_25_015: [ Constructor shall start the executor with a fixed thread pool of size 2.]
    //SRS_provisioningtask_25_003: [ Constructor shall trigger status callback if provided with status PROVISIONING_DEVICE_STATUS_UNAUTHENTICATED.]
    @Test
    public void constructorSucceeds() throws Exception
    {
        //arrange
        constructorExpectations();
        //act
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);
        //assert
        ExecutorsStatic.verify(() -> Executors.newFixedThreadPool(2), times(1));
        assertEquals(mockedProvisioningDeviceClientConfig, TestReflection.getField(testProvisioningTask, "provisioningDeviceClientConfig"));
        assertEquals(mockedSecurityProvider, TestReflection.getField(testProvisioningTask, "securityProvider"));
        assertEquals(mockedProvisioningDeviceClientContract, TestReflection.getField(testProvisioningTask, "provisioningDeviceClientContract"));
        assertNotNull(TestReflection.getField(testProvisioningTask, "authorization"));
    }

    @Test
    public void invokeRegisterReturnsAssignedSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();


        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn(TEST_HUB).when(mockedDeviceRegistrationResultParser).getAssignedHub();
        doReturn(TEST_DEVICE_ID).when(mockedDeviceRegistrationResultParser).getDeviceId();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, atMost(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), isNull(), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(2)).getStatus();
        }
    }

    @Test
    public void invokeRegisterReturnsFailedSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("failed", "failed").when(mockedRegistrationOperationStatusParser).getStatus();


        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn("Test Error Message").when(mockedDeviceRegistrationResultParser).getErrorMessage();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(2)).getStatus();
        }
    }

    @Test
    public void invokeRegisterReturnsDisabledSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("disabled", "disabled").when(mockedRegistrationOperationStatusParser).getStatus();


        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn("Test Error Message").when(mockedDeviceRegistrationResultParser).getErrorMessage();
        doReturn(null).when(mockedDeviceRegistrationResultParser).getErrorCode();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(2)).getStatus();
        }
    }

    @Test
    public void invokeStatusAssigningToAssignedSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigning
        doReturn("assigning", "assigning", "assigning", "assigning", "assigning", "assigned", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // Moving from status assigning to status assigned



        // State machine expectations




        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn(TEST_HUB).when(mockedDeviceRegistrationResultParser).getAssignedHub();
        doReturn(TEST_DEVICE_ID).when(mockedDeviceRegistrationResultParser).getDeviceId();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), isNull(), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(8)).getStatus();
        }
    }

    @Test
    public void invokeStatusAssigningToFailedSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigning
        doReturn("assigning", "assigning", "assigning", "assigning", "assigning", "failed", "failed", "failed").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // Moving from status assigning to status failed



        // State machine expectations




        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn("Some error Message").when(mockedDeviceRegistrationResultParser).getErrorMessage();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(8)).getStatus();
        }
    }

    @Test
    public void invokeStatusAssigningToDisabledSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigning
        doReturn("assigning", "assigning", "assigning", "assigning", "assigning", "disabled", "disabled", "disabled").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // Moving from status assigning to status failed



        // State machine expectations




        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn("Some error Message").when(mockedDeviceRegistrationResultParser).getErrorMessage();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(8)).getStatus();
        }
    }

    @Test
    public void invokeStatusReturnsUnAssignedToDisabledSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register unassigned to status unassigned
        doReturn("unassigned", "unassigned", "unassigned", "unassigned", "disabled").when(mockedRegistrationOperationStatusParser).getStatus();


        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // Moving from status unassigned to status disabled



        // State machine expectations


        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn("Test Error Message").when(mockedDeviceRegistrationResultParser).getErrorMessage();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    @Test
    public void invokeStatusReturnsUnAssignedToAssigningSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register unassigned to status unassigned
        doReturn("unassigned", "unassigned", "unassigned", "unassigned", "unassigned", "assigning", "assigning", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // Moving from status unassigned to status assigning



        // Moving from status assigning to status assigned




        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn(TEST_HUB).when(mockedDeviceRegistrationResultParser).getAssignedHub();
        doReturn(TEST_DEVICE_ID).when(mockedDeviceRegistrationResultParser).getDeviceId();

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(8)).getStatus();
        }
    }

    @Test
    public void invokeStatusUnAssignedToAssignedSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register unassigned to status unassigned
        doReturn("unassigned", "unassigned", "unassigned", "unassigned", "unassigned", "assigning", "assigning", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // Moving from status unassigned to status assigning



        // Moving from status assigning to status assigned




        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn(TEST_HUB).when(mockedDeviceRegistrationResultParser).getAssignedHub();
        doReturn(TEST_DEVICE_ID).when(mockedDeviceRegistrationResultParser).getDeviceId();

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(8)).getStatus();
        }
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void registrationCallbackThrowsIfNoneProvided() throws Exception
    {
        // arrange
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getRegistrationCallback();
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getRegistrationCallbackContext();
        //act
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);
    }

    @Test
    public void nextStatusNullThrowsException() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("failed", null).when(mockedRegistrationOperationStatusParser).getStatus();


        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn("Test Error Message").when(mockedDeviceRegistrationResultParser).getErrorMessage();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(2)).getStatus();
        }
    }


    @Test
    public void invokeStatusTriggersRegistrationCBOnNullParser() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register unassigned to status unassigned
        doReturn("unassigned", "unassigned").when(mockedRegistrationOperationStatusParser).getStatus();


        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(null).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig,
                mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(2)).getStatus();
        }
    }

    @Test
    public void invokeStatusTriggersRegistrationCBOnNullStatus() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register unassigned to status unassigned
        doReturn("assigning", "assigning", null).when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(3)).getStatus();
        }
    }

    @Test
    public void invokeStatusTriggersRegistrationCBOnInaccurateStatus() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register unassigned to status unassigned
        doReturn("assigning", "assigning", "blah", "blah").when(mockedRegistrationOperationStatusParser).getStatus();




        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(4)).getStatus();
        }
    }

    @Test
    public void invokeRegisterTriggersRegistrationCBOnInaccurateStatus() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_REGISTRATION, TimeUnit.MILLISECONDS);

        // Moving from status register unassigned to status unassigned
        doReturn("blah").when(mockedRegistrationOperationStatusParser).getStatus();

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(1)).getStatus();
        }
    }


    @Test
    public void invokeRegisterTriggersRegistrationCBOnNullResponse() throws Exception
    {
        // arrange
        constructorExpectations();

        // Register expectations
        doReturn(null).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_REGISTRATION, TimeUnit.MILLISECONDS);

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();
    }

    @Test
    public void invokeRegisterTriggersCBOnNullStatus() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_REGISTRATION, TimeUnit.MILLISECONDS);

        // Moving from status register unassigned to status unassigned
        doReturn(null).when(mockedRegistrationOperationStatusParser).getStatus();

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(1)).getStatus();
        }
    }

    @Test
    public void invokeRegisterTriggersCBOnNullOperationId() throws Exception
    {
        // arrange
        constructorExpectations();
        // Register expectations
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_REGISTRATION, TimeUnit.MILLISECONDS);
        doReturn("assigned").when(mockedRegistrationOperationStatusParser).getStatus();
        doReturn(null).when(mockedRegistrationOperationStatusParser).getOperationId();

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();
    }

    //SRS_provisioningtask_25_006: [ This method shall invoke the status callback, if any of the task fail or throw any exception. ]
    @Test
    public void timeoutExceptionTriggersCallback() throws Exception
    {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);
        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();
    }

    //SRS_provisioningtask_25_014: [ This method shall shutdown the executors if they have not already shutdown. ]
    @Test
    public void closeShutsDownExecutorNow() throws Exception
    {
        //arrange
        constructorExpectations();
        doReturn(false).when(mockedExecutorService).isShutdown();

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);
        //act
        TestReflection.invoke(testProvisioningTask, "close");

        verify(mockedProvisioningDeviceClientContract, times(1)).close();
        verify(mockedExecutorService, times(1)).shutdownNow();
    }

    @Test
    public void closeShutsDownExecutor() throws Exception
    {
        //arrange
        constructorExpectations();
        doReturn(true).when(mockedExecutorService).isShutdown();

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        TestReflection.invoke(testProvisioningTask, "close");

        verify(mockedProvisioningDeviceClientContract, times(1)).close();
        verify(mockedExecutorService, times(0)).shutdownNow();
    }

    //SRS_provisioningtask_25_002: [ Constructor throw ProvisioningDeviceClientException if provisioningDeviceClientConfig , securityProvider or provisioningDeviceClientContract is null.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullConfig() throws Exception
    {
        //arrange
        //act
        ProvisioningTask testProvisioningTask = new ProvisioningTask(null, mockedProvisioningDeviceClientContract);
        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullSecurityProvider() throws Exception
    {
        //arrange
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getSecurityProvider();

        //act
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);
        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullContract() throws Exception
    {
        //arrange
        //act
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, null);
        //assert
    }

    //SRS_provisioningtask_25_007: [ This method shall invoke Register task and status task to execute the state machine of the service as per below rules.]
    /*    Service State Machine Rules

    SRS_provisioningtask_25_008: [ This method shall invoke register task and wait for it to complete.]
    SRS_provisioningtask_25_009: [ This method shall invoke status callback with status PROVISIONING_DEVICE_STATUS_AUTHENTICATED if register task completes successfully.]
    SRS_provisioningtask_25_010: [ This method shall invoke status task to get the current state of the device registration and wait until a terminal state is reached.]
    SRS_provisioningtask_25_011: [ Upon reaching one of the terminal state i.e ASSIGNED, this method shall invoke registration callback with the information retrieved from service for IotHub Uri and DeviceId. Also if status callback is defined then it shall be invoked with status PROVISIONING_DEVICE_STATUS_ASSIGNED.]
    SRS_provisioningtask_25_012: [ Upon reaching one of the terminal states i.e FAILED or DISABLED, this method shall invoke registration callback with error message received from service. Also if status callback is defined then it shall be invoked with status PROVISIONING_DEVICE_STATUS_ERROR.]
    SRS_provisioningtask_25_013: [ Upon reaching intermediate state i.e UNASSIGNED or ASSIGNING, this method shall continue to query for status until a terminal state is reached. Also if status callback is defined then it shall be invoked with status PROVISIONING_DEVICE_STATUS_ASSIGNING.]
    */
    @Test
    public void invokeRegisterReturnsUnassignedToAssignedSucceeds() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status unassigned to assigned
        doReturn("unassigned", "unassigned", "assigned", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();


        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations




        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn(TEST_HUB).when(mockedDeviceRegistrationResultParser).getAssignedHub();
        doReturn(TEST_DEVICE_ID).when(mockedDeviceRegistrationResultParser).getDeviceId();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), nullable(Exception.class), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //SRS_ProvisioningTask_34_016: [ Upon reaching the terminal state ASSIGNED, if the saved security client is an instance of SecurityClientTpm, the security client shall decrypt and store the authentication key from the statusResponseParser.]
    @Test
    public void invokeRegisterReturnsAssigningToStatusAssignedSucceedsWithTPMSecurityProvider() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();

        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn(TEST_HUB).when(mockedDeviceRegistrationResultParser).getAssignedHub();
        doReturn(TEST_DEVICE_ID).when(mockedDeviceRegistrationResultParser).getDeviceId();
        doReturn(mockedTpm).when(mockedDeviceRegistrationResultParser).getTpm();
        doReturn(encodeBase64String("some auth key".getBytes(StandardCharsets.UTF_8))).when(mockedTpm).getAuthenticationKey();
        doReturn(mockedSecurityProviderTpm).when(mockedProvisioningDeviceClientConfig).getSecurityProvider();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), isNull(), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();
        verify(mockedTpm, times(3)).getAuthenticationKey();
        verify(mockedSecurityProviderTpm, times(1)).activateIdentityKey(nullable(byte[].class));

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //SRS_ProvisioningTask_34_016: [ Upon reaching the terminal state ASSIGNED, if the saved security client is an instance of SecurityClientTpm, the security client shall decrypt and store the authentication key from the statusResponseParser.]
    @Test
    public void invokeRegisterReturnsAssigningToStatusAssignedSucceedsWithNonTpmSecurityProvider() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();

        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn(TEST_HUB).when(mockedDeviceRegistrationResultParser).getAssignedHub();
        doReturn(TEST_DEVICE_ID).when(mockedDeviceRegistrationResultParser).getDeviceId();
        doReturn(mockedTpm).when(mockedDeviceRegistrationResultParser).getTpm();
        doReturn("some auth key").when(mockedTpm).getAuthenticationKey();
        doReturn(mockedSecurityProvider).when(mockedProvisioningDeviceClientConfig).getSecurityProvider();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(ProvisioningDeviceClientRegistrationResult.class), isNull(), isNull());
        verify(mockedProvisioningDeviceClientContract, times(1)).open(nullable(RequestData.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).close();
        verify(mockedTpm, times(0)).getAuthenticationKey();

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //Tests_SRS_ProvisioningTask_34_017: [Upon reaching the terminal state ASSIGNED, if the saved security client is an instance of SecurityClientTpm and if the registration status json does not contain an authentication key, this function shall throw a ProvisioningDeviceClientException.]
    @Test
    public void invokeRegisterReturnsAssigningToStatusAssignedThrowsForMissingTPMJson() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();

        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        registrationStatusJsonExpectations(TEST_HUB, TEST_DEVICE_ID, null, null);
        doReturn(mockedSecurityProviderTpm).when(mockedProvisioningDeviceClientConfig).getSecurityProvider();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(RegistrationResult.class), isA(ProvisioningDeviceClientException.class), any());

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //Tests_SRS_ProvisioningTask_34_017: [Upon reaching the terminal state ASSIGNED, if the saved security client is an instance of SecurityClientTpm and if the registration status json does not contain an authentication key, this function shall throw a ProvisioningDeviceClientException.]
    @Test
    public void invokeRegisterReturnsAssigningToStatusAssignedThrowsForMissingTPMAuthenticationKeyJson() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();

        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        registrationStatusJsonExpectations(TEST_HUB, TEST_DEVICE_ID, mockedTpm, null);
        doReturn(mockedSecurityProviderTpm).when(mockedProvisioningDeviceClientConfig).getSecurityProvider();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(RegistrationResult.class), isA(ProvisioningDeviceClientException.class), any());

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //Tests_SRS_ProvisioningTask_34_017: [Upon reaching the terminal state ASSIGNED, if the saved security client is an instance of SecurityClientTpm and if the registration status json does not contain an authentication key, this function shall throw a ProvisioningDeviceClientException.]
    @Test
    public void invokeRegisterReturnsAssigningToStatusAssignedThrowsForEmptyTPMAuthenticationKeyJson() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();

        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        registrationStatusJsonExpectations(TEST_HUB, TEST_DEVICE_ID, mockedTpm, "");
        doReturn(mockedSecurityProviderTpm).when(mockedProvisioningDeviceClientConfig).getSecurityProvider();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(RegistrationResult.class), isA(ProvisioningDeviceClientException.class), any());

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //Tests_SRS_ProvisioningTask_34_018: [Upon reaching the terminal state ASSIGNED, if the registration status json is missing an assigned hub or device id, this function shall throw a ProvisioningDeviceClientException.]
    @Test
    public void invokeRegisterReturnsAssigningToStatusAssignedThrowsForMissingDeviceIdJson() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        registrationStatusJsonExpectations(TEST_HUB, null, null, null);

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(RegistrationResult.class), isA(ProvisioningDeviceClientException.class), any());

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //Tests_SRS_ProvisioningTask_34_018: [Upon reaching the terminal state ASSIGNED, if the registration status json is missing an assigned hub or device id, this function shall throw a ProvisioningDeviceClientException.]
    @Test
    public void invokeRegisterReturnsAssigningToStatusAssignedThrowsForEmptyDeviceIdJson() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();

        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        registrationStatusJsonExpectations(TEST_HUB, "", null, null);

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(RegistrationResult.class), isA(ProvisioningDeviceClientException.class), any());

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //Tests_SRS_ProvisioningTask_34_018: [Upon reaching the terminal state ASSIGNED, if the registration status json is missing an assigned hub or device id, this function shall throw a ProvisioningDeviceClientException.]
    @Test
    public void invokeRegisterReturnsAssigningToStatusAssignedThrowsForMissingHostnameJson() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();

        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        registrationStatusJsonExpectations(null, TEST_DEVICE_ID, null, null);

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(RegistrationResult.class), isA(ProvisioningDeviceClientException.class), any());

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //Tests_SRS_ProvisioningTask_34_018: [Upon reaching the terminal state ASSIGNED, if the registration status json is missing an assigned hub or device id, this function shall throw a ProvisioningDeviceClientException.]
    @Test
    public void invokeRegisterReturnsAssigningToStatusAssignedThrowsForEmptyHostnameJson() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();
        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        registrationStatusJsonExpectations("", TEST_DEVICE_ID, null, null);

        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(RegistrationResult.class), isA(ProvisioningDeviceClientException.class), any());

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    //SRS_ProvisioningTask_25_006: [ This method shall invoke the status callback, if any of the task fail or throw any exception. ]
    @Test
    public void securityClientExceptionThrownHandledByStatusCallback() throws Exception
    {
        try
        {
        // arrange
        constructorExpectations();

        // Register expectations
        registerExpectations();

        // Moving from status register assigning to status assigned
        doReturn("assigning", "assigning", "assigning", "assigned", "assigned").when(mockedRegistrationOperationStatusParser).getStatus();



        // Invoke Status expectations
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_STATUS_UPDATE, TimeUnit.MILLISECONDS);

        // State machine expectations



        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn(TEST_HUB).when(mockedDeviceRegistrationResultParser).getAssignedHub();
        doReturn(TEST_DEVICE_ID).when(mockedDeviceRegistrationResultParser).getDeviceId();
        doReturn(mockedTpm).when(mockedDeviceRegistrationResultParser).getTpm();
        doAnswer(invocation -> { throw mockSecurityProviderException; }).when(mockedTpm).getAuthenticationKey();
        doReturn(mockedSecurityProviderTpm).when(mockedProvisioningDeviceClientConfig).getSecurityProvider();
        ProvisioningTask testProvisioningTask = new ProvisioningTask(mockedProvisioningDeviceClientConfig, mockedProvisioningDeviceClientContract);

        //act
        testProvisioningTask.call();

        //assert
        verify(mockedProvisioningDeviceClientRegistrationCallback, times(1)).run(nullable(RegistrationResult.class), eq(mockSecurityProviderException), any());

        }
        finally
        {
            verify(mockedRegistrationOperationStatusParser, times(5)).getStatus();
        }
    }

    private void registerExpectations() throws Exception
    {
        doReturn(mockedRegistrationOperationStatusParser).when(mockedFutureTask).get(MAX_TIME_TO_WAIT_FOR_REGISTRATION, TimeUnit.MILLISECONDS);
        doReturn(TEST_OPERATION_ID).when(mockedRegistrationOperationStatusParser).getOperationId();
    }

    private void registrationStatusJsonExpectations(String hostname, String deviceId, TpmRegistrationResultParser mockedTpmRegistrationResultParser, String authenticationKey) throws Exception
    {
        doReturn(mockedDeviceRegistrationResultParser).when(mockedRegistrationOperationStatusParser).getRegistrationState();
        doReturn(hostname).when(mockedDeviceRegistrationResultParser).getAssignedHub();
        doReturn(deviceId).when(mockedDeviceRegistrationResultParser).getDeviceId();
        doReturn(mockedTpmRegistrationResultParser).when(mockedDeviceRegistrationResultParser).getTpm();

        if (mockedTpmRegistrationResultParser != null)
        {
            doReturn(authenticationKey).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        }
    }
}
