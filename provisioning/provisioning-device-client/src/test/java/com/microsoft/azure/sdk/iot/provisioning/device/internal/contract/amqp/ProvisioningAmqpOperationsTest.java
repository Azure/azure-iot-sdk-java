/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp.AmqpListener;
import com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp.AmqpMessage;
import com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp.AmqpsConnection;
import com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp.SaslHandler;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.ObjectLock;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.contract.ResponseCallback;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceClientException;
import com.microsoft.azure.sdk.iot.provisioning.device.internal.exceptions.ProvisioningDeviceConnectionException;
import org.apache.qpid.proton.amqp.Binary;
import org.junit.Test;
import javax.net.ssl.SSLContext;
import java.io.IOException;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;

/*
 * Unit tests for ContractAPIHttp
 * Code coverage : 100% methods, 91% lines
 */
public class ProvisioningAmqpOperationsTest
{
    private org.mockito.MockedConstruction<ObjectLock> objectLockConstruction;
    private org.mockito.MockedConstruction<LinkedBlockingQueue> queueConstruction;
    private org.mockito.MockedConstruction<AmqpMessage> AmqpMessageConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> AmqpMessageConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<AmqpsConnection> AmqpsConnectionConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> AmqpsConnectionConstructionContexts = new java.util.ArrayList<>();
    private org.mockito.MockedConstruction<Binary> BinaryConstruction;
    private final java.util.List<org.mockito.MockedConstruction.Context> BinaryConstructionContexts = new java.util.ArrayList<>();
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        objectLockConstruction = mockConstruction(ObjectLock.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedObjectLock)));
        queueConstruction = mockConstruction(LinkedBlockingQueue.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedQueueMessage)));
        mockedAmqpConnection = mock(AmqpsConnection.class, RETURNS_DEEP_STUBS);
        mockedSSLContext = mock(SSLContext.class, RETURNS_DEEP_STUBS);
        mockedResponseCallback = mock(ResponseCallback.class, RETURNS_DEEP_STUBS);
        mockedAmqpMessage = mock(AmqpMessage.class, RETURNS_DEEP_STUBS);
        mockedData = new byte[10];
        mockedBinaryData = mock(Binary.class, RETURNS_DEEP_STUBS);
        mockedSaslHandler = mock(SaslHandler.class, RETURNS_DEEP_STUBS);
        AmqpMessageConstruction = mockConstruction(AmqpMessage.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedAmqpMessage)), (mock, context) -> AmqpMessageConstructionContexts.add(context));
        AmqpsConnectionConstruction = mockConstruction(AmqpsConnection.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedAmqpConnection)), (mock, context) -> AmqpsConnectionConstructionContexts.add(context));
        BinaryConstruction = mockConstruction(Binary.class, withSettings().defaultAnswer(org.mockito.AdditionalAnswers.delegatesTo(mockedBinaryData)), (mock, context) -> BinaryConstructionContexts.add(context));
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
            if (queueConstruction != null) queueConstruction.close();
            if (objectLockConstruction != null) objectLockConstruction.close();
            if (BinaryConstruction != null) BinaryConstruction.close();
            if (AmqpsConnectionConstruction != null) AmqpsConnectionConstruction.close();
            if (AmqpMessageConstruction != null) AmqpMessageConstruction.close();
        }
    }

    private static final String TEST_SCOPE_ID = "testScopeID";
    private static final String TEST_HOST_NAME = "testHostName";
    private static final String TEST_REGISTRATION_ID = "testRegistrationId";
    private static final String TEST_OPERATION_ID = "testOperationId";

    private AmqpsConnection mockedAmqpConnection;

    private SSLContext mockedSSLContext;

    private ResponseCallback mockedResponseCallback;

    private AmqpMessage mockedAmqpMessage;

    private final LinkedBlockingQueue<AmqpMessage> mockedQueueMessage = mock(LinkedBlockingQueue.class);

    private byte[] mockedData;

    private Binary mockedBinaryData;

    private final ObjectLock mockedObjectLock = mock(ObjectLock.class);

    private SaslHandler mockedSaslHandler;

    private void setupSendReceiveMocks() throws Exception
    {
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).sendAmqpMessage(AmqpMessageConstruction.constructed().get(0)));
        mockChecks.add(() -> verify(mockedObjectLock, times(1)).waitLock(anyLong()));
        doReturn(1).when(mockedQueueMessage).size();
        doReturn(mockedAmqpMessage).when(mockedQueueMessage).remove();
        doReturn(mockedData).when(mockedAmqpMessage).getAmqpBody();
    }

    // SRS_ContractAPIAmqp_07_001: [The constructor shall save the scope id and hostname.]
    @Test
    public void constructorSucceeds() throws Exception
    {
        //arrange

        //act
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //assert
        assertEquals(TEST_SCOPE_ID, TestReflection.getField(provisioningAmqpOperations, "idScope"));
        assertEquals(TEST_HOST_NAME, TestReflection.getField(provisioningAmqpOperations, "hostName"));
    }

    // SRS_ProvisioningAmqpOperations_07_002: [The constructor shall throw ProvisioningDeviceClientException if either scopeId and hostName are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullScopeId() throws Exception
    {
        //arrange

        //act
        ProvisioningAmqpOperations contractAPIAmqp = new ProvisioningAmqpOperations(null, TEST_HOST_NAME);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_002: [The constructor shall throw ProvisioningDeviceClientException if either scopeId and hostName are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void constructorThrowsOnNullHostName() throws Exception
    {
        //arrange

        //act
        ProvisioningAmqpOperations contractAPIAmqp = new ProvisioningAmqpOperations(TEST_SCOPE_ID, null);

        //assert
    }

    @Test
    public void isAmqpConnectedNotConnectedSucceeds() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        boolean isConnected = provisioningAmqpOperations.isAmqpConnected();

        //assert
        assertFalse(isConnected);
    }

    @Test
    public void isAmqpConnectedSucceeds() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());

        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);
        doReturn(true).when(mockedAmqpConnection).isConnected();

        //act
        boolean isConnected = provisioningAmqpOperations.isAmqpConnected();

        //assert
        assertTrue(isConnected);
    }

    // SRS_ProvisioningAmqpOperations_07_004: [open shall throw ProvisioningDeviceClientException if either registrationId or sslContext are null or empty.]
    @Test (expected = ProvisioningDeviceConnectionException.class)
    public void openThrowsOnNullRegistrationId() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.open(null, mockedSSLContext, null, false);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_004: [open shall throw ProvisioningDeviceClientException if either registrationId or sslContext are null or empty.]
    @Test (expected = ProvisioningDeviceConnectionException.class)
    public void openThrowsOnEmptyRegistrationId() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.open("", mockedSSLContext, null, false);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_004: [open shall throw ProvisioningDeviceClientException if either registrationId or sslContext are null or empty.]
    @Test (expected = ProvisioningDeviceConnectionException.class)
    public void openThrowsOnNullSSLContext() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, null, null, false);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_004: [open shall throw ProvisioningDeviceClientException if either registrationId or sslContext are null or empty.]
    @Test (expected = ProvisioningDeviceConnectionException.class)
    public void openThrowsOnOpenFailure() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        doAnswer(invocation -> { throw new Exception(); }).when(mockedAmqpConnection).open();

        //act
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);
    }

    // SRS_ProvisioningAmqpOperations_07_005: [This method shall construct the Link Address with /<scopeId>/registrations/<registrationId>.]
    @Test
    public void openSucceeds() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());

        //act
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        //assert
        verify(mockedAmqpConnection, times(1)).open();
    }

    @Test (expected = IOException.class)
    public void closeThrowsIoException() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        doAnswer(invocation -> { throw new IOException(); }).when(mockedAmqpConnection).close();

        //act
        provisioningAmqpOperations.close();

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_007: [If amqpConnection is null, this method shall do nothing.]
    // SRS_ProvisioningAmqpOperations_07_008: [This method shall call close on amqpConnection.]
    @Test
    public void closeSucceeds() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        //act
        provisioningAmqpOperations.close();

        //assert
        verify(mockedAmqpConnection, times(1)).close();
    }

    // SRS_ProvisioningAmqpOperations_07_015: [sendStatusMessage shall throw ProvisioningDeviceClientException if either operationId or responseCallback are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void sendStatusThrowsOnOperationIdNull() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.sendStatusMessage(null, mockedResponseCallback, null);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_015: [sendStatusMessage shall throw ProvisioningDeviceClientException if either operationId or responseCallback are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void sendStatusThrowsOnOperationIdEmpty() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.sendStatusMessage("", mockedResponseCallback, null);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_015: [sendStatusMessage shall throw ProvisioningDeviceClientException if either operationId or responseCallback are null or empty.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void sendStatusThrowsOnResponseCallbackNull() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.sendStatusMessage(TEST_OPERATION_ID, null, null);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_016: [This method shall send the Operation Status AMQP Provisioning message.]
    // SRS_ProvisioningAmqpOperations_07_017: [This method shall wait for the response of this message for MAX_WAIT_TO_SEND_MSG and call the responseCallback with the reply.]
    @Test
    public void sendStatusMessageSucceeds() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        setupSendReceiveMocks();

        //act
        provisioningAmqpOperations.sendStatusMessage(TEST_OPERATION_ID, mockedResponseCallback, null);

        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void sendStatusMessageThrowsIfSendFails() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        setupSendReceiveMocks();

        TestReflection.setField(provisioningAmqpOperations, "messageSendFailedExceptionMessage", "someError");

        //act
        provisioningAmqpOperations.sendStatusMessage(TEST_OPERATION_ID, mockedResponseCallback, null);
    }

    // SRS_ProvisioningAmqpOperations_07_018: [This method shall throw ProvisioningDeviceClientException if any failure is encountered.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void sendStatusMessageThrowsOnWaitLock() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).sendAmqpMessage(AmqpMessageConstruction.constructed().get(0)));
        doAnswer(invocation -> { throw new InterruptedException(); }).when(mockedObjectLock).waitLock(anyLong());

        //act
        provisioningAmqpOperations.sendStatusMessage(TEST_OPERATION_ID, mockedResponseCallback, null);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_018: [This method shall throw ProvisioningDeviceClientException if any failure is encountered.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void sendStatusMessageThrowsOnSendAmqpMessage() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        AmqpMessageConstruction.close();
        AmqpMessageConstruction = mockConstruction(AmqpMessage.class, (mock, context) ->
        {
            throw new Exception();
        });

        //act
        provisioningAmqpOperations.sendStatusMessage(TEST_OPERATION_ID, mockedResponseCallback, null);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_009: [sendRegisterMessage shall throw ProvisioningDeviceClientException if either responseCallback is null.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void sendRegisterMessageThrowsOnResponseCallbackNull() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.sendRegisterMessage(null, null, null);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_012: [This method shall throw ProvisioningDeviceClientException if any failure is encountered.]
    @Test (expected = ProvisioningDeviceClientException.class)
    public void sendRegisterMessageThrowsInterrruptedException() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        mockChecks.add(() -> verify(mockedAmqpConnection, never()).sendAmqpMessage(any(AmqpMessage.class)));
        doAnswer(invocation -> { throw new InterruptedException(); }).when(mockedAmqpConnection).isConnected();

        //act
        provisioningAmqpOperations.sendRegisterMessage(mockedResponseCallback, null, null);

        //assert
    }

    // SRS_ProvisioningAmqpOperations_07_010: [This method shall send the Register AMQP Provisioning message.]
    // SRS_ProvisioningAmqpOperations_07_011: [This method shall wait for the response of this message for MAX_WAIT_TO_SEND_MSG and call the responseCallback with the reply.]
    @Test
    public void sendRegisterMessageSucceeds() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());
        doReturn(true).when(mockedAmqpConnection).isConnected();
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        setupSendReceiveMocks();

        //act
        provisioningAmqpOperations.sendRegisterMessage(mockedResponseCallback, null, null);

        //assert
    }

    @Test (expected = ProvisioningDeviceClientException.class)
    public void sendRegisterMessageThrowsIfSendMessageFails() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).setListener(nullable(AmqpListener.class)));
        mockChecks.add(() -> verify(mockedAmqpConnection, times(1)).open());
        doReturn(true).when(mockedAmqpConnection).isConnected();
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        setupSendReceiveMocks();

        TestReflection.setField(provisioningAmqpOperations, "messageSendFailedExceptionMessage", "someError");

        //act
        provisioningAmqpOperations.sendRegisterMessage(mockedResponseCallback, null, null);

        //assert
    }


    // SRS_ProvisioningAmqpOperations_07_013: [This method shall add the message to a message queue.]
    // SRS_ProvisioningAmqpOperations_07_014: [This method shall then Notify the receiveLock.]
    @Test
    public void MessageReceivedSucceeds() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.messageReceived(mockedAmqpMessage);

        //assert
        verify(mockedObjectLock, times(1)).notifyLock();
    }

    // SRS_ProvisioningAmqpOperations_34_020: [If the provided sasl handler is null, this function shall open the underlying amqpConnection synchronously.]
    @Test
    public void openOpensAmqpConnectionSynchronouslyWithoutSaslHandler() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, null, false);

        //assert
        verify(mockedAmqpConnection, times(1)).open();
        verify(mockedAmqpConnection, times(0)).openAmqpAsync();
    }

    // SRS_ProvisioningAmqpOperations_34_019: [If the provided sasl handler is not null, this function shall open the underlying amqpConnection asynchronously.]
    @Test
    public void openOpensAmqpConnectionAsynchronouslyWithSaslHandler() throws Exception
    {
        //arrange
        ProvisioningAmqpOperations provisioningAmqpOperations = new ProvisioningAmqpOperations(TEST_SCOPE_ID, TEST_HOST_NAME);

        //act
        provisioningAmqpOperations.open(TEST_REGISTRATION_ID, mockedSSLContext, mockedSaslHandler, false);

        //assert
        verify(mockedAmqpConnection, times(0)).open();
        verify(mockedAmqpConnection, times(1)).openAmqpAsync();
    }
}
