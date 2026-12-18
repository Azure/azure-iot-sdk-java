/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.device.internal.task;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.internal.ProvisioningDeviceClientConfig;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.ProvisioningDeviceClientContract;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.ResponseCallback;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.UrlPathBuilder;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceClientException;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceSecurityException;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.DeviceRegistrationParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.ProvisioningErrorParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.RegistrationOperationStatusParser;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProvider;
import org.junit.Test;
import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static com.microsoft.azure.sdk.iot.provisioning.device.internal.task.ContractState.DPS_REGISTRATION_RECEIVED;
import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;

/*
    Unit tests for Status task
    Coverage : 80% Method, 82% Line
 */
public class StatusTaskTest
{
    private org.mockito.MockedStatic<RegistrationOperationStatusParser> RegistrationOperationStatusParserStatic;
    private org.mockito.MockedStatic<ProvisioningErrorParser> ProvisioningErrorParserStatic;
    private org.mockito.MockedConstruction<ProvisioningDeviceClientConfig> ProvisioningDeviceClientConfigConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProvisioningDeviceClientConfigConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Authorization> AuthorizationConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> AuthorizationConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<DeviceRegistrationParser> DeviceRegistrationParserConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> DeviceRegistrationParserConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<UrlPathBuilder> UrlPathBuilderConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> UrlPathBuilderConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ResponseData> ResponseDataConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ResponseDataConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<RequestData> RequestDataConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> RequestDataConstructionContexts = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedSecurityProvider = mock(SecurityProvider.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientContract = mock(ProvisioningDeviceClientContract.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientConfig = mock(ProvisioningDeviceClientConfig.class, RETURNS_DEEP_STUBS);
        mockedAuthorization = mock(Authorization.class, RETURNS_DEEP_STUBS);
        mockedDeviceRegistrationParser = mock(DeviceRegistrationParser.class, RETURNS_DEEP_STUBS);
        mockedUrlPathBuilder = mock(UrlPathBuilder.class, RETURNS_DEEP_STUBS);
        mockedSslContext = mock(SSLContext.class, RETURNS_DEEP_STUBS);
        mockedRegistrationOperationStatusParser = mock(RegistrationOperationStatusParser.class, RETURNS_DEEP_STUBS);
        mockedResponseCallback = mock(ResponseCallback.class, RETURNS_DEEP_STUBS);
        mockedResponseData = mock(ResponseData.class, RETURNS_DEEP_STUBS);
        mockedRequestData = mock(RequestData.class, RETURNS_DEEP_STUBS);
        RegistrationOperationStatusParserStatic = mockStatic(RegistrationOperationStatusParser.class);
        ProvisioningErrorParserStatic = mockStatic(ProvisioningErrorParser.class);
        ProvisioningDeviceClientConfigConstruction = mockConstruction(ProvisioningDeviceClientConfig.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedProvisioningDeviceClientConfig)), (mock, context) -> ProvisioningDeviceClientConfigConstructionContexts.add(context));
        AuthorizationConstruction = mockConstruction(Authorization.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedAuthorization)), (mock, context) -> AuthorizationConstructionContexts.add(context));
        DeviceRegistrationParserConstruction = mockConstruction(DeviceRegistrationParser.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedDeviceRegistrationParser)), (mock, context) -> DeviceRegistrationParserConstructionContexts.add(context));
        UrlPathBuilderConstruction = mockConstruction(UrlPathBuilder.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedUrlPathBuilder)), (mock, context) -> UrlPathBuilderConstructionContexts.add(context));
        ResponseDataConstruction = mockConstruction(ResponseData.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedResponseData)), (mock, context) -> ResponseDataConstructionContexts.add(context));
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
            if (RequestDataConstruction != null) RequestDataConstruction.close();
            if (ResponseDataConstruction != null) ResponseDataConstruction.close();
            if (UrlPathBuilderConstruction != null) UrlPathBuilderConstruction.close();
            if (DeviceRegistrationParserConstruction != null) DeviceRegistrationParserConstruction.close();
            if (AuthorizationConstruction != null) AuthorizationConstruction.close();
            if (ProvisioningDeviceClientConfigConstruction != null) ProvisioningDeviceClientConfigConstruction.close();
            if (ProvisioningErrorParserStatic != null) ProvisioningErrorParserStatic.close();
            if (RegistrationOperationStatusParserStatic != null) RegistrationOperationStatusParserStatic.close();
        }
    }

    private static final String TEST_OPERATION_ID = "testOperationId";
    private static final String TEST_REGISTRATION_ID = "testRegistrationId";

    SecurityProvider mockedSecurityProvider;
    ProvisioningDeviceClientContract mockedProvisioningDeviceClientContract;
    ProvisioningDeviceClientConfig mockedProvisioningDeviceClientConfig;
    Authorization mockedAuthorization;
    DeviceRegistrationParser mockedDeviceRegistrationParser;
    UrlPathBuilder mockedUrlPathBuilder;
    SSLContext mockedSslContext;
    RegistrationOperationStatusParser mockedRegistrationOperationStatusParser;
    ResponseCallback mockedResponseCallback;
    ResponseData mockedResponseData;
    RequestData mockedRequestData;

    //Tests_SRS_StatusTask_25_001: [ Constructor shall save operationId , dpsSecurityProvider, provisioningDeviceClientContract and authorization. ]
    @Test
    public void constructorSucceeds() throws Exception
    {
        //arrange
        //act
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                        SecurityProvider.class,
                        ProvisioningDeviceClientContract.class,
                        ProvisioningDeviceClientConfig.class,
                        String.class,
                        Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
        //assert
        assertNotNull(TestReflection.getField(statusTask, "securityProvider"));
        assertNotNull(TestReflection.getField(statusTask, "provisioningDeviceClientContract"));
        assertNotNull(TestReflection.getField(statusTask, "authorization"));
        assertEquals(TEST_OPERATION_ID, TestReflection.getField(statusTask, "operationId"));
    }

    //Tests_SRS_StatusTask_25_002: [ Constructor shall throw ProvisioningDeviceClientException if operationId , dpsSecurityProvider, authorization or provisioningDeviceClientContract is null. ]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullSecurityProvider() throws Exception
    {
        //act
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                        SecurityProvider.class,
                        ProvisioningDeviceClientContract.class,
                        ProvisioningDeviceClientConfig.class,
                        String.class,
                        Authorization.class
                },
                null,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullContract() throws Exception
    {
        //act
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                        SecurityProvider.class,
                        ProvisioningDeviceClientContract.class,
                        ProvisioningDeviceClientConfig.class,
                        String.class,
                        Authorization.class
                },
                mockedSecurityProvider,
                null,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullOperationId() throws Exception
    {
        //act
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                null,
                mockedAuthorization);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnEmptyOperationId() throws Exception
    {
        //act
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                "",
                mockedAuthorization);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullAuth() throws Exception
    {
        //act
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                null);
    }

    @Test
    public void getRegistrationStatusSucceeds() throws Exception
    {
        //arrange
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProvider).getRegistrationId();
        TestReflection.invoke(doReturn(mockedSslContext).when(mockedAuthorization), "getSslContext");
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        RegistrationOperationStatusParserStatic.when(() -> RegistrationOperationStatusParser.createFromJson(nullable(String.class))).thenReturn(mockedRegistrationOperationStatusParser);

        //act
        statusTask.call();
        //assert
        verify(mockedProvisioningDeviceClientContract, times(1)).getRegistrationStatus(nullable(RequestData.class), nullable(ResponseCallback.class), any());
    }

    //Tests_SRS_StatusTask_25_003: [ This method shall throw ProvisioningDeviceClientException if registration id is null or empty. ]
    @Test (expected = ProvisioningDeviceSecurityException.class)
    public void getRegistrationStatusThrowsOnNullRegId() throws Exception
    {
        //arrange
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
        doReturn(null).when(mockedSecurityProvider).getRegistrationId();

        //act
        statusTask.call();
    }

    @Test (expected = ProvisioningDeviceSecurityException.class)
    public void getRegistrationStatusThrowsOnEmptyRegId() throws Exception
    {
        //arrange
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
        doReturn("").when(mockedSecurityProvider).getRegistrationId();

        //act
        statusTask.call();
    }

    //Tests_SRS_StatusTask_25_004: [ This method shall retrieve the SSL context from Authorization and throw ProvisioningDeviceClientException if it is null. ]
    @Test (expected = ProvisioningDeviceSecurityException.class)
    public void getRegistrationStatusThrowsOnNullSslContext() throws Exception
    {
        //arrange
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProvider).getRegistrationId();
        TestReflection.invoke(doReturn(null).when(mockedAuthorization), "getSslContext");

        //act
        statusTask.call();
    }

    //Tests_SRS_StatusTask_25_005: [ This method shall trigger getRegistrationState on the contract API and wait for response and return it. ]
    @Test (expected = IOException.class)
    public void getRegistrationStatusThrowsOnContractGetStatusFails() throws Exception
    {
        //arrange
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProvider).getRegistrationId();
        TestReflection.invoke(doReturn(mockedSslContext).when(mockedAuthorization), "getSslContext");
        doAnswer(invocation -> { throw new IOException("testException"); }).when(mockedProvisioningDeviceClientContract).getRegistrationStatus(nullable(RequestData.class), nullable(ResponseCallback.class), any());

        //act
        statusTask.call();
    }

    //Tests_SRS_StatusTask_25_006: [ This method shall throw ProvisioningDeviceClientException if null response or no response is received in maximum time of 90 seconds. ]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsIfNoResponseReceivedInMaxTime() throws Exception
    {
        //arrange
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProvider).getRegistrationId();
        TestReflection.invoke(doReturn(mockedSslContext).when(mockedAuthorization), "getSslContext");

        //act
        statusTask.call();
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnNullResponseReceived() throws Exception
    {
        //arrange
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class, new Class[] {
                        SecurityProvider.class,
                        ProvisioningDeviceClientContract.class,
                        ProvisioningDeviceClientConfig.class,
                        String.class,
                        Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID, mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProvider).getRegistrationId();
        TestReflection.invoke(doReturn(mockedSslContext).when(mockedAuthorization), "getSslContext");
        TestReflection.invoke(doReturn(null).when(mockedResponseData), "getResponseData");

        //act
        statusTask.call();
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnInterruptedException() throws Exception
    {
        //arrange
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class, new Class[] {
                    SecurityProvider.class,
                    ProvisioningDeviceClientContract.class,
                    ProvisioningDeviceClientConfig.class,
                    String.class,
                    Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProvider).getRegistrationId();
        TestReflection.invoke(doReturn(mockedSslContext).when(mockedAuthorization), "getSslContext");
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        RegistrationOperationStatusParserStatic.when(() -> RegistrationOperationStatusParser.createFromJson(nullable(String.class))).thenAnswer(invocation -> { throw new InterruptedException(); });

        //act
        statusTask.call();
    }

    //Tests_SRS_StatusTask_34_007: [ If the response data cannot be parsed into a RegistrationOperationStatusParser,
    // this function shall parse it into a ProvisioningErrorParser and throw a ProvisioningDeviceClientException with the parsed message. ]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusFallsBackToErrorParserIfRegistrationOperationStatusParsingFails() throws Exception
    {
        ProvisioningErrorParser mockedProvisioningErrorParser = mock(ProvisioningErrorParser.class, RETURNS_DEEP_STUBS);
        //arrange
        StatusTask statusTask = TestReflection.newInstance(
                StatusTask.class,
                new Class[] {
                        SecurityProvider.class,
                        ProvisioningDeviceClientContract.class,
                        ProvisioningDeviceClientConfig.class,
                        String.class,
                        Authorization.class
                },
                mockedSecurityProvider,
                mockedProvisioningDeviceClientContract,
                mockedProvisioningDeviceClientConfig,
                TEST_OPERATION_ID,
                mockedAuthorization);
        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProvider).getRegistrationId();
        TestReflection.invoke(doReturn(mockedSslContext).when(mockedAuthorization), "getSslContext");
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        RegistrationOperationStatusParserStatic.when(() -> RegistrationOperationStatusParser.createFromJson(nullable(String.class))).thenAnswer(invocation -> { throw new IllegalArgumentException("Some illegal argumentException"); });
        ProvisioningErrorParserStatic.when(() -> ProvisioningErrorParser.createFromJson(nullable(String.class))).thenReturn(mockedProvisioningErrorParser);

        //act
        statusTask.call();
        //assert
        verify(mockedProvisioningErrorParser, times(1)).getExceptionMessage();
    }
}
