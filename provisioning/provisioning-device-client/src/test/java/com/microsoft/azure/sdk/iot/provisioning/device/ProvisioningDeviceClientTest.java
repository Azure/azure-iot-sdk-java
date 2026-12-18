/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.device;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.ProvisioningDeviceClient;
import com.microsoft.azure.sdk.iot.provisioning.device.ProvisioningDeviceClientRegistrationCallback;
import com.microsoft.azure.sdk.iot.provisioning.device.ProvisioningDeviceClientTransportProtocol;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.ProvisioningDeviceClientConfig;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.ProvisioningDeviceClientContract;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceClientException;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.ProvisioningTask;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProvider;
import org.junit.Test;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/*
    Unit tests for ProvisioningDeviceClient
    Coverage : 100% methods, 100% lines
 */

public class ProvisioningDeviceClientTest
{
    private org.mockito.MockedStatic<ProvisioningDeviceClientContract> ProvisioningDeviceClientContractStatic;
    private org.mockito.MockedStatic<Executors> ExecutorsStatic;
    private org.mockito.MockedConstruction<ProvisioningDeviceClientConfig> ProvisioningDeviceClientConfigConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProvisioningDeviceClientConfigConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ProvisioningTask> ProvisioningTaskConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProvisioningTaskConstructionContexts = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedSecurityProvider = mock(SecurityProvider.class, RETURNS_DEEP_STUBS);
        mockedRegistrationCB = mock(ProvisioningDeviceClientRegistrationCallback.class, RETURNS_DEEP_STUBS);
        mockedExecutorService = mock(ExecutorService.class, RETURNS_DEEP_STUBS);
        mockedExecutors = mock(Executors.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientConfig = mock(ProvisioningDeviceClientConfig.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientContract = mock(ProvisioningDeviceClientContract.class, RETURNS_DEEP_STUBS);
        mockedProvisioningTask = mock(ProvisioningTask.class, RETURNS_DEEP_STUBS);
        ProvisioningDeviceClientContractStatic = mockStatic(ProvisioningDeviceClientContract.class);
        ExecutorsStatic = mockStatic(Executors.class);
        ExecutorsStatic.when(() -> Executors.newFixedThreadPool(anyInt())).thenReturn(mockedExecutorService);
        ProvisioningDeviceClientContractStatic.when(() -> ProvisioningDeviceClientContract.createProvisioningContract(nullable(ProvisioningDeviceClientConfig.class))).thenReturn(mockedProvisioningDeviceClientContract);
        ProvisioningDeviceClientConfigConstruction = mockConstruction(ProvisioningDeviceClientConfig.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedProvisioningDeviceClientConfig)), (mock, context) -> ProvisioningDeviceClientConfigConstructionContexts.add(context));
        ProvisioningTaskConstruction = mockConstruction(ProvisioningTask.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedProvisioningTask)), (mock, context) -> ProvisioningTaskConstructionContexts.add(context));
    }

    @org.junit.After
    public void closeMocks() throws Throwable
    {
        try
        {
        }
        finally
        {
            if (ProvisioningTaskConstruction != null) ProvisioningTaskConstruction.close();
            if (ProvisioningDeviceClientConfigConstruction != null) ProvisioningDeviceClientConfigConstruction.close();
            if (ExecutorsStatic != null) ExecutorsStatic.close();
            if (ProvisioningDeviceClientContractStatic != null) ProvisioningDeviceClientContractStatic.close();
        }
    }

    private static final String END_POINT = "testEndPoint";
    private static final String SCOPE_ID = "testScopeId";
    private static final ProvisioningDeviceClientTransportProtocol TEST_PROTOCOL = ProvisioningDeviceClientTransportProtocol.HTTPS;
    private static final String CUSTOM_PAYLOAD = "{ \"dpsCustomPayload\": \"dataValue\" }";

    SecurityProvider mockedSecurityProvider;

    ProvisioningDeviceClientRegistrationCallback mockedRegistrationCB;

    ExecutorService mockedExecutorService;

    Executors mockedExecutors;

    ProvisioningDeviceClientConfig mockedProvisioningDeviceClientConfig;

    ProvisioningDeviceClientContract mockedProvisioningDeviceClientContract;

    ProvisioningTask mockedProvisioningTask;

    //SRS_ProvisioningDeviceClient_25_005: [ The constructor shall create provisioningDeviceClientConfig and set all the provided values to it.. ]
    //SRS_ProvisioningDeviceClient_25_006: [ The constructor shall create provisioningDeviceClientContract with the given config. ]
    //SRS_ProvisioningDeviceClient_25_007: [ The constructor shall create an executor service with fixed thread pool of size 1. ]
    @Test
    public void constructorSucceeds() throws Exception
    {
        //arrange
        //act
        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(END_POINT, SCOPE_ID, TEST_PROTOCOL, mockedSecurityProvider);

        //assert
        verify(mockedProvisioningDeviceClientConfig, times(1)).setProvisioningServiceGlobalEndpoint(END_POINT);
        verify(mockedProvisioningDeviceClientConfig, times(1)).setIdScope(SCOPE_ID);
        verify(mockedProvisioningDeviceClientConfig, times(1)).setSecurityProvider(mockedSecurityProvider);
        verify(mockedProvisioningDeviceClientConfig, times(1)).setProtocol(TEST_PROTOCOL);
        ProvisioningDeviceClientContractStatic.verify(() -> ProvisioningDeviceClientContract.createProvisioningContract(nullable(ProvisioningDeviceClientConfig.class)), times(1));
        ExecutorsStatic.verify(() -> Executors.newFixedThreadPool(1), times(1));
    }

    //SRS_ProvisioningDeviceClient_25_001: [ The constructor shall throw IllegalArgumentException if globalEndpoint is null or empty. ]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNullEndPoint() throws Exception
    {
        //act
        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(null, SCOPE_ID, TEST_PROTOCOL, mockedSecurityProvider);
    }

    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnEmptyEndPoint() throws Exception
    {
        //act
        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create("", SCOPE_ID, TEST_PROTOCOL, mockedSecurityProvider);
    }

    //SRS_ProvisioningDeviceClient_25_002: [ The constructor shall throw IllegalArgumentException if SCOPE_ID is null or empty. ]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNullScopeId() throws Exception
    {
        //act
        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(END_POINT, null, TEST_PROTOCOL, mockedSecurityProvider);
    }

    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnEmptyScopeId() throws Exception
    {
        //act
        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(END_POINT, "", TEST_PROTOCOL, mockedSecurityProvider);
    }

    //SRS_ProvisioningDeviceClient_25_003: [ The constructor shall throw IllegalArgumentException if protocol is null. ]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNullProtocol() throws Exception
    {
        //act
        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(END_POINT, SCOPE_ID, null, mockedSecurityProvider);
    }

    //SRS_ProvisioningDeviceClient_25_004: [ The constructor shall throw IllegalArgumentException if securityClient is null. ]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNullSecurityClient() throws Exception
    {
        //act
        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(END_POINT, SCOPE_ID, TEST_PROTOCOL, null);
    }

    //SRS_ProvisioningDeviceClient_25_009: [ This method shall set the config with the callback. ]
    //SRS_ProvisioningDeviceClient_25_010: [ This method shall start the executor with the ProvisioningTask. ]
    @Test
    public void registerSucceeds() throws Exception
    {
        //arrange
        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(END_POINT, SCOPE_ID, TEST_PROTOCOL, mockedSecurityProvider);
        //act
        testProvisioningDeviceClient.registerDevice(mockedRegistrationCB, null);

        //assert
        verify(mockedProvisioningDeviceClientConfig, times(1)).setRegistrationCallback(nullable(ProvisioningDeviceClientRegistrationCallback.class), any());
        verify(mockedExecutorService, times(1)).submit(nullable(ProvisioningTask.class));
    }

    //SRS_ProvisioningDeviceClient_25_008: [ This method shall throw IllegalArgumentException if provisioningDeviceClientRegistrationCallback is null. ]
    @Test (expected = IllegalArgumentException.class)
    public void registerThrowsOnNullCB() throws Exception
    {
        //arrange
        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(END_POINT, SCOPE_ID, TEST_PROTOCOL, mockedSecurityProvider);
        //act
        testProvisioningDeviceClient.registerDevice(null, null);
    }

    //SRS_ProvisioningDeviceClient_25_011: [ This method shall check if executor is terminated and if not shall shutdown the executor. ]
    @Test
    public void closeSucceeds() throws Exception
    {
        //arrange
        doReturn(false).when(mockedExecutorService).isTerminated();

        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(END_POINT, SCOPE_ID, TEST_PROTOCOL, mockedSecurityProvider);
        //act
        testProvisioningDeviceClient.close();
        //assert
        verify(mockedExecutorService, times(1)).shutdownNow();
    }

    @Test
    public void closeTerminatedSucceeds() throws Exception
    {
        //arrange
        doReturn(true).when(mockedExecutorService).isTerminated();

        ProvisioningDeviceClient testProvisioningDeviceClient = ProvisioningDeviceClient.create(END_POINT, SCOPE_ID, TEST_PROTOCOL, mockedSecurityProvider);
        //act
        testProvisioningDeviceClient.close();
        //assert
        verify(mockedExecutorService, times(0)).shutdownNow();
    }
}
