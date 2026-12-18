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
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.*;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.DeviceRegistrationParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.ProvisioningErrorParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.RegistrationOperationStatusParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.TpmRegistrationResultParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.Authorization;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.RegisterTask;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.RequestData;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.ResponseData;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProvider;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderSymmetricKey;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderTpm;
import com.microsoft.azure.sdk.iot.provisioning.security.SecurityProviderX509;
import org.junit.Test;
import javax.net.ssl.SSLContext;
import java.net.MalformedURLException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static com.microsoft.azure.sdk.iot.provisioning.device.internal.task.ContractState.DPS_REGISTRATION_RECEIVED;
import static com.microsoft.azure.sdk.iot.provisioning.device.internal.task.ContractState.DPS_REGISTRATION_UNKNOWN;
import static org.junit.Assert.assertNotNull;

/*
    Unit Test for Register Task
    Coverage : 88% Method, 92% Line (private classes are non testable)
 */
public class RegisterTaskTest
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
        mockedSecurityProviderSymmetricKey = mock(SecurityProviderSymmetricKey.class, RETURNS_DEEP_STUBS);
        mockedSecurityProviderTpm = mock(SecurityProviderTpm.class, RETURNS_DEEP_STUBS);
        mockedDpsSecurityProviderX509 = mock(SecurityProviderX509.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientContract = mock(ProvisioningDeviceClientContract.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientConfig = mock(ProvisioningDeviceClientConfig.class, RETURNS_DEEP_STUBS);
        mockedAuthorization = mock(Authorization.class, RETURNS_DEEP_STUBS);
        mockedDeviceRegistrationParser = mock(DeviceRegistrationParser.class, RETURNS_DEEP_STUBS);
        mockedUrlPathBuilder = mock(UrlPathBuilder.class, RETURNS_DEEP_STUBS);
        mockedUrlEncoder = mock(URLEncoder.class, RETURNS_DEEP_STUBS);
        mockedTpmRegistrationResultParser = mock(TpmRegistrationResultParser.class, RETURNS_DEEP_STUBS);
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

    private static final String TEST_REGISTRATION_ID = "testRegistrationId";
    private static final String TEST_EK = "testEK";
    private static final String TEST_SRK = "testSRK";
    private static final String TEST_AUTH_KEY = "testAuthKey";

    SecurityProvider mockedSecurityProvider;
    SecurityProviderSymmetricKey mockedSecurityProviderSymmetricKey;
    SecurityProviderTpm mockedSecurityProviderTpm;
    SecurityProviderX509 mockedDpsSecurityProviderX509;
    ProvisioningDeviceClientContract mockedProvisioningDeviceClientContract;
    ProvisioningDeviceClientConfig mockedProvisioningDeviceClientConfig;
    Authorization mockedAuthorization;
    DeviceRegistrationParser mockedDeviceRegistrationParser;
    UrlPathBuilder mockedUrlPathBuilder;
    URLEncoder mockedUrlEncoder;
    TpmRegistrationResultParser mockedTpmRegistrationResultParser;
    SSLContext mockedSslContext;
    RegistrationOperationStatusParser mockedRegistrationOperationStatusParser;
    ResponseCallback mockedResponseCallback;
    ResponseData mockedResponseData;
    RequestData mockedRequestData;

    //Tests_SRS_RegisterTask_25_001: [ Constructor shall save provisioningDeviceClientConfig , securityProvider, provisioningDeviceClientContract and authorization.]
    @Test
    public void constructorSucceeds() throws Exception
    {
        //arrange

        //act
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig, mockedSecurityProvider,
                                                                mockedProvisioningDeviceClientContract, mockedAuthorization);
        //assert
        assertNotNull(TestReflection.getField(registerTask, "provisioningDeviceClientConfig"));
        assertNotNull(TestReflection.getField(registerTask, "securityProvider"));
        assertNotNull(TestReflection.getField(registerTask, "provisioningDeviceClientContract"));
        assertNotNull(TestReflection.getField(registerTask, "authorization"));
        assertNotNull(TestReflection.getField(registerTask, "responseCallback"));
    }

    //Tests_SRS_RegisterTask_25_002: [ Constructor throw ProvisioningDeviceClientException if provisioningDeviceClientConfig , securityProvider, authorization or provisioningDeviceClientContract is null.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullConfig() throws Exception
    {
        //arrange
        //act
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, new Class[]{ProvisioningDeviceClientConfig.class,
                                                                        SecurityProvider.class, ProvisioningDeviceClientContract.class,
                                                                        Authorization.class},
                                                                null, mockedSecurityProvider,
                                                                mockedProvisioningDeviceClientContract, mockedAuthorization);
        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullSecurityProvider() throws Exception
    {
        //arrange
        //act
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, new Class[]{ProvisioningDeviceClientConfig.class,
                                                                        SecurityProvider.class, ProvisioningDeviceClientContract.class,
                                                                        Authorization.class},
                                                                mockedProvisioningDeviceClientConfig, null,
                                                                mockedProvisioningDeviceClientContract, mockedAuthorization);
        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullContract() throws Exception
    {
        //act
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, new Class[]{ProvisioningDeviceClientConfig.class,
                                                                        SecurityProvider.class, ProvisioningDeviceClientContract.class,
                                                                        Authorization.class},
                                                                mockedProvisioningDeviceClientConfig, mockedSecurityProvider,
                                                                null, mockedAuthorization);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullAuthorization() throws Exception
    {
        //act
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, new Class[]{ProvisioningDeviceClientConfig.class,
                                                                        SecurityProvider.class, ProvisioningDeviceClientContract.class,
                                                                        Authorization.class},
                                                                mockedProvisioningDeviceClientConfig, mockedSecurityProvider,
                                                                mockedProvisioningDeviceClientContract, null);
    }

    //Tests_SRS_RegisterTask_25_006: [ If the provided security client is for X509 then, this method shall trigger authenticateWithProvisioningService on the contract API and wait for response and return it. ]
    @Test
    public void authenticateWithX509Succeeds() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedDpsSecurityProviderX509, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedDpsSecurityProviderX509).getRegistrationId();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedDpsSecurityProviderX509).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        //act
        registerTask.call();

        //assert
        TestReflection.invoke(verify(mockedAuthorization, times(1)), "setSslContext", mockedSslContext);
        verify(mockedProvisioningDeviceClientContract, times(1)).authenticateWithProvisioningService(nullable(RequestData.class), nullable(ResponseCallback.class), any());
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithX509ThrowsOnNonExistentType() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProvider, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        //act
        registerTask.call();
    }


    //Tests_SRS_RegisterTask_25_003: [ If the provided security client is for X509 then, this method shall throw ProvisioningDeviceClientException if registration id is null. ]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithX509ThrowsOnNullRegId() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedDpsSecurityProviderX509, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(null).when(mockedDpsSecurityProviderX509).getRegistrationId();
        //act
        registerTask.call();

    }

    //Tests_SRS_RegisterTask_25_004: [ If the provided security client is for X509 then, this method shall save the SSL context to Authorization if it is not null and throw ProvisioningDeviceClientException otherwise. ]
    @Test (expected = ProvisioningDeviceSecurityException.class)
    public void authenticateWithX509ThrowsOnNullSSLContext() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedDpsSecurityProviderX509, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedDpsSecurityProviderX509).getRegistrationId();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(null).when(mockedDpsSecurityProviderX509).getSSLContext();
        //act
        registerTask.call();
    }

    //Tests_SRS_RegisterTask_25_007: [ If the provided security client is for X509 then, this method shall throw ProvisioningDeviceClientException if null response is received. ]
    @Test (expected = ProvisioningDeviceTransportException.class)
    public void authenticateWithX509ThrowsOnAuthenticateWithDPSFail() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedDpsSecurityProviderX509, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedDpsSecurityProviderX509).getRegistrationId();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedDpsSecurityProviderX509).getSSLContext();
        doAnswer(invocation -> { throw new ProvisioningDeviceTransportException("test transport exception"); }).when(mockedProvisioningDeviceClientContract).authenticateWithProvisioningService(nullable(RequestData.class), nullable(ResponseCallback.class), any());
        //act
        registerTask.call();
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithX509ThrowsOnThreadInterruptedException() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedDpsSecurityProviderX509, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedDpsSecurityProviderX509).getRegistrationId();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doAnswer(invocation -> { throw new InterruptedException(); }).when(mockedDpsSecurityProviderX509).getSSLContext();
        //act
        registerTask.call();
    }

    @Test
    public void authenticateWithSasTokenTpmSucceeds() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn("testUrl").when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        doReturn("testToken".getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).signWithIdentity(nullable(byte[].class));
        //act
        registerTask.call();

        //assert
        TestReflection.invoke(verify(mockedAuthorization, times(1)), "setSslContext", mockedSslContext);
        TestReflection.invoke(verify(mockedAuthorization, times(1)), "setSasToken", nullable(String.class));
        verify(mockedProvisioningDeviceClientContract, times(1)).requestNonceForTPM(nullable(RequestData.class), nullable(ResponseCallback.class), any());
        verify(mockedSecurityProviderTpm, times(1)).activateIdentityKey(nullable(byte[].class));
        verify(mockedProvisioningDeviceClientContract, times(1)).authenticateWithProvisioningService(nullable(RequestData.class), nullable(ResponseCallback.class), any());
    }

    @Test
    public void authenticateWithSasTokenSymKeySucceeds() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderSymmetricKey, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderSymmetricKey).getRegistrationId();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderSymmetricKey).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn("testUrl").when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        doReturn("testToken".getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderSymmetricKey).HMACSignData(nullable(byte[].class), nullable(byte[].class));
        //act
        registerTask.call();

        //assert
        TestReflection.invoke(verify(mockedAuthorization, times(1)), "setSslContext", mockedSslContext);
        TestReflection.invoke(verify(mockedAuthorization, times(1)), "setSasToken", nullable(String.class));
        verify(mockedProvisioningDeviceClientContract, times(0)).requestNonceForTPM(nullable(RequestData.class), nullable(ResponseCallback.class), any());
        verify(mockedSecurityProviderTpm, times(0)).activateIdentityKey(nullable(byte[].class));
        verify(mockedProvisioningDeviceClientContract, times(1)).authenticateWithProvisioningService(nullable(RequestData.class), nullable(ResponseCallback.class), any());
    }

    //Tests_SRS_RegisterTask_25_008: [ If the provided security client is for Key then, this method shall throw ProvisioningDeviceClientException if registration id or endorsement key or storage root key are null. ]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenNonceThrowsOnNullRegId() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(null).when(mockedSecurityProviderTpm).getRegistrationId();
        //act
        registerTask.call();
    }

    @Test (expected = ProvisioningDeviceSecurityException.class)
    public void authenticateWithSasTokenNonceThrowsOnNullEk() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(null).when(mockedSecurityProviderTpm).getEndorsementKey();
        //act
        registerTask.call();
    }

    @Test (expected = ProvisioningDeviceSecurityException.class)
    public void authenticateWithSasTokenNonceThrowsOnNullSRK() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(null).when(mockedSecurityProviderTpm).getStorageRootKey();
        //act
        registerTask.call();
    }

    //Tests_SRS_RegisterTask_25_009: [ If the provided security client is for Key then, this method shall save the SSL context to Authorization if it is not null and throw ProvisioningDeviceClientException otherwise. ]
    @Test (expected = ProvisioningDeviceSecurityException.class)
    public void authenticateWithSasTokenNonceThrowsOnNullSSLContext() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(null).when(mockedSecurityProviderTpm).getSSLContext();
        //act
        registerTask.call();
    }

    //Tests_SRS_RegisterTask_25_011: [ If the provided security client is for Key then, this method shall trigger requestNonceForTPM on the contract API and wait for Authentication Key and decode it from Base64. Also this method shall pass the exception back to the user if it fails. ]
    @Test (expected = ProvisioningDeviceHubException.class)
    public void authenticateWithSasTokenNonceThrowsOnRequestNonceFail() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        doAnswer(invocation -> { throw new ProvisioningDeviceHubException("test exception"); }).when(mockedProvisioningDeviceClientContract).requestNonceForTPM(nullable(RequestData.class), nullable(ResponseCallback.class), any());
        //act
        registerTask.call();
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenThrowsOnThreadInterruptedException() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doAnswer(invocation -> { throw new InterruptedException(); }).when(mockedSecurityProviderTpm).getSSLContext();
        //act
        registerTask.call();
    }

    //Tests_SRS_RegisterTask_25_013: [ If the provided security client is for Key then, this method shall throw ProvisioningDeviceClientException if Authentication Key received is null. ]
    @Test (expected = ProvisioningDeviceClientAuthenticationException.class)
    public void authenticateWithSasTokenThrowsOnNullAuthKey() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        TestReflection.invoke(doReturn(null).when(mockedResponseData), "getResponseData");
        //act
        registerTask.call();
    }

    //Tests_SRS_RegisterTask_25_018: [ If the provided security client is for Key then, this method shall import the Base 64 encoded Authentication Key into the HSM using the security client and pass the exception to the user on failure. ]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenThrowsImportKeyFailure() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doAnswer(invocation -> { throw new ProvisioningDeviceClientException("test exception"); }).when(mockedSecurityProviderTpm).activateIdentityKey(nullable(byte[].class));
        //act
        registerTask.call();
    }

    /*SRS_RegisterTask_25_014: [ If the provided security client is for Key then, this method shall construct SasToken by doing the following

            1. Build a tokenScope of format <scopeid>/registrations/<registrationId>
            2. Sign the HSM with the string of format <tokenScope>/n<expiryTime> and receive a token
            3. Encode the token to Base64 format and UrlEncode it to generate the signature. ]*/
    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenThrowsConstructTokenFailure() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doAnswer(invocation -> { throw new MalformedURLException("test exception"); }).when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        //act
        registerTask.call();

    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenThrowsUrlBuilderReturnsNull() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn(null).when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        //act
        registerTask.call();
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenThrowsUrlBuilderReturnsEmpty() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn("").when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        //act
        registerTask.call();
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenTpmThrowsConstructTokenSignDataFailure() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn("testUrl").when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        doAnswer(invocation -> { throw new ProvisioningDeviceClientException("test Exception"); }).when(mockedSecurityProviderTpm).signWithIdentity(nullable(byte[].class));
        //act
        registerTask.call();

    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenSymKeyThrowsConstructTokenSignDataFailure() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderSymmetricKey, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderSymmetricKey).getRegistrationId();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderSymmetricKey).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn("testUrl").when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        doAnswer(invocation -> { throw new ProvisioningDeviceClientException("test Exception"); }).when(mockedSecurityProviderSymmetricKey).HMACSignData(nullable(byte[].class), nullable(byte[].class));
        //act
        registerTask.call();

    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenThrowsConstructTokenSignDataReturnsNull() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn("testUrl").when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        doReturn(null).when(mockedSecurityProviderTpm).signWithIdentity(nullable(byte[].class));
        //act
        registerTask.call();

    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenThrowsConstructTokenSignDataReturnsEmpty() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn("testUrl").when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        doReturn("".getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).signWithIdentity(nullable(byte[].class));
        //act
        registerTask.call();

    }

    //Tests_SRS_RegisterTask_25_016: [ If the provided security client is for Key then, this method shall trigger authenticateWithProvisioningService on the contract API using the sasToken generated and wait for response and return it. ]
    @Test (expected = ProvisioningDeviceTransportException.class)
    public void authenticateWithSasTokenThrowsOnAuthenticateWithDPSFail() throws Exception
    {
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                                                                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                                                                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        doReturn(TEST_AUTH_KEY).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn("testUrl").when(mockedUrlPathBuilder).generateSasTokenUrl(TEST_REGISTRATION_ID);
        doReturn("testToken".getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).signWithIdentity(nullable(byte[].class));
        doAnswer(invocation -> { throw new ProvisioningDeviceTransportException("test transport exception"); }).when(mockedProvisioningDeviceClientContract).authenticateWithProvisioningService(nullable(RequestData.class), nullable(ResponseCallback.class), any());
        //act
        registerTask.call();
    }

    //Tests_SRS_StatusTask_34_010: [ If the response data cannot be parsed into a RegistrationOperationStatusParser,
    // this function shall parse it into a ProvisioningErrorParser and throw a ProvisioningDeviceClientException with the parsed message. ]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithX509FallsBackToErrorParserIfRegistrationOperationStatusParsingFails() throws Exception
    {
        ProvisioningErrorParser mockedProvisioningErrorParser = mock(ProvisioningErrorParser.class, RETURNS_DEEP_STUBS);
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                mockedDpsSecurityProviderX509, mockedProvisioningDeviceClientContract,
                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedDpsSecurityProviderX509).getRegistrationId();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedDpsSecurityProviderX509).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        RegistrationOperationStatusParserStatic.when(() -> RegistrationOperationStatusParser.createFromJson("NonNullValue")).thenAnswer(invocation -> { throw new IllegalArgumentException("this is an error"); });
        ProvisioningErrorParserStatic.when(() -> ProvisioningErrorParser.createFromJson("NonNullValue")).thenReturn(mockedProvisioningErrorParser);
        doReturn("some new exception").when(mockedProvisioningErrorParser).getExceptionMessage();
        //act
        registerTask.call();

        //assert
        ProvisioningErrorParserStatic.verify(() -> ProvisioningErrorParser.createFromJson("NonNullValue"), times(1));
        verify(mockedProvisioningErrorParser, times(1)).getExceptionMessage();
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithSasTokenFallsBackToErrorParserIfRegistrationOperationStatusParsingFails() throws Exception
    {
        ProvisioningErrorParser mockedProvisioningErrorParser = mock(ProvisioningErrorParser.class, RETURNS_DEEP_STUBS);
        //arrange
        RegisterTask registerTask = TestReflection.newInstance(RegisterTask.class, mockedProvisioningDeviceClientConfig,
                mockedSecurityProviderTpm, mockedProvisioningDeviceClientContract,
                mockedAuthorization);

        doReturn(TEST_REGISTRATION_ID).when(mockedSecurityProviderTpm).getRegistrationId();
        doReturn(TEST_EK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getEndorsementKey();
        doReturn(TEST_SRK.getBytes(StandardCharsets.UTF_8)).when(mockedSecurityProviderTpm).getStorageRootKey();
        doReturn("testJson").when(mockedDeviceRegistrationParser).toJson();
        doReturn(mockedSslContext).when(mockedSecurityProviderTpm).getSSLContext();
        TestReflection.invoke(doReturn("NonNullValue".getBytes(StandardCharsets.UTF_8)).when(mockedResponseData), "getResponseData");
        TestReflection.invoke(doReturn(DPS_REGISTRATION_RECEIVED).when(mockedResponseData), "getContractState");
        RegistrationOperationStatusParserStatic.when(() -> RegistrationOperationStatusParser.createFromJson("NonNullValue")).thenAnswer(invocation -> { throw new IllegalArgumentException("this is an error"); });
        ProvisioningErrorParserStatic.when(() -> ProvisioningErrorParser.createFromJson("NonNullValue")).thenReturn(mockedProvisioningErrorParser);
        doReturn("some new exception").when(mockedProvisioningErrorParser).getExceptionMessage();
        //act
        registerTask.call();

        //assert
        ProvisioningErrorParserStatic.verify(() -> ProvisioningErrorParser.createFromJson("NonNullValue"), times(1));
        verify(mockedProvisioningErrorParser, times(1)).getExceptionMessage();
    }
}
