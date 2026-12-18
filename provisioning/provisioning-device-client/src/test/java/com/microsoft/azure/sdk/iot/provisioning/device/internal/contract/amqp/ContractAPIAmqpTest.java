/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp.AmqpDeviceOperations;
import com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp.SaslHandler;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.ProvisioningDeviceClientConfig;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.ResponseCallback;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceClientException;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceConnectionException;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.DeviceRegistrationParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.RequestData;
import org.apache.qpid.proton.Proton;
import org.apache.qpid.proton.amqp.messaging.ApplicationProperties;
import org.apache.qpid.proton.message.impl.MessageImpl;
import org.junit.Test;
import javax.net.ssl.SSLContext;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/*
 * Unit tests for ContractAPIAmqp
 * Code coverage : 50% methods, 28% lines
 */
public class ContractAPIAmqpTest
{
    private org.mockito.MockedStatic<Proton> ProtonStatic;
    private org.mockito.MockedConstruction<DeviceRegistrationParser> DeviceRegistrationParserConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> DeviceRegistrationParserConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<AmqpsProvisioningSymmetricKeySaslHandler> AmqpsProvisioningSymmetricKeySaslHandlerConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> AmqpsProvisioningSymmetricKeySaslHandlerConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ProvisioningAmqpOperations> ProvisioningAmqpOperationsConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProvisioningAmqpOperationsConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<RequestData> RequestDataConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> RequestDataConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ProvisioningDeviceClientConfig> ProvisioningDeviceClientConfigConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProvisioningDeviceClientConfigConstructionContexts = new java.util.ArrayList<>();
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedAmqpProvOperations = mock(AmqpDeviceOperations.class, RETURNS_DEEP_STUBS);
        mockedProvisionAmqpConnection = mock(ProvisioningAmqpOperations.class, RETURNS_DEEP_STUBS);
        mockedSslContext = mock(SSLContext.class, RETURNS_DEEP_STUBS);
        mockedRequestData = mock(RequestData.class, RETURNS_DEEP_STUBS);
        mockedResponseCallback = mock(ResponseCallback.class, RETURNS_DEEP_STUBS);
        mockedMessage = mock(MessageImpl.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientConfig = mock(ProvisioningDeviceClientConfig.class, RETURNS_DEEP_STUBS);
        mockedAmqpsProvisioningSymmetricKeySaslHandler = mock(AmqpsProvisioningSymmetricKeySaslHandler.class, RETURNS_DEEP_STUBS);
        mockedDeviceRegistrationParser = mock(DeviceRegistrationParser.class, RETURNS_DEEP_STUBS);
        ProtonStatic = mockStatic(Proton.class);
        DeviceRegistrationParserConstruction = mockConstruction(DeviceRegistrationParser.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedDeviceRegistrationParser)), (mock, context) -> DeviceRegistrationParserConstructionContexts.add(context));
        AmqpsProvisioningSymmetricKeySaslHandlerConstruction = mockConstruction(AmqpsProvisioningSymmetricKeySaslHandler.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedAmqpsProvisioningSymmetricKeySaslHandler)), (mock, context) -> AmqpsProvisioningSymmetricKeySaslHandlerConstructionContexts.add(context));
        ProvisioningAmqpOperationsConstruction = mockConstruction(ProvisioningAmqpOperations.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedProvisionAmqpConnection)), (mock, context) -> ProvisioningAmqpOperationsConstructionContexts.add(context));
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
            if (ProvisioningAmqpOperationsConstruction != null) ProvisioningAmqpOperationsConstruction.close();
            if (AmqpsProvisioningSymmetricKeySaslHandlerConstruction != null) AmqpsProvisioningSymmetricKeySaslHandlerConstruction.close();
            if (DeviceRegistrationParserConstruction != null) DeviceRegistrationParserConstruction.close();
            if (ProtonStatic != null) ProtonStatic.close();
        }
    }

    private static final String TEST_SCOPE_ID = "testScopeID";
    private static final String TEST_HOST_NAME = "testHostName";
    private static final String TEST_REGISTRATION_ID = "testRegistrationId";
    private static final String TEST_OPERATION_ID = "testOperationId";
    private static final String TEST_SAS_TOKEN = "testSasToken";
    private static final String TEST_PAYLOAD = "testPayload";
    private static final byte[] TEST_EK = "testEK".getBytes(StandardCharsets.UTF_8);
    private static final byte[] TEST_SRK = "testSRK".getBytes(StandardCharsets.UTF_8);

    AmqpDeviceOperations mockedAmqpProvOperations;

    ProvisioningAmqpOperations mockedProvisionAmqpConnection;

    SSLContext mockedSslContext;

    RequestData mockedRequestData;

    ResponseCallback mockedResponseCallback;

    MessageImpl mockedMessage;

    Map<String, Object> mockedHashMap = new HashMap<>();

    ProvisioningDeviceClientConfig mockedProvisioningDeviceClientConfig;

    byte[] mockedByteArray = new byte[10];

    AmqpsProvisioningSymmetricKeySaslHandler mockedAmqpsProvisioningSymmetricKeySaslHandler;

    DeviceRegistrationParser mockedDeviceRegistrationParser;

    private ContractAPIAmqp createContractClass() throws Exception
    {
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(TEST_HOST_NAME).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();
        return new ContractAPIAmqp(mockedProvisioningDeviceClientConfig);
    }

    private void prepareSendMessage(String operationId) throws Exception
    {
        ProtonStatic.when(() -> Proton.message()).thenReturn(mockedMessage);
        mockChecks.add(() -> {
            org.mockito.ArgumentCaptor<ApplicationProperties> properties =
                    org.mockito.ArgumentCaptor.forClass(ApplicationProperties.class);
            verify(mockedMessage).setApplicationProperties(properties.capture());
            org.junit.Assert.assertEquals(operationId == null ? 1 : 2, properties.getValue().getValue().size());
        });
    }

    private void openContractAPI(ContractAPIAmqp contractAPIAmqp) throws Exception
    {
        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();

        contractAPIAmqp.open(mockedRequestData);
    }

    // SRS_ContractAPIAmqp_07_001: [The constructor shall save the scope id and hostname.]
    @Test
    public void constructorSucceeds() throws Exception
    {
        //arrange
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(TEST_HOST_NAME).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();

        //act
        ContractAPIAmqp contractAPIAmqp = new ContractAPIAmqp(mockedProvisioningDeviceClientConfig);
    }

    // SRS_ContractAPIAmqp_07_002: [The constructor shall throw ProvisioningDeviceClientException if either idScope and hostName are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullProvisioningDeviceClientConfig() throws Exception
    {
        //arrange

        //act
        ContractAPIAmqp contractAPIAmqp = new ContractAPIAmqp(null);

        //assert
    }

    // SRS_ContractAPIAmqp_07_002: [The constructor shall throw ProvisioningDeviceClientException if either idScope and hostName are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullScopeId() throws Exception
    {
        //arrange
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getIdScope();

        //act
        ContractAPIAmqp contractAPIAmqp = new ContractAPIAmqp(mockedProvisioningDeviceClientConfig);

        //assert
    }

    // SRS_ContractAPIAmqp_07_002: [The constructor shall throw ProvisioningDeviceClientException if either idScope and hostName are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullHostName() throws Exception
    {
        //arrange
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();

        //act
        ContractAPIAmqp contractAPIAmqp = new ContractAPIAmqp(mockedProvisioningDeviceClientConfig);

        //assert
    }

    @Test
    public void openSucceeds() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(true).when(mockedRequestData).isX509();
        mockChecks.add(() -> verify(mockedProvisionAmqpConnection, times(1)).open(nullable(String.class), eq(mockedSslContext), isNull(), eq(false)));

        //act
        contractAPIAmqp.open(mockedRequestData);

        //assert
    }

    // SRS_ContractAPIAmqp_07_022: [If the amqpConnection is NULL or Is not open this method will do nothing.]
    @Test
    public void closeAmqpConnectionNullSucceeds() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        //act
        contractAPIAmqp.close();

        //assert
        verify(mockedProvisionAmqpConnection, atLeastOnce()).close();
    }

    // SRS_ContractAPIAmqp_07_022: [If the amqpConnection is NULL or Is not open this method will do nothing.]
    @Test
    public void closeNotOpenSucceeds() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        contractAPIAmqp.open(mockedRequestData);
        doReturn(false).when(mockedProvisionAmqpConnection).isAmqpConnected();

        //act
        contractAPIAmqp.close();

        //assert

    }

    // SRS_ContractAPIAmqp_07_023: [This method will close the amqpConnection connection.]
    @Test
    public void closeSucceeds() throws Exception
    {
        //arrange
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(TEST_HOST_NAME).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();

        ContractAPIAmqp contractAPIAmqp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        contractAPIAmqp.open(mockedRequestData);
        doReturn(true).when(mockedProvisionAmqpConnection).isAmqpConnected();

        //act
        contractAPIAmqp.close();

        //assert
        verify(mockedProvisionAmqpConnection, atLeastOnce()).close();
    }

    //SRS_ContractAPIAmqp_07_003: [If responseCallback is null, this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithProvisioningServiceThrowsOnResponseNull() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        //act
        contractAPIAmqp.authenticateWithProvisioningService(mockedRequestData, null, null);
    }

    // SRS_ContractAPIAmqp_07_005: [This method shall send an AMQP message with the property of iotdps-register.]
    // SRS_ContractAPIAmqp_07_006: [This method shall wait MAX_WAIT_TO_SEND_MSG for a reply from the service.]
    @Test
    public void authenticateWithProvisioningServiceX509Succeeds() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(true).when(mockedRequestData).isX509();
        doReturn(TEST_PAYLOAD).when(mockedRequestData).getPayload();
        doReturn("{ \"registration\":\"" + TEST_REGISTRATION_ID + "\" }").when(mockedDeviceRegistrationParser).toJson();

        //act
        contractAPIAmqp.authenticateWithProvisioningService(mockedRequestData,  mockedResponseCallback, null);

        //assert
        verify(mockedProvisionAmqpConnection, times(1)).sendRegisterMessage(nullable(ResponseCallback.class), any(), nullable(byte[].class));
    }

    //Tests_SRS_ContractAPIAmqp_34_020: [If the request is not x509, but the sasl handler is null, this function shall assume SymmetricKey authentication
    // and it shall open the connection with the request's sas token.]
    @Test
    public void authenticateWithProvisioningServiceSucceedsSymmetricKey() throws Exception
    {
        //arrange
        final String expectedSasToken = "asdf";
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(false).when(mockedRequestData).isX509();
        doReturn(expectedSasToken).when(mockedRequestData).getSasToken();

        contractAPIAmqp.open(mockedRequestData);
        doReturn(TEST_PAYLOAD).when(mockedRequestData).getPayload();
        doReturn("{ \"registration\":\"" + TEST_REGISTRATION_ID + "\" }").when(mockedDeviceRegistrationParser).toJson();

        //act
        contractAPIAmqp.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

        //assert
        verify(mockedProvisionAmqpConnection, times(1)).open(eq(TEST_REGISTRATION_ID), eq(mockedSslContext), same(AmqpsProvisioningSymmetricKeySaslHandlerConstruction.constructed().get(0)), anyBoolean());
        verify(mockedProvisionAmqpConnection, times(1)).sendRegisterMessage(nullable(ResponseCallback.class), any(), nullable(byte[].class));
    }

    // SRS_ContractAPIAmqp_07_009: [If requestData is null this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnRequestNull() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        //act
        contractAPIAmqp.getRegistrationStatus(null, mockedResponseCallback, null);
    }

    // SRS_ContractAPIAmqp_07_010: [If requestData.getOperationId() is null or empty, this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnOperationIdNull() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(null).when(mockedRequestData).getOperationId();

        //act
        contractAPIAmqp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    // SRS_ContractAPIAmqp_07_010: [If requestData.getOperationId() is null or empty, this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnOperationIdEmpty() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn("").when(mockedRequestData).getOperationId();

        //act
        contractAPIAmqp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    // SRS_ContractAPIAmqp_07_010: [If responseCallback is null, this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnResponseNull() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();

        //act
        contractAPIAmqp.getRegistrationStatus(mockedRequestData, null, null);
    }

    // SRS_ContractAPIAmqp_07_012: [If amqpConnection is null or not connected, this method shall throw ProvisioningDeviceConnectionException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnAmqpNull() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();

        //act
        contractAPIAmqp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    // SRS_ContractAPIAmqp_07_012: [If amqpConnection is null or not connected, this method shall throw ProvisioningDeviceConnectionException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnNotConnected() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();

        contractAPIAmqp.open(mockedRequestData);
        doReturn(false).when(mockedProvisionAmqpConnection).isAmqpConnected();

        //act
        contractAPIAmqp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    // SRS_ContractAPIAmqp_07_013: [This method shall send an AMQP message with the property of iotdps-get-operationstatus and the OperationId.]
    // SRS_ContractAPIAmqp_07_014: [This method shall wait MAX_WAIT_TO_SEND_MSG for a reply from the service.]
    // SRS_ContractAPIAmqp_07_015: [If the service fails to reply in the alloted time this method shall throw ProvisioningDeviceClientException.]
    // SRS_ContractAPIAmqp_07_016: [This method shall responds to the responseCallback with amqp response data and the status DPS_REGISTRATION_RECEIVED.]
    @Test
    public void getRegistrationStatusSuccess() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        openContractAPI(contractAPIAmqp);

        doReturn(true).when(mockedProvisionAmqpConnection).isAmqpConnected();

        //act
        contractAPIAmqp.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);

        //assert
        verify(mockedProvisionAmqpConnection, times(1)).sendStatusMessage(nullable(String.class), nullable(ResponseCallback.class), nullable(Object.class));
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowResponseCallbackNull() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();
        openContractAPI(contractAPIAmqp);

        //act
        contractAPIAmqp.requestNonceForTPM(mockedRequestData, null, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowSslContextNull() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedByteArray).when(mockedRequestData).getEndorsementKey();
        doReturn(mockedByteArray).when(mockedRequestData).getStorageRootKey();
        doReturn(null).when(mockedRequestData).getSslContext();

        //act
        contractAPIAmqp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowStorageRootKeyNull() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedByteArray).when(mockedRequestData).getEndorsementKey();
        doReturn(null).when(mockedRequestData).getStorageRootKey();

        //act
        contractAPIAmqp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowEndorsementKeyNull() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(null).when(mockedRequestData).getEndorsementKey();

        //act
        contractAPIAmqp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowRegistrationIdNull() throws Exception
    {
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn(null).when(mockedRequestData).getRegistrationId();

        //act
        contractAPIAmqp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowRegistrationIdEmpty() throws Exception
    {
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        doReturn("").when(mockedRequestData).getRegistrationId();

        //act
        contractAPIAmqp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowRequestDataNull() throws Exception
    {
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        //act
        contractAPIAmqp.requestNonceForTPM(null, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMSuccess() throws Exception
    {
        ContractAPIAmqp contractAPIAmqp = createContractClass();

        //act
        contractAPIAmqp.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    //Tests_SRS_ContractAPIAmqp_34_014: [If the requestData is using X509, this function shall open the underlying provisioningAmqpOperations object with the provided registrationId and sslContext.]
    @Test
    public void openDoesNothingIfUsingTPM() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();
        doReturn(false).when(mockedRequestData).isX509();

        //act
        contractAPIAmqp.open(mockedRequestData);

        //assert
        verify(mockedProvisionAmqpConnection, times(0)).open(nullable(String.class), nullable(SSLContext.class), nullable(SaslHandler.class), anyBoolean());
    }

    //Test_SRS_ContractAPIAmqp_34_006: [If requestData is null, this function shall throw a ProvisioningDeviceConnectionException.]
    @Test (expected = ProvisioningDeviceConnectionException.class)
    public void openThrowsForNullRequestData() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();

         //act
        contractAPIAmqp.open(null);
    }

    //Tests_SRS_ContractAPIAmqp_34_007: [If requestData contains a null or empty registrationId, this function shall throw a ProvisioningDeviceConnectionException.]
    @Test (expected = ProvisioningDeviceConnectionException.class)
    public void openThrowsForNullRegistrationId() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();
        doReturn(true).when(mockedRequestData).isX509();
        doReturn(null).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();

        //act
        contractAPIAmqp.open(mockedRequestData);
    }

    //Codes_SRS_ContractAPIAmqp_34_008: [If requestData contains a null SSLContext, this function shall throw a ProvisioningDeviceConnectionException.]
    @Test (expected = ProvisioningDeviceConnectionException.class)
    public void openThrowsForNullSSLContext() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();
        doReturn(true).when(mockedRequestData).isX509();
        doReturn(null).when(mockedRequestData).getSslContext();
        doReturn("some registration id").when(mockedRequestData).getRegistrationId();

        //act
        contractAPIAmqp.open(mockedRequestData);
    }

    //Tests_SRS_ContractAPIAmqp_34_014: [If the requestData is using X509, this function shall open the underlying provisioningAmqpOperations object with the provided registrationId and sslContext.]
    @Test
    public void openCallsOpenOnProvisioningAmqpOperations() throws Exception
    {
        //arrange
        ContractAPIAmqp contractAPIAmqp = createContractClass();
        final String registrationId = "some registrationId";
        doReturn(true).when(mockedRequestData).isX509();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(registrationId).when(mockedRequestData).getRegistrationId();

        //act
        contractAPIAmqp.open(mockedRequestData);

        //assert
        verify(mockedProvisionAmqpConnection, times(1)).open(registrationId, mockedSslContext, null, false);
    }
}
