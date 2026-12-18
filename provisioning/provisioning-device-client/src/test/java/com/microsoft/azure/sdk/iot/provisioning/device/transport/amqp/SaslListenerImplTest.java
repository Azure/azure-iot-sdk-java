/*
*  Copyright (c) Microsoft. All rights reserved.
*  Licensed under the MIT license. See LICENSE file in the project root for full license information.
*/

package com.microsoft.azure.sdk.iot.provisioning.device.transport.amqp;

import com.microsoft.azure.sdk.iot.test.TestReflection;
import static org.mockito.Mockito.*;

import org.apache.qpid.proton.engine.Sasl;
import org.apache.qpid.proton.engine.SaslListener;
import org.apache.qpid.proton.engine.Transport;
import org.junit.Test;
import static org.apache.qpid.proton.engine.Sasl.SaslOutcome.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Unit tests for SaslListenerImpl.java
 * Coverage : 75% method, 89% line
 * (Two methods currently have no implementation)
 */
public class SaslListenerImplTest
{
    private final java.util.List<org.junit.function.ThrowingRunnable> mockChecks = new java.util.ArrayList<>();

    @org.junit.Before
    public void initializeMocks() throws Exception
    {
        mockedSaslHandler = mock(SaslHandler.class, RETURNS_DEEP_STUBS);
        mockedTransport = mock(Transport.class, RETURNS_DEEP_STUBS);
        mockedSasl = mock(Sasl.class, RETURNS_DEEP_STUBS);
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

        }
    }

    SaslHandler mockedSaslHandler;

    Transport mockedTransport;

    Sasl mockedSasl;

    // Tests_SRS_SASLLISTENERIMPL_34_001: [This constructor shall save the provided handler.]
    @Test
    public void constructorSavesProvidedHandler() throws Exception
    {
        //act
        SaslListenerImpl saslListener = new SaslListenerImpl(mockedSaslHandler);

        //assert
        SaslHandler actualSaslHandler = TestReflection.getField(saslListener, "saslHandler");
        assertEquals(mockedSaslHandler, actualSaslHandler);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_002: [This function shall retrieve the remote mechanisms and give them to the saved saslHandler object to decide which mechanism to use.]
    // Tests_SRS_SASLLISTENERIMPL_34_003: [This function shall ask the saved saslHandler object to create the init payload for the chosen sasl mechanism and then send that payload if the init payload is larger than 0 bytes.]
    @Test
    public void onSaslMechanismsTest() throws Exception
    {
        //arrange
        final String[] remoteMechanisms = new String[] {"1", "2"};
        final String chosenMechanism = "1";
        final byte[] initPayload = new byte[] {0, 0, 0};
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(remoteMechanisms).when(mockedSasl).getRemoteMechanisms();
        doReturn(chosenMechanism).when(mockedSaslHandler).chooseSaslMechanism(remoteMechanisms);
        doReturn(initPayload).when(mockedSaslHandler).getInitPayload(chosenMechanism);

        //act
        saslListener.onSaslMechanisms(mockedSasl, mockedTransport);

        //assert
        verify(mockedSaslHandler, times(1)).chooseSaslMechanism(remoteMechanisms);
        verify(mockedSaslHandler, times(1)).getInitPayload(chosenMechanism);
        verify(mockedSasl, times(1)).send(initPayload, 0, initPayload.length);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_003: [This function shall ask the saved saslHandler object to create the init payload for the chosen sasl mechanism and then send that payload if the init payload is larger than 0 bytes.]
    @Test
    public void onSaslMechanismsTestWithoutInit() throws Exception
    {
        //arrange
        final String[] remoteMechanisms = new String[] {"1", "2"};
        final String chosenMechanism = "1";
        final byte[] initPayload = new byte[0];
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(remoteMechanisms).when(mockedSasl).getRemoteMechanisms();
        doReturn(chosenMechanism).when(mockedSaslHandler).chooseSaslMechanism(remoteMechanisms);
        doReturn(initPayload).when(mockedSaslHandler).getInitPayload(chosenMechanism);

        //act
        saslListener.onSaslMechanisms(mockedSasl, mockedTransport);

        //assert
        verify(mockedSaslHandler, times(1)).chooseSaslMechanism(remoteMechanisms);
        verify(mockedSaslHandler, times(1)).getInitPayload(chosenMechanism);
        verify(mockedSasl, times(0)).send(initPayload, 0, initPayload.length);
    }

    //Tests_SRS_SASLLISTENERIMPL_34_015: [If the chosen mechanism is PLAIN, this function shall call sasl.plain(...) with the inputs given by the saslhandler.]
    @Test
    public void onSaslMechanismsWithPlainMechanism() throws Exception
    {
        //arrange
        final String[] remoteMechanisms = new String[] {"PLAIN"};
        final String chosenMechanism = "PLAIN";
        final byte[] initPayload = new byte[0];
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        final String expectedUsername = "1234";
        final String expectedPass = "5678";

        doReturn(remoteMechanisms).when(mockedSasl).getRemoteMechanisms();
        doReturn(chosenMechanism).when(mockedSaslHandler).chooseSaslMechanism(remoteMechanisms);
        doReturn(initPayload).when(mockedSaslHandler).getInitPayload(chosenMechanism);
        doReturn(expectedUsername).when(mockedSaslHandler).getPlainUsername();
        doReturn(expectedPass).when(mockedSaslHandler).getPlainPassword();

        //act
        saslListener.onSaslMechanisms(mockedSasl, mockedTransport);

        //assert
        verify(mockedSaslHandler, times(1)).chooseSaslMechanism(remoteMechanisms);
        verify(mockedSaslHandler, times(1)).getInitPayload(chosenMechanism);
        verify(mockedSasl, times(0)).send(initPayload, 0, initPayload.length);
        verify(mockedSasl, times(1)).plain(expectedUsername, expectedPass);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_004: [This function shall retrieve the sasl challenge from the provided sasl object.]
    // Tests_SRS_SASLLISTENERIMPL_34_005: [This function shall give the sasl challenge bytes to the saved saslHandler and send the payload it returns.]
    @Test
    public void onSaslChallengeTest() throws Exception
    {
        //arrange
        final byte[] challengePayload = new byte[] {0, 0, 0};
        final byte[] challengeResponsePayload = new byte[] {1, 1, 1};
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(challengePayload.length).when(mockedSasl).pending();
        mockChecks.add(() -> verify(mockedSasl, times(1)).recv(nullable(byte[].class), eq(0), eq(challengePayload.length)));
        doReturn(challengeResponsePayload).when(mockedSaslHandler).handleChallenge(nullable(byte[].class));

        //act
        saslListener.onSaslChallenge(mockedSasl, mockedTransport);

        //assert
        verify(mockedSasl, times(1)).recv(nullable(byte[].class), eq(0), eq(challengePayload.length));
        verify(mockedSaslHandler, times(1)).handleChallenge(nullable(byte[].class));
        verify(mockedSasl, times(1)).send(challengeResponsePayload, 0, challengeResponsePayload.length);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_008: [If the sasl outcome is PN_SASL_AUTH, this function shall tell the saved saslHandler to handleOutcome with AUTH.]
    @Test
    public void onSaslOutcomeAuthTest() throws Exception
    {
        //arrange
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(PN_SASL_AUTH).when(mockedSasl).getOutcome();

        //act
        saslListener.onSaslOutcome(mockedSasl, mockedTransport);

        //assert
        verify(mockedSaslHandler, times(1)).handleOutcome(SaslHandler.SaslOutcome.AUTH);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_006: [If the sasl outcome is PN_SASL_TEMP, this function shall tell the saved saslHandler to handleOutcome with SYS_TEMP.]
    @Test
    public void onSaslOutcomeTempTest() throws Exception
    {
        //arrange
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(PN_SASL_TEMP).when(mockedSasl).getOutcome();

        //act
        saslListener.onSaslOutcome(mockedSasl, mockedTransport);

        //assert
        verify(mockedSaslHandler, times(1)).handleOutcome(SaslHandler.SaslOutcome.SYS_TEMP);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_007: [If the sasl outcome is PN_SASL_PERM, this function shall tell the saved saslHandler to handleOutcome with SYS_PERM.]
    @Test
    public void onSaslOutcomePermTest() throws Exception
    {
        //arrange
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(PN_SASL_PERM).when(mockedSasl).getOutcome();

        //act
        saslListener.onSaslOutcome(mockedSasl, mockedTransport);

        //assert
        verify(mockedSaslHandler, times(1)).handleOutcome(SaslHandler.SaslOutcome.SYS_PERM);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_010: [If the sasl outcome is PN_SASL_SYS or PN_SASL_SKIPPED, this function shall tell the saved saslHandler to handleOutcome with SYS.]
    @Test
    public void onSaslOutcomeSysTest() throws Exception
    {
        //arrange
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(PN_SASL_SYS).when(mockedSasl).getOutcome();

        //act
        saslListener.onSaslOutcome(mockedSasl, mockedTransport);

        //assert
        verify(mockedSaslHandler, times(1)).handleOutcome(SaslHandler.SaslOutcome.SYS);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_009: [If the sasl outcome is PN_SASL_OK, this function shall tell the saved saslHandler to handleOutcome with OK.]
    @Test
    public void onSaslOutcomeOkTest() throws Exception
    {
        //arrange
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(PN_SASL_OK).when(mockedSasl).getOutcome();

        //act
        saslListener.onSaslOutcome(mockedSasl, mockedTransport);

        //assert
        verify(mockedSaslHandler, times(1)).handleOutcome(SaslHandler.SaslOutcome.OK);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_010: [If the sasl outcome is PN_SASL_SYS or PN_SASL_SKIPPED, this function shall tell the saved saslHandler to handleOutcome with SYS.]
    @Test
    public void onSaslOutcomeSkippedTest() throws Exception
    {
        //arrange
        SaslListener saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(PN_SASL_SKIPPED).when(mockedSasl).getOutcome();

        //act
        saslListener.onSaslOutcome(mockedSasl, mockedTransport);

        //assert
        verify(mockedSaslHandler, times(1)).handleOutcome(SaslHandler.SaslOutcome.SYS);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_011: [If the sasl outcome is PN_SASL_NONE, this function shall save an IllegalStateException.]
    @Test
    public void onSaslOutcomeNoneTest() throws Exception
    {
        //arrange
        SaslListenerImpl saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(PN_SASL_NONE).when(mockedSasl).getOutcome();

        //act
        saslListener.onSaslOutcome(mockedSasl, mockedTransport);

        //assert
        assertNotNull(saslListener.getSavedException());
        assertEquals(IllegalStateException.class, saslListener.getSavedException().getClass());
    }

    // Tests_SRS_SASLLISTENERIMPL_34_012: [If any exception is thrown while the saslHandler handles the sasl mechanisms, this function shall save that exception and shall not create and send the init payload.]
    @Test
    public void onSaslMechanismHandlerThrowsDoesNotSendInit() throws Exception
    {
        //arrange
        final String[] remoteMechanisms = new String[] {"1", "2"};
        final String chosenMechanism = "1";
        final byte[] initPayload = new byte[] {0, 0, 0};
        SaslListenerImpl saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(remoteMechanisms).when(mockedSasl).getRemoteMechanisms();
        doAnswer(invocation -> { throw new Exception(); }).when(mockedSaslHandler).chooseSaslMechanism(remoteMechanisms);
        doReturn(initPayload).when(mockedSaslHandler).getInitPayload(chosenMechanism);

        //act
        saslListener.onSaslMechanisms(mockedSasl, mockedTransport);

        //assert
        assertNotNull("Expected a saved exception", saslListener.getSavedException());
        verify(mockedSaslHandler, times(1)).chooseSaslMechanism(remoteMechanisms);
        verify(mockedSaslHandler, times(0)).getInitPayload(chosenMechanism);
        verify(mockedSasl, times(0)).send(initPayload, 0, initPayload.length);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_013: [If any exception is thrown while the saslHandler builds the init payload, this function shall save that exception and shall not send the returned init payload.]
    @Test
    public void onBuildInitHandlerThrowsDoesNotSendInit() throws Exception
    {
        //arrange
        final String[] remoteMechanisms = new String[] {"1", "2"};
        final String chosenMechanism = "1";
        final byte[] initPayload = new byte[] {0, 0, 0};
        SaslListenerImpl saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(remoteMechanisms).when(mockedSasl).getRemoteMechanisms();
        doReturn(chosenMechanism).when(mockedSaslHandler).chooseSaslMechanism(remoteMechanisms);
        doAnswer(invocation -> { throw new SecurityException(); }).when(mockedSaslHandler).getInitPayload(chosenMechanism);

        //act
        saslListener.onSaslMechanisms(mockedSasl, mockedTransport);

        //assert
        assertNotNull("Expected a saved exception", saslListener.getSavedException());
        assertEquals(SecurityException.class, saslListener.getSavedException().getClass());
        verify(mockedSaslHandler, times(1)).chooseSaslMechanism(remoteMechanisms);
        verify(mockedSaslHandler, times(1)).getInitPayload(chosenMechanism);
        verify(mockedSasl, times(0)).send(initPayload, 0, initPayload.length);
    }

    // Tests_SRS_SASLLISTENERIMPL_34_014: [If any exception is thrown while the saslHandler handles the challenge, this function shall save that exception and shall not send the challenge response.]
    @Test
    public void onSaslChallengeThrowsDoesNotSendResponseTest() throws Exception
    {
        //arrange
        final byte[] challengePayload = new byte[] {0, 0, 0};
        final byte[] challengeResponsePayload = new byte[] {1, 1, 1};
        SaslListenerImpl saslListener = new SaslListenerImpl(mockedSaslHandler);
        doReturn(challengePayload.length).when(mockedSasl).pending();
        mockChecks.add(() -> verify(mockedSasl, times(1)).recv(nullable(byte[].class), eq(0), eq(challengePayload.length)));
        doAnswer(invocation -> { throw new SecurityException(); }).when(mockedSaslHandler).handleChallenge(nullable(byte[].class));

        //act
        saslListener.onSaslChallenge(mockedSasl, mockedTransport);

        //assert
        assertNotNull(saslListener.getSavedException());
        assertEquals(SecurityException.class, saslListener.getSavedException().getClass());
        verify(mockedSasl, times(1)).recv(nullable(byte[].class), eq(0), eq(challengePayload.length));
        verify(mockedSaslHandler, times(1)).handleChallenge(nullable(byte[].class));
        verify(mockedSasl, times(0)).send(challengeResponsePayload, 0, challengeResponsePayload.length);
    }

}
