/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.mqtt;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.transport.mqtt.MqttConnection;
import com.microsoft.azure.sdk.iot.provisioning.device.transport.mqtt.MqttMessage;
import com.microsoft.azure.sdk.iot.provisioning.device.transport.mqtt.MqttQos;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.ObjectLock;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.ProvisioningDeviceClientConfig;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.ResponseCallback;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceClientException;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceConnectionException;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.parser.DeviceRegistrationParser;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.RequestData;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.task.ResponseData;
import org.apache.qpid.proton.Proton;
import org.apache.qpid.proton.amqp.messaging.ApplicationProperties;
import org.apache.qpid.proton.message.impl.MessageImpl;
import org.junit.Test;
import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/*
 * Unit tests for ContractAPIMqtt
 * Code coverage : 80% methods, 85% lines
 */
public class ContractAPIMqttTest
{
    private org.mockito.MockedStatic<Proton> ProtonStatic;
    private org.mockito.MockedConstruction<DeviceRegistrationParser> DeviceRegistrationParserConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> DeviceRegistrationParserConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttConnection> MqttConnectionConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> MqttConnectionConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<RequestData> RequestDataConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> RequestDataConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ResponseData> ResponseDataConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ResponseDataConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ObjectLock> ObjectLockConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ObjectLockConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<MqttMessage> MqttMessageConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> MqttMessageConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<ProvisioningDeviceClientConfig> ProvisioningDeviceClientConfigConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> ProvisioningDeviceClientConfigConstructionContexts = new java.util.ArrayList<>();
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedMqttConnection = mock(MqttConnection.class, RETURNS_DEEP_STUBS);
        mockedSslContext = mock(SSLContext.class, RETURNS_DEEP_STUBS);
        mockedRequestData = mock(RequestData.class, RETURNS_DEEP_STUBS);
        mockedResponseCallback = mock(ResponseCallback.class, RETURNS_DEEP_STUBS);
        mockedResponseData = mock(ResponseData.class, RETURNS_DEEP_STUBS);
        mockedMessage = mock(MessageImpl.class, RETURNS_DEEP_STUBS);
        mockedObjectLock = mock(ObjectLock.class, RETURNS_DEEP_STUBS);
        mockedMqttMessage = mock(MqttMessage.class, RETURNS_DEEP_STUBS);
        mockedProvisioningDeviceClientConfig = mock(ProvisioningDeviceClientConfig.class, RETURNS_DEEP_STUBS);
        mockedDeviceRegistrationParser = mock(DeviceRegistrationParser.class, RETURNS_DEEP_STUBS);
        ProtonStatic = mockStatic(Proton.class);
        DeviceRegistrationParserConstruction = mockConstruction(DeviceRegistrationParser.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedDeviceRegistrationParser)), (mock, context) -> DeviceRegistrationParserConstructionContexts.add(context));
        MqttConnectionConstruction = mockConstruction(MqttConnection.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttConnection)), (mock, context) -> MqttConnectionConstructionContexts.add(context));
        RequestDataConstruction = mockConstruction(RequestData.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedRequestData)), (mock, context) -> RequestDataConstructionContexts.add(context));
        ResponseDataConstruction = mockConstruction(ResponseData.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedResponseData)), (mock, context) -> ResponseDataConstructionContexts.add(context));
        ObjectLockConstruction = mockConstruction(ObjectLock.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedObjectLock)), (mock, context) -> ObjectLockConstructionContexts.add(context));
        MqttMessageConstruction = mockConstruction(MqttMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedMqttMessage)), (mock, context) -> MqttMessageConstructionContexts.add(context));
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
            if (MqttMessageConstruction != null) MqttMessageConstruction.close();
            if (ObjectLockConstruction != null) ObjectLockConstruction.close();
            if (ResponseDataConstruction != null) ResponseDataConstruction.close();
            if (RequestDataConstruction != null) RequestDataConstruction.close();
            if (MqttConnectionConstruction != null) MqttConnectionConstruction.close();
            if (DeviceRegistrationParserConstruction != null) DeviceRegistrationParserConstruction.close();
            if (ProtonStatic != null) ProtonStatic.close();
        }
    }

    private static final String TEST_SCOPE_ID = "testScopeID";
    private static final String TEST_HOST_NAME = "testHostName";
    private static final String TEST_REGISTRATION_ID = "testRegistrationId";
    private static final String TEST_OPERATION_ID = "testOperationId";
    private static final String TEST_PAYLOAD = "{\"a\":\"b\"}";

    MqttConnection mockedMqttConnection;

    SSLContext mockedSslContext;

    RequestData mockedRequestData;

    ResponseCallback mockedResponseCallback;

    ResponseData mockedResponseData;

    MessageImpl mockedMessage;

    ObjectLock mockedObjectLock;

    Map<String, Object> mockedHashMap = new HashMap<>();

    MqttMessage mockedMqttMessage;

    ProvisioningDeviceClientConfig mockedProvisioningDeviceClientConfig;

    DeviceRegistrationParser mockedDeviceRegistrationParser;

    byte[] mockedByteArray = new byte[10];

    private ContractAPIMqtt createContractClass() throws Exception
    {
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(TEST_HOST_NAME).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();
        return new ContractAPIMqtt(mockedProvisioningDeviceClientConfig);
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

    private void openContractAPI(ContractAPIMqtt ContractAPIMqtt) throws Exception
    {
        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();

        ContractAPIMqtt.open(mockedRequestData);
    }

    // SRS_ContractAPIMqtt_07_001: [The constructor shall save the scope id and hostname.]
    @Test
    public void constructorSucceeds() throws Exception
    {
        //arrange
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(TEST_HOST_NAME).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();

        //act
        ContractAPIMqtt contractAPIMqtt = new ContractAPIMqtt(mockedProvisioningDeviceClientConfig);

        //assert
    }

    // SRS_ContractAPIMqtt_07_002: [The constructor shall throw ProvisioningDeviceClientException if either scopeId and hostName are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullScopeId() throws Exception
    {
        //arrange
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getIdScope();

        //act
        ContractAPIMqtt contractAPIMqtt = new ContractAPIMqtt(mockedProvisioningDeviceClientConfig);

        //assert
    }

    // SRS_ContractAPIMqtt_07_002: [The constructor shall throw ProvisioningDeviceClientException if either scopeId and hostName are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullHostName() throws Exception
    {
        //arrange
        doReturn(TEST_SCOPE_ID).when(mockedProvisioningDeviceClientConfig).getIdScope();
        doReturn(null).when(mockedProvisioningDeviceClientConfig).getProvisioningServiceGlobalEndpoint();

        //act
        ContractAPIMqtt contractAPIMqtt = new ContractAPIMqtt(mockedProvisioningDeviceClientConfig);

        //assert
    }

    @Test
    public void openSucceeds() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();

        //act
        contractAPIMqtt.open(mockedRequestData);

        //assert
        verify(mockedRequestData, atLeastOnce()).getRegistrationId();
        verify(mockedRequestData, atLeastOnce()).getSslContext();
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void openThrowsOnNullRequestData() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        //act
        contractAPIMqtt.open(null);

        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void openThrowsOnNullRegistrationId() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(null).when(mockedRequestData).getRegistrationId();

        //act
        contractAPIMqtt.open(mockedRequestData);

        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void openThrowsOnNullSSLContext() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(null).when(mockedRequestData).getSslContext();

        //act
        contractAPIMqtt.open(mockedRequestData);

        //assert
    }

    // SRS_ContractAPIMqtt_07_022: [If the amqpConnection is NULL or Is not open this method will do nothing.]
    @Test
    public void closeAmqpConnectionNullSucceeds() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        //act
        contractAPIMqtt.close();

        //assert

    }

    // SRS_ContractAPIMqtt_07_022: [If the amqpConnection is NULL or Is not open this method will do nothing.]
    @Test
    public void closeNotOpenSucceeds() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        contractAPIMqtt.open(mockedRequestData);
        doReturn(false).when(mockedMqttConnection).isMqttConnected();

        //act
        contractAPIMqtt.close();

        //assert

    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void closeThrowOnDisconnect() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(true).when(mockedRequestData).isX509();
        contractAPIMqtt.open(mockedRequestData);
        doAnswer(invocation -> { throw new IOException(); }).when(mockedMqttConnection).isMqttConnected();

        //act
        contractAPIMqtt.close();

        //assert
    }

    // SRS_ContractAPIMqtt_07_023: [This method will close the amqpConnection connection.]
    @Test
    public void closeSucceeds() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn(true).when(mockedRequestData).isX509();
        doReturn(true).when(mockedMqttConnection).isMqttConnected();
        contractAPIMqtt.open(mockedRequestData);

        //act
        contractAPIMqtt.close();

        //assert
        verify(mockedMqttConnection, atLeastOnce()).disconnect();
    }

    //SRS_ContractAPIMqtt_07_003: [If responseCallback is null, this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithProvisioningServiceThrowsOnResponseNull() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        //act
        contractAPIMqtt.authenticateWithProvisioningService(mockedRequestData, null, null);
    }

    // SRS_ContractAPIMqtt_07_004: [If amqpConnection is null or not connected, this method shall throw ProvisioningDeviceConnectionException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void authenticateWithProvisioningServiceThrowsOnNotConnected() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        //act
        contractAPIMqtt.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);
    }

    // SRS_ContractAPIMqtt_07_005: [This method shall send an AMQP message with the property of iotdps-register.]
    // SRS_ContractAPIMqtt_07_006: [This method shall wait MAX_WAIT_TO_SEND_MSG for a reply from the service.]
    @Test
    public void authenticateWithProvisioningServiceWithX509Succeeds() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(true).when(mockedRequestData).isX509();
        doReturn(true).when(mockedMqttConnection).isMqttConnected();
        doReturn("{ \"registration\":\"" + TEST_REGISTRATION_ID + "\" }").when(mockedDeviceRegistrationParser).toJson();
        mockChecks.add(() -> verify(mockedMqttConnection, times(1)).publishMessage(nullable(String.class), nullable(MqttQos.class), nullable(byte[].class)));
        openContractAPI(contractAPIMqtt);
        contractAPIMqtt.messageReceived(mockedMqttMessage);

        //act
        contractAPIMqtt.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

        //assert
        verify(mockedMqttConnection, times(1)).publishMessage(nullable(String.class), nullable(MqttQos.class), nullable(byte[].class));
    }

    @Test
    public void authenticateWithProvisioningServiceWithRetryAfterSucceeds() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn("mqtt/topic/value&retry-after=5;more-values=value").when(mockedMqttMessage).getTopic();
        openContractAPI(contractAPIMqtt);

        //act
        contractAPIMqtt.messageReceived(mockedMqttMessage);

        //assert
        assertEquals(5000, contractAPIMqtt.getRetryValue());
    }

    @Test
    public void authenticateWithProvisioningServiceWithPayloadSucceeds() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(true).when(mockedRequestData).isX509();
        doReturn(true).when(mockedMqttConnection).isMqttConnected();
        doReturn(TEST_PAYLOAD).when(mockedRequestData).getPayload();
        doReturn("{ \"registration\":\"" + TEST_REGISTRATION_ID + "\", \"payload\": \"{\"a\":\"b\"}\" }").when(mockedDeviceRegistrationParser).toJson();
        mockChecks.add(() -> verify(mockedMqttConnection, times(1)).publishMessage(nullable(String.class), nullable(MqttQos.class), nullable(byte[].class)));
        openContractAPI(contractAPIMqtt);
        contractAPIMqtt.messageReceived(mockedMqttMessage);

        //act
        contractAPIMqtt.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

        //assert
        verify(mockedMqttConnection, times(1)).publishMessage(nullable(String.class), nullable(MqttQos.class), nullable(byte[].class));
    }

    //SRS_ContractAPIAmqp_34_021: [If the requestData is not x509, but the provided requestData does not contain a sas token, this function shall
    // throw a ProvisioningDeviceConnectionException.]
    @Test
    public void authenticateWithProvisioningServiceThrowsIfNotX509AndNoSasToken() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(true).when(mockedMqttConnection).isMqttConnected();
        doReturn(true).when(mockedMqttConnection).isMqttConnected();
        mockChecks.add(() -> verify(mockedObjectLock, never()).waitLock(anyLong()));
        doReturn(false).when(mockedRequestData).isX509();
        doReturn("").when(mockedRequestData).getSasToken();

        openContractAPI(contractAPIMqtt);
        contractAPIMqtt.messageReceived(mockedMqttMessage);

        //act
        org.junit.Assert.assertThrows(ProvisioningDeviceConnectionException.class,
            () -> contractAPIMqtt.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null));

        //assert
        verify(mockedMqttConnection, never()).publishMessage(nullable(String.class), nullable(MqttQos.class), nullable(byte[].class));
    }

    //SRS_ContractAPIAmqp_34_020: [If the requestData is not x509, this function shall assume SymmetricKey authentication, and shall open the connection with
    // the provided request data containing a sas token.]
    @Test
    public void authenticateWithProvisioningServiceSuccessWithSymmetricKey() throws Exception
    {
        //arrange
        final String expectedSasToken = "asdf";
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(true).when(mockedRequestData).isX509();
        doReturn(true).when(mockedMqttConnection).isMqttConnected();
        doReturn(expectedSasToken).when(mockedRequestData).getSasToken();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();
        doReturn("{ \"registration\":\"" + TEST_REGISTRATION_ID + "\" }").when(mockedDeviceRegistrationParser).toJson();
        mockChecks.add(() -> verify(mockedMqttConnection, times(1)).publishMessage(nullable(String.class), nullable(MqttQos.class), nullable(byte[].class)));

        openContractAPI(contractAPIMqtt);
        contractAPIMqtt.messageReceived(mockedMqttMessage);

        //act
        contractAPIMqtt.authenticateWithProvisioningService(mockedRequestData, mockedResponseCallback, null);

        //assert
        verify(mockedMqttConnection, atLeastOnce()).connect();
        verify(mockedMqttConnection, atLeastOnce()).subscribe(nullable(String.class), eq(MqttQos.DELIVER_AT_LEAST_ONCE));
        verify(mockedMqttConnection, times(1)).publishMessage(nullable(String.class), nullable(MqttQos.class), nullable(byte[].class));
    }

    // SRS_ContractAPIMqtt_07_009: [If requestData is null this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnRequestNull() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        //act
        contractAPIMqtt.getRegistrationStatus(null, mockedResponseCallback, null);
    }

    // SRS_ContractAPIMqtt_07_010: [If requestData.getOperationId() is null or empty, this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnOperationIdNull() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(null).when(mockedRequestData).getOperationId();

        //act
        contractAPIMqtt.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    // SRS_ContractAPIMqtt_07_010: [If requestData.getOperationId() is null or empty, this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnOperationIdEmpty() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn("").when(mockedRequestData).getOperationId();

        //act
        contractAPIMqtt.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    // SRS_ContractAPIMqtt_07_010: [If responseCallback is null, this method shall throw ProvisioningDeviceClientException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnResponseNull() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();

        //act
        contractAPIMqtt.getRegistrationStatus(mockedRequestData, null, null);
    }

    // SRS_ContractAPIMqtt_07_012: [If amqpConnection is null or not connected, this method shall throw ProvisioningDeviceConnectionException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnMqttNull() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();

        //act
        contractAPIMqtt.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    // SRS_ContractAPIMqtt_07_012: [If amqpConnection is null or not connected, this method shall throw ProvisioningDeviceConnectionException.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void getRegistrationStatusThrowsOnNotConnected() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(TEST_OPERATION_ID).when(mockedRequestData).getOperationId();
        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();

        contractAPIMqtt.open(mockedRequestData);
        doReturn(false).when(mockedMqttConnection).isMqttConnected();

        //act
        contractAPIMqtt.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);
    }

    // SRS_ContractAPIMqtt_07_013: [This method shall send an AMQP message with the property of iotdps-get-operationstatus and the OperationId.]
    // SRS_ContractAPIMqtt_07_014: [This method shall wait MAX_WAIT_TO_SEND_MSG for a reply from the service.]
    // SRS_ContractAPIMqtt_07_015: [If the service fails to reply in the alloted time this method shall throw ProvisioningDeviceClientException.]
    // SRS_ContractAPIMqtt_07_016: [This method shall responds to the responseCallback with amqp response data and the status DPS_REGISTRATION_RECEIVED.]
    @Test
    public void getRegistrationStatusSuccess() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(true).when(mockedMqttConnection).isMqttConnected();
        doReturn(true).when(mockedMqttConnection).isMqttConnected();
        mockChecks.add(() -> verify(mockedMqttConnection, times(1)).publishMessage(nullable(String.class), nullable(MqttQos.class), isNull()));
        mockChecks.add(() -> verify(mockedObjectLock, times(1)).waitLock(anyLong()));
        doReturn(true).when(mockedRequestData).isX509();

        openContractAPI(contractAPIMqtt);

        contractAPIMqtt.messageReceived(mockedMqttMessage);

        //act
        contractAPIMqtt.getRegistrationStatus(mockedRequestData, mockedResponseCallback, null);

        //assert
        verify(mockedMqttConnection, times(1)).publishMessage(nullable(String.class), nullable(MqttQos.class), isNull());
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowProvisioningDeviceClientException() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedByteArray).when(mockedRequestData).getEndorsementKey();
        doReturn(mockedByteArray).when(mockedRequestData).getStorageRootKey();
        doReturn(mockedSslContext).when(mockedRequestData).getSslContext();

        //act
        contractAPIMqtt.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowResponseCallbackNull() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();
        openContractAPI(contractAPIMqtt);

        //act
        contractAPIMqtt.requestNonceForTPM(mockedRequestData, null, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowSslContextNull() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedByteArray).when(mockedRequestData).getEndorsementKey();
        doReturn(mockedByteArray).when(mockedRequestData).getStorageRootKey();
        doReturn(null).when(mockedRequestData).getSslContext();

        //act
        contractAPIMqtt.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowStorageRootKeyNull() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(mockedByteArray).when(mockedRequestData).getEndorsementKey();
        doReturn(null).when(mockedRequestData).getStorageRootKey();

        //act
        contractAPIMqtt.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowEndorsementKeyNull() throws Exception
    {
        //arrange
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(TEST_REGISTRATION_ID).when(mockedRequestData).getRegistrationId();
        doReturn(null).when(mockedRequestData).getEndorsementKey();

        //act
        contractAPIMqtt.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowRegistrationIdNull() throws Exception
    {
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn(null).when(mockedRequestData).getRegistrationId();

        //act
        contractAPIMqtt.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowRegistrationIdEmpty() throws Exception
    {
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        doReturn("").when(mockedRequestData).getRegistrationId();

        //act
        contractAPIMqtt.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMThrowRequestDataNull() throws Exception
    {
        ContractAPIMqtt ContractAPIMqtt = createContractClass();

        //act
        ContractAPIMqtt.requestNonceForTPM(null, mockedResponseCallback, null);

        //assert
    }

    @Test  (expected = ProvisioningDeviceClientException.class)
    public void requestNonceForTPMSuccess() throws Exception
    {
        ContractAPIMqtt contractAPIMqtt = createContractClass();

        //act
        contractAPIMqtt.requestNonceForTPM(mockedRequestData, mockedResponseCallback, null);

        //assert
    }
}
