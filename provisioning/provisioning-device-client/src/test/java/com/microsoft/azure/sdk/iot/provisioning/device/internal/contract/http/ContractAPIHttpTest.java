/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.http;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.transport.https.HttpMethod;
import com.microsoft.azure.sdk.iot.provisioning.device.transport.https.HttpRequest;
import com.microsoft.azure.sdk.iot.provisioning.device.transport.https.HttpResponse;
import com.microsoft.azure.sdk.iot.provisioning.device.ProvisioningDeviceClientTransportProtocol;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.ProvisioningDeviceClientConfig;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.UrlPathBuilder;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.*;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.ResponseCallback;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.DeviceRegistrationParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.TpmRegistrationResultParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.RequestData;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.ResponseData;
import org.junit.Test;
import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.apache.commons.codec.binary.Base64.encodeBase64String;
import static org.junit.Assert.assertEquals;

/*
 * Unit tests for ContractAPIHttp
 * Code coverage : 100% methods, 100% lines
 */
public class ContractAPIHttpTest
{
    private org.mockito.MockedStatic<ProvisioningDeviceClientExceptionManager> ProvisioningDeviceClientExceptionManagerStatic;
    private org.mockito.MockedStatic<TpmRegistrationResultParser> TpmRegistrationResultParserStatic;
    private org.mockito.MockedConstruction<HttpRequest> HttpRequestConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> HttpRequestConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<DeviceRegistrationParser> DeviceRegistrationParserConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> DeviceRegistrationParserConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<UrlPathBuilder> UrlPathBuilderConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> UrlPathBuilderConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<HttpResponse> HttpResponseConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> HttpResponseConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<RequestData> RequestDataConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> RequestDataConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ProvisioningDeviceClientConfig> ProvisioningDeviceClientConfigConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProvisioningDeviceClientConfigConstructionContexts = new java.util.ArrayList<>();
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedDeviceRegistrationParser = mock(DeviceRegistrationParser.class, RETURNS_DEEP_STUBS);
        mockedHttpRequest = mock(HttpRequest.class, RETURNS_DEEP_STUBS);
        mockedHttpResponse = mock(HttpResponse.class, RETURNS_DEEP_STUBS);
        mockedSslContext = mock(SSLContext.class, RETURNS_DEEP_STUBS);
        mockedResponseCallback = mock(ResponseCallback.class, RETURNS_DEEP_STUBS);
        mockedUrlPathBuilder = mock(UrlPathBuilder.class, RETURNS_DEEP_STUBS);
        mockedUrl = mock(URL.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientExceptionManager = mock(ProvisioningDeviceClientExceptionManager.class, RETURNS_DEEP_STUBS);
        mockedRequestData = mock(RequestData.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientConfig = mock(ProvisioningDeviceClientConfig.class, RETURNS_DEEP_STUBS);
        mockedTpmRegistrationResultParser = mock(TpmRegistrationResultParser.class, RETURNS_DEEP_STUBS);
        doReturn("{}").when(mockedDeviceRegistrationParser).toJson();
        doReturn("https://testHostName/register").when(mockedUrlPathBuilder).generateRegisterUrl(nullable(String.class));
        doReturn("https://testHostName/status").when(mockedUrlPathBuilder).generateRequestUrl(nullable(String.class), nullable(String.class));
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        ProvisioningDeviceClientExceptionManagerStatic = mockStatic(ProvisioningDeviceClientExceptionManager.class);
        TpmRegistrationResultParserStatic = mockStatic(TpmRegistrationResultParser.class);
        HttpRequestConstruction = mockConstruction(HttpRequest.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedHttpRequest)), (mock, context) -> HttpRequestConstructionContexts.add(context));
        DeviceRegistrationParserConstruction = mockConstruction(DeviceRegistrationParser.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedDeviceRegistrationParser)), (mock, context) -> DeviceRegistrationParserConstructionContexts.add(context));
        UrlPathBuilderConstruction = mockConstruction(UrlPathBuilder.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedUrlPathBuilder)), (mock, context) -> UrlPathBuilderConstructionContexts.add(context));
        HttpResponseConstruction = mockConstruction(HttpResponse.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedHttpResponse)), (mock, context) -> HttpResponseConstructionContexts.add(context));
        RequestDataConstruction = mockConstruction(RequestData.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedRequestData)), (mock, context) -> RequestDataConstructionContexts.add(context));
        ProvisioningDeviceClientConfigConstruction = mockConstruction(ProvisioningDeviceClientConfig.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedProvisioningDeviceClientConfig)), (mock, context) -> ProvisioningDeviceClientConfigConstructionContexts.add(context));
    }

    @org.junit.After
    public void closeMocks() throws Throwable
    {
        try
        {
            for (org.junit.function.ThrowingRunnable check : mockChecks) check.run();
        }
        finally
        {
            if (ProvisioningDeviceClientConfigConstruction != null) ProvisioningDeviceClientConfigConstruction.close();
            if (RequestDataConstruction != null) RequestDataConstruction.close();
            if (HttpResponseConstruction != null) HttpResponseConstruction.close();
            if (UrlPathBuilderConstruction != null) UrlPathBuilderConstruction.close();
            if (DeviceRegistrationParserConstruction != null) DeviceRegistrationParserConstruction.close();
            if (HttpRequestConstruction != null) HttpRequestConstruction.close();
            if (TpmRegistrationResultParserStatic != null) TpmRegistrationResultParserStatic.close();
            if (ProvisioningDeviceClientExceptionManagerStatic != null) ProvisioningDeviceClientExceptionManagerStatic.close();
        }
    }

    private static final String TEST_SCOPE_ID = "testScopeID";
    private static final String TEST_HOST_NAME = "testHostName";
    private static final String TEST_REGISTRATION_ID = "testRegistrationId";
    private static final String TEST_OPERATION_ID = "testOperationId";
    private static final String TEST_SAS_TOKEN = "testSasToken";
    private static final byte[] TEST_EK = "testEK".getBytes(StandardCharsets.UTF_8);
    private static final byte[] TEST_SRK = "testSRK".getBytes(StandardCharsets.UTF_8);

    DeviceRegistrationParser mockedDeviceRegistrationParser;

    HttpRequest mockedHttpRequest;

    HttpResponse mockedHttpResponse;

    SSLContext mockedSslContext;

    ResponseCallback mockedResponseCallback;

    UrlPathBuilder mockedUrlPathBuilder;

    URL mockedUrl;

    ProvisioningDeviceClientExceptionManager mockedProvisioningDeviceClientExceptionManager;

    RequestData mockedRequestData;

    ProvisioningDeviceClientConfig mockedProvisioningDeviceClientConfig;

    TpmRegistrationResultParser mockedTpmRegistrationResultParser;

    private ContractAPIHttp createContractClass() throws Exception
    {
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(TEST_HOST_NAME).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();
        return new ContractAPIHttp(mockedProvisioningDeviceClientConfig);
    }

    private void prepareRequestExpectations() throws Exception
    {

    }

    private void prepareRequestVerifications(HttpMethod method, int headerSize) throws Exception
    {
        org.junit.Assert.assertEquals(1, HttpRequestConstruction.constructed().size());
        org.junit.Assert.assertEquals(method, HttpRequestConstructionContexts.get(0).arguments().get(1));
        verify(mockedHttpRequest, times(4 + headerSize)).setHeaderField(nullable(String.class), nullable(String.class));
    }

    //SRS_ContractAPIHttp_25_001: [The constructor shall save the scope id and hostname.]
    @Test
    public void constructorSucceeds() throws Exception
    {
        //arrange
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(TEST_HOST_NAME).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();

        //act
        ContractAPIHttp contractAPIHttp = new ContractAPIHttp(mockedProvisioningDeviceClientConfig);

        //assert
        assertEquals(TEST_SCOPE_ID, TestReflection.getField(contractAPIHttp, "idScope"));
        assertEquals(TEST_HOST_NAME, TestReflection.getField(contractAPIHttp, "hostName"));
    }

    //SRS_ContractAPIHttp_25_002: [The constructor shall throw ProvisioningDeviceClientException if either idScope and hostName are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullScopeID() throws Exception
    {
        //arrange
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getIdScope();

        //act
        ContractAPIHttp contractAPIHttp = new ContractAPIHttp(mockedProvisioningDeviceClientConfig);

        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnEmptyScopeID() throws Exception
    {
        //arrange
        doReturn("").when(mockedProvisioningDeviceClientConfig).getIdScope();

        //act
        ContractAPIHttp contractAPIHttp = new ContractAPIHttp(mockedProvisioningDeviceClientConfig);

        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullHostName() throws Exception
    {
        //arrange
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();

        //act
        ContractAPIHttp contractAPIHttp = new ContractAPIHttp(mockedProvisioningDeviceClientConfig);

        //assert

    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnEmptyHostName() throws Exception
    {
        //arrange
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn("").when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();

        //act
        ContractAPIHttp contractAPIHttp = new ContractAPIHttp(mockedProvisioningDeviceClientConfig);

        //assert
    }

    //SRS_ContractAPIHttp_25_004: [This method shall retrieve the Url by calling 'generateRegisterUrl' on an object for UrlPathBuilder.]
    //SRS_ContractAPIHttp_25_005: [This method shall prepare the PUT request by setting following headers on a HttpRequest 1. User-Agent : User Agent String for the SDK 2. Accept : "application/json" 3. Content-Type: "application/json; charset=utf-8".]
    //SRS_ContractAPIHttp_25_006: [This method shall set the SSLContext for the Http Request.]
    //SRS_ContractAPIHttp_25_008: [If service return a status as 404 then this method shall trigger the callback to the user with the response message.]
    @Test
    public void requestNonceWithDPSTPMSucceeds() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        ProvisioningDeviceClientExceptionManagerStatic.when(() -> ProvisioningDeviceClientExceptionManager.verifyHttpResponse(mockedHttpResponse)).thenAnswer(invocation -> { throw new ProvisioningDeviceHubException("test Exception"); });
        doReturn(401).when(mockedHttpResponse).getStatus();
        doReturn(expectedPayload).when(mockedHttpResponse).getBody();
        doReturn(expectedPayload).when(mockedHttpResponse).getErrorReason();
        TpmRegistrationResultParserStatic.when(() -> TpmRegistrationResultParser.createFromJson(nullable(String.class))).thenReturn(mockedTpmRegistrationResultParser);
        doReturn(encodeBase64String("some auth key".getBytes(StandardCharsets.UTF_8))).when(mockedTpmRegistrationResultParser).getAuthenticationKey();
        doReturn("some json").when(mockedDeviceRegistrationParser).toJson();

        //act
        contractAPIHttp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
        prepareRequestVerifications(HttpMethod.PUT, 0);

        org.junit.Assert.assertEquals(1, UrlPathBuilderConstruction.constructed().size());
        org.junit.Assert.assertEquals(TEST_HOST_NAME, UrlPathBuilderConstructionContexts.get(0).arguments().get(0));
        org.junit.Assert.assertEquals(TEST_SCOPE_ID, UrlPathBuilderConstructionContexts.get(0).arguments().get(1));
        org.junit.Assert.assertEquals(ProvisioningDeviceClientTransportProtocol.HTTPS, UrlPathBuilderConstructionContexts.get(0).arguments().get(2));
        verify(mockedUrlPathBuilder, times(1)).generateRegisterUrl(TEST_REGISTRATION_ID);
        verify(mockedHttpRequest, times(1)).setSSLContext(mockedSslContext);
        verify(mockedResponseCallback, times(1)).run(nullable(ResponseData.class), isNull());
    }

    //SRS_ContractAPIHttp_25_003: [If either registrationId, sslcontext or restResponseCallback is null or if registrationId is empty then this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void requestNonceWithDPSTPMThrowsOnNullRegistrationId() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(null).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        //act
        contractAPIHttp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void requestNonceWithDPSTPMThrowsOnEmptyRegistrationId() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn("").when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        //act
        contractAPIHttp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void requestNonceWithDPSTPMThrowsOnNullEk() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(null).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        //act
        contractAPIHttp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void requestNonceWithDPSTPMThrowsOnNullSRk() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(null).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        //act
        contractAPIHttp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void requestNonceWithDPSTPMThrowsOnNullSSLContext() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(null).when(mockedRequestData).getSslContext();
        //act
        contractAPIHttp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void requestNonceWithDPSTPMThrowsOnNullResponseCallback() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        //act
        contractAPIHttp.requestNonceForTPM(mockedRequestData, null, null);
    }

    //SRS_ContractAPIHttp_25_009: [If service return any other status other than 404 then this method shall throw ProvisioningDeviceTransportException in case of 202 or ProvisioningDeviceHubException on any other status.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void requestNonceWithDPSTPMThrowsHubExceptionWithStatusOtherThan404Throws() throws Exception
    {
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        ProvisioningDeviceClientExceptionManagerStatic.when(() -> ProvisioningDeviceClientExceptionManager.verifyHttpResponse(mockedHttpResponse)).thenAnswer(invocation -> { throw new ProvisioningDeviceHubException("test Exception"); });
        mockChecks.add(() -> verify(mockedHttpResponse, times(1)).getStatus());
        doReturn("some json").when(mockedDeviceRegistrationParser).toJson();

        //act
        try
        {
            contractAPIHttp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);
        }
        finally
        {
            //assert
            verify(mockedResponseCallback, times(0)).run(nullable(ResponseData.class), any());
        }
    }

    //SRS_ContractAPIHttp_25_009: [If service return any other status other than 404 then this method shall throw ProvisioningDeviceTransportException in case of < 300 or ProvisioningDeviceHubException on any other status.]
    @Test (expected = ProvisioningDeviceTransportException.class)
    public void requestNonceWithDPSTPMThrowsHubExceptionWithStatusLessThan300Throws() throws Exception
    {
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        mockChecks.add(() -> ProvisioningDeviceClientExceptionManagerStatic.verify(() -> ProvisioningDeviceClientExceptionManager.verifyHttpResponse(mockedHttpResponse), times(1)));
        doReturn(200).when(mockedHttpResponse).getStatus();
        doReturn("some json").when(mockedDeviceRegistrationParser).toJson();

        //act
        try
        {
            contractAPIHttp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);
        }
        finally
        {
            //assert
            verify(mockedResponseCallback, times(0)).run(nullable(ResponseData.class), any());
        }
    }

    @Test (expected = ProvisioningDeviceTransportException.class)
    public void requestNonceWithDPSTPMThrowsTransportExceptionIfAnyOfTheTransportCallsFails() throws Exception
    {
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doAnswer(invocation -> { throw new IOException("test IOException"); }).when(mockedUrlPathBuilder).generateRegisterUrl(nullable(String.class));
        doAnswer(invocation -> { throw new IOException("test IOException"); }).when(mockedUrlPathBuilder).generateRequestUrl(nullable(String.class), nullable(String.class));

        //act
        try
        {
            contractAPIHttp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);
        }
        finally
        {
            //assert
            verify(mockedResponseCallback, times(0)).run(nullable(ResponseData.class), any());
        }
    }

    //SRS_ContractAPIHttp_25_012: [This method shall retrieve the Url by calling 'generateRegisterUrl' on an object for UrlPathBuilder.]
    //SRS_ContractAPIHttp_25_013: [This method shall prepare the PUT request by setting following headers on a HttpRequest 1. User-Agent : User Agent String for the SDK 2. Accept : "application/json" 3. Content-Type: "application/json; charset=utf-8" 4. Authorization: specified sas token as authorization if a non null value is given.]
    //SRS_ContractAPIHttp_25_014: [This method shall set the SSLContext for the Http Request.]
    //SRS_ContractAPIHttp_25_015: [This method shall send http request and verify the status by calling 'ProvisioningDeviceClientExceptionManager.verifyHttpResponse'.]
    @Test
    public void authenticateWithDPSWithOutAuthSucceeds() throws Exception
    {
        DeviceRegistrationParser mockedDeviceRegistrationParser = mock(DeviceRegistrationParser.class, RETURNS_DEEP_STUBS);
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(null).when(mockedRequestData).getEndorsementKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        doReturn("TEST JSON").when(mockedDeviceRegistrationParser).toJson();
        doReturn("some json").when(mockedDeviceRegistrationParser).toJson();

        //act
        contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

        //assert
        prepareRequestVerifications(HttpMethod.PUT, 0);

        org.junit.Assert.assertEquals(1, UrlPathBuilderConstruction.constructed().size());
        org.junit.Assert.assertEquals(TEST_HOST_NAME, UrlPathBuilderConstructionContexts.get(0).arguments().get(0));
        org.junit.Assert.assertEquals(TEST_SCOPE_ID, UrlPathBuilderConstructionContexts.get(0).arguments().get(1));
        org.junit.Assert.assertEquals(ProvisioningDeviceClientTransportProtocol.HTTPS, UrlPathBuilderConstructionContexts.get(0).arguments().get(2));
        verify(mockedUrlPathBuilder, times(1)).generateRegisterUrl(TEST_REGISTRATION_ID);
        verify(mockedHttpRequest, times(1)).setSSLContext(mockedSslContext);
        verify(mockedResponseCallback, times(1)).run(nullable(ResponseData.class), isNull());
    }

    //SRS_ContractAPIHttp_25_026: [ This method shall build the required Json input using parser. ]
    @Test
    public void authenticateWithDPSForTPMSucceeds() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        doReturn("some json").when(mockedDeviceRegistrationParser).toJson();

        //act
        contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

        //assert
        prepareRequestVerifications(HttpMethod.PUT, 0);

        org.junit.Assert.assertEquals(1, UrlPathBuilderConstruction.constructed().size());
        org.junit.Assert.assertEquals(TEST_HOST_NAME, UrlPathBuilderConstructionContexts.get(0).arguments().get(0));
        org.junit.Assert.assertEquals(TEST_SCOPE_ID, UrlPathBuilderConstructionContexts.get(0).arguments().get(1));
        org.junit.Assert.assertEquals(ProvisioningDeviceClientTransportProtocol.HTTPS, UrlPathBuilderConstructionContexts.get(0).arguments().get(2));
        verify(mockedUrlPathBuilder, times(1)).generateRegisterUrl(TEST_REGISTRATION_ID);
        verify(mockedHttpRequest, times(1)).setSSLContext(mockedSslContext);
        verify(mockedResponseCallback, times(1)).run(nullable(ResponseData.class), isNull());
    }

    @Test (expected = ProvisioningDeviceHubException.class)
    public void authenticateWithDPSThrowsOnSendFailure() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(null).when(mockedRequestData).getEndorsementKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        ProvisioningDeviceClientExceptionManagerStatic.when(() -> ProvisioningDeviceClientExceptionManager.verifyHttpResponse(mockedHttpResponse)).thenAnswer(invocation -> { throw new ProvisioningDeviceHubException("test Exception"); });
        doReturn("some json").when(mockedDeviceRegistrationParser).toJson();

        //act
        contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

        //assert
        prepareRequestVerifications(HttpMethod.PUT, 0);

        org.junit.Assert.assertEquals(1, UrlPathBuilderConstruction.constructed().size());
        org.junit.Assert.assertEquals(TEST_HOST_NAME, UrlPathBuilderConstructionContexts.get(0).arguments().get(0));
        org.junit.Assert.assertEquals(TEST_SCOPE_ID, UrlPathBuilderConstructionContexts.get(0).arguments().get(1));
        org.junit.Assert.assertEquals(ProvisioningDeviceClientTransportProtocol.HTTPS, UrlPathBuilderConstructionContexts.get(0).arguments().get(2));
        verify(mockedUrlPathBuilder, times(1)).generateRegisterUrl(TEST_REGISTRATION_ID);
        verify(mockedHttpRequest, times(1)).setSSLContext(mockedSslContext);
        verify(mockedResponseCallback, times(0)).run(nullable(ResponseData.class), isNull());
    }

    @Test
    public void authenticateWithDPSWithAuthSucceeds() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(TEST_SAS_TOKEN).when(mockedRequestData).getSasToken();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        doReturn(400).when(mockedHttpResponse).getStatus();
        doReturn("some json").when(mockedDeviceRegistrationParser).toJson();

        //act
        contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

        //assert
        prepareRequestVerifications(HttpMethod.PUT, 1);

        org.junit.Assert.assertEquals(1, UrlPathBuilderConstruction.constructed().size());
        org.junit.Assert.assertEquals(TEST_HOST_NAME, UrlPathBuilderConstructionContexts.get(0).arguments().get(0));
        org.junit.Assert.assertEquals(TEST_SCOPE_ID, UrlPathBuilderConstructionContexts.get(0).arguments().get(1));
        org.junit.Assert.assertEquals(ProvisioningDeviceClientTransportProtocol.HTTPS, UrlPathBuilderConstructionContexts.get(0).arguments().get(2));
        verify(mockedUrlPathBuilder, times(1)).generateRegisterUrl(TEST_REGISTRATION_ID);
        verify(mockedHttpRequest, times(1)).setSSLContext(mockedSslContext);
        verify(mockedResponseCallback, times(1)).run(nullable(ResponseData.class), isNull());
    }

    @Test
    public void authenticateWithDPSWithAuthAndRetryAfterSucceeds() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(TEST_EK).when(mockedRequestData).getEndorsementKey();
        doReturn(TEST_SRK).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(TEST_SAS_TOKEN).when(mockedRequestData).getSasToken();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        doReturn(true).when(mockedHttpResponse).isFieldAvailable("retry-after");
        doReturn("3").when(mockedHttpResponse).getHeaderField("retry-after");
        doReturn(400).when(mockedHttpResponse).getStatus();
        doReturn("some json").when(mockedDeviceRegistrationParser).toJson();

        //act
        contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

        //assert
        prepareRequestVerifications(HttpMethod.PUT, 1);

        org.junit.Assert.assertEquals(1, UrlPathBuilderConstruction.constructed().size());
        org.junit.Assert.assertEquals(TEST_HOST_NAME, UrlPathBuilderConstructionContexts.get(0).arguments().get(0));
        org.junit.Assert.assertEquals(TEST_SCOPE_ID, UrlPathBuilderConstructionContexts.get(0).arguments().get(1));
        org.junit.Assert.assertEquals(ProvisioningDeviceClientTransportProtocol.HTTPS, UrlPathBuilderConstructionContexts.get(0).arguments().get(2));
        verify(mockedUrlPathBuilder, times(1)).generateRegisterUrl(TEST_REGISTRATION_ID);
        verify(mockedHttpRequest, times(1)).setSSLContext(mockedSslContext);
        verify(mockedResponseCallback, times(1)).run(nullable(ResponseData.class), isNull());
    }

    //SRS_ContractAPIHttp_25_011: [If either registrationId, sslcontext or restResponseCallback is null or if registrationId is empty then this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithDPSThrowsOnNullRegistrationId() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(null).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        //act
        contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithDPSThrowsOnEmptyRegistrationId() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn("").when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        //act
        contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithDPSThrowsOnNullSSLContext() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(null).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        //act
        contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithDPSThrowsOnNullResponseCallback() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        //act
        contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, null, null);

    }

    @Test (expected = ProvisioningDeviceTransportException.class)
    public void authenticateWithDPSThrowsTransportExceptionIfAnyOfTheTransportCallsFails() throws Exception
    {
        final byte[] expectedPayload = "testByte".getBytes(StandardCharsets.UTF_8);
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        doAnswer(invocation -> { throw new IOException("test IOException"); }).when(mockedUrlPathBuilder).generateRegisterUrl(nullable(String.class));
        doAnswer(invocation -> { throw new IOException("test IOException"); }).when(mockedUrlPathBuilder).generateRequestUrl(nullable(String.class), nullable(String.class));

        //act
        try
        {
            contractAPIHttp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);
        }
        finally
        {
            //assert
            verify(mockedResponseCallback, times(0)).run(nullable(ResponseData.class), any());
        }
    }

    //SRS_ContractAPIHttp_25_019: [This method shall retrieve the Url by calling generateRequestUrl on an object for UrlPathBuilder.]
    //SRS_ContractAPIHttp_25_020: [This method shall prepare the GET request by setting following headers on a HttpRequest 1. User-Agent : User Agent String for the SDK 2. Accept : "application/json" 3. Content-Type: "application/json; charset=utf-8" 4. Authorization: specified sas token as authorization if a non null value is given.]
    //SRS_ContractAPIHttp_25_021: [This method shall set the SSLContext for the Http Request.]
    //SRS_ContractAPIHttp_25_022: [This method shall send http request and verify the status by calling 'ProvisioningDeviceClientExceptionManager.verifyHttpResponse'.]
    //SRS_ContractAPIHttp_25_023: [If service return a status as < 300 then this method shall trigger the callback to the user with the response message.]
    @Test
    public void getRegistrationStatusWithAuthSucceeds() throws Exception
    {
        //arrange
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(TEST_SAS_TOKEN).when(mockedRequestData).getSasToken();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();

        //act
        contractAPIHttp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);

        //assert
        prepareRequestVerifications(HttpMethod.GET, 1);

        org.junit.Assert.assertEquals(1, UrlPathBuilderConstruction.constructed().size());
        org.junit.Assert.assertEquals(TEST_HOST_NAME, UrlPathBuilderConstructionContexts.get(0).arguments().get(0));
        org.junit.Assert.assertEquals(TEST_SCOPE_ID, UrlPathBuilderConstructionContexts.get(0).arguments().get(1));
        org.junit.Assert.assertEquals(ProvisioningDeviceClientTransportProtocol.HTTPS, UrlPathBuilderConstructionContexts.get(0).arguments().get(2));
        verify(mockedUrlPathBuilder, times(1)).generateRequestUrl(TEST_REGISTRATION_ID, TEST_OPERATION_ID);
        verify(mockedHttpRequest, times(1)).setSSLContext(mockedSslContext);
        verify(mockedResponseCallback, times(1)).run(nullable(ResponseData.class), isNull());
    }

    @Test
    public void getRegistrationStatusWithOutAuthSucceeds() throws Exception
    {
        //arrange
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();

        //act
        contractAPIHttp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);

        //assert
        prepareRequestVerifications(HttpMethod.GET, 0);

        org.junit.Assert.assertEquals(1, UrlPathBuilderConstruction.constructed().size());
        org.junit.Assert.assertEquals(TEST_HOST_NAME, UrlPathBuilderConstructionContexts.get(0).arguments().get(0));
        org.junit.Assert.assertEquals(TEST_SCOPE_ID, UrlPathBuilderConstructionContexts.get(0).arguments().get(1));
        org.junit.Assert.assertEquals(ProvisioningDeviceClientTransportProtocol.HTTPS, UrlPathBuilderConstructionContexts.get(0).arguments().get(2));
        verify(mockedUrlPathBuilder, times(1)).generateRequestUrl(TEST_REGISTRATION_ID, TEST_OPERATION_ID);
        verify(mockedHttpRequest, times(1)).setSSLContext(mockedSslContext);
        verify(mockedResponseCallback, times(1)).run(nullable(ResponseData.class), isNull());
    }

    //SRS_ContractAPIHttp_25_024: [If service return any other status other than < 300 then this method shall throw ProvisioningDeviceHubException.]
    @Test (expected = ProvisioningDeviceHubException.class)
    public void getRegistrationStatusThrowsOnFailureStatus() throws Exception
    {
        //arrange
        ContractAPIHttp contractAPIHttp = createContractClass();
        prepareRequestExpectations();
        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        doReturn(mockedHttpResponse).when(mockedHttpRequest).send();
        ProvisioningDeviceClientExceptionManagerStatic.when(() -> ProvisioningDeviceClientExceptionManager.verifyHttpResponse(mockedHttpResponse)).thenAnswer(invocation -> { throw new ProvisioningDeviceHubException("test Exception"); });

        //act
        try
        {
            contractAPIHttp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
        }
        finally
        {
            //assert
            prepareRequestVerifications(HttpMethod.GET, 0);

            org.junit.Assert.assertEquals(1, UrlPathBuilderConstruction.constructed().size());
        org.junit.Assert.assertEquals(TEST_HOST_NAME, UrlPathBuilderConstructionContexts.get(0).arguments().get(0));
        org.junit.Assert.assertEquals(TEST_SCOPE_ID, UrlPathBuilderConstructionContexts.get(0).arguments().get(1));
        org.junit.Assert.assertEquals(ProvisioningDeviceClientTransportProtocol.HTTPS, UrlPathBuilderConstructionContexts.get(0).arguments().get(2));
        verify(mockedUrlPathBuilder, times(1)).generateRequestUrl(TEST_REGISTRATION_ID, TEST_OPERATION_ID);
        verify(mockedHttpRequest, times(1)).setSSLContext(mockedSslContext);
        verify(mockedResponseCallback, times(0)).run(nullable(ResponseData.class), isNull());
        }
    }

    //SRS_ContractAPIHttp_25_018: [If either operationId, registrationId, sslcontext or restResponseCallback is null or if operationId, registrationId is empty then this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnNullOperationId() throws Exception
    {
        //arrange
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(null).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();

        //act
        contractAPIHttp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnEmptyOperationId() throws Exception
    {
        //arrange
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn("").when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();

        //act
        contractAPIHttp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnNullRegistrationId() throws Exception
    {
        //arrange
        ContractAPIHttp contractAPIHttp = createContractClass();

        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(null).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        //act
        contractAPIHttp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);

    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnEmptyRegistrationId() throws Exception
    {
        //arrange
        ContractAPIHttp contractAPIHttp = createContractClass();

        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn("").when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();

        //act
        contractAPIHttp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }


    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnNullSSLContext() throws Exception
    {
        //arrange
        ContractAPIHttp contractAPIHttp = createContractClass();

        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(null).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();
        //act
        contractAPIHttp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnNullResponseCallback() throws Exception
    {
        //arrange
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(null).when(mockedRequestData).getSasToken();

        //act
        contractAPIHttp.getRegistrationStatus(mockedRequestData, null, null);
    }

    @Test (expected = ProvisioningDeviceTransportException.class)
    public void getRegistrationStatusThrowsTransportExceptionIfAnyOfTheTransportCallsFails() throws Exception
    {
        ContractAPIHttp contractAPIHttp = createContractClass();
        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(TEST_SAS_TOKEN).when(mockedRequestData).getSasToken();
        doAnswer(invocation -> { throw new IOException("test IOException"); }).when(mockedUrlPathBuilder).generateRegisterUrl(nullable(String.class));
        doAnswer(invocation -> { throw new IOException("test IOException"); }).when(mockedUrlPathBuilder).generateRequestUrl(nullable(String.class), nullable(String.class));

        //act
        try
        {
            contractAPIHttp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
        }
        finally
        {
            //assert
            verify(mockedResponseCallback, times(0)).run(nullable(ResponseData.class), any());
        }
    }

    @Test (expected = IllegalArgumentException.class)
    public void prepareRequestThrowsOnNullUrl() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "TestBytes".getBytes(StandardCharsets.UTF_8);
        final String expectedUserAgentValue = "TestUserAgent";
        ContractAPIHttp contractAPIHttp = createContractClass();

        //act
        TestReflection.invoke(contractAPIHttp, "prepareRequest", new Class[] {URL.class, HttpMethod.class, byte[].class, Integer.class, Map.class, String.class}, null, HttpMethod.PUT, expectedPayload, 0, null, expectedUserAgentValue);
        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void prepareRequestThrowsOnNullMethod() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "TestBytes".getBytes(StandardCharsets.UTF_8);
        final String expectedUserAgentValue = "TestUserAgent";
        ContractAPIHttp contractAPIHttp = createContractClass();

        //act
        TestReflection.invoke(contractAPIHttp, "prepareRequest", new Class[] {URL.class, HttpMethod.class, byte[].class, Integer.class, Map.class, String.class}, mockedUrl, null, expectedPayload, 0, null, expectedUserAgentValue);
        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void prepareRequestThrowsOnNullPayload() throws Exception
    {
        //arrange
        final byte[] expectedPayload = null;
        final String expectedUserAgentValue = "TestUserAgent";
        ContractAPIHttp contractAPIHttp = createContractClass();

        //act
        TestReflection.invoke(contractAPIHttp, "prepareRequest", new Class[] {URL.class, HttpMethod.class, byte[].class, Integer.class, Map.class, String.class}, mockedUrl, HttpMethod.PUT, expectedPayload, 0, null, expectedUserAgentValue);
        //assert
    }

    @Test (expected = IllegalArgumentException.class)
    public void prepareRequestThrowsOnInvalidTimeout() throws Exception
    {
        //arrange
        final byte[] expectedPayload = "TestBytes".getBytes(StandardCharsets.UTF_8);
        final String expectedUserAgentValue = "TestUserAgent";
        ContractAPIHttp contractAPIHttp = createContractClass();

        //act
        TestReflection.invoke(contractAPIHttp, "prepareRequest", new Class[] {URL.class, HttpMethod.class, byte[].class, Integer.class, Map.class, String.class}, mockedUrl, HttpMethod.PUT, expectedPayload, -2, null, expectedUserAgentValue);
        //assert
    }

    @Test (expected = IOException.class)
    public void sendRequestThrowsOnSendFailure() throws Exception
    {
        ContractAPIHttp contractAPIHttp = createContractClass();
        doAnswer(invocation -> { throw new IOException("Send failure"); }).when(mockedHttpRequest).send();

        //act
        TestReflection.invoke(contractAPIHttp, "sendRequest", mockedHttpRequest);
        //assert
    }
}
