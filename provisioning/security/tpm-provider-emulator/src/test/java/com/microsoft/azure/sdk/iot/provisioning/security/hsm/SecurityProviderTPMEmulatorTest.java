/*
 *
 *  Copyright (c) Microsoft. All rights reserved.
 *  Licensed under the MIT license. See LICENSE file in the project root for full license information.
 *
 */

package com.microsoft.azure.sdk.iot.provisioning.security.hsm;

import com.microsoft.azure.sdk.iot.provisioning.security.exceptions.SecurityProviderException;
import junit.framework.TestCase;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.junit.Before;
import org.junit.After;
import org.mockito.MockedStatic;
import org.mockito.InOrder;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.Test;
import tss.Tpm;
import tss.TpmBuffer;
import tss.TpmFactory;
import tss.TpmHelpers;
import tss.tpm.*;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertArrayEquals;

/*
 *  Unit tests for  SecurityProviderTPMEmulator
 *  Coverage : 100% Method, 100% Lines
 */

public class SecurityProviderTPMEmulatorTest
{
    private static final String[] INVALID_REGISTRATION_IDS = {"UPPERCASE", "UPPERandLowerMix",
            "greaterthan128lengthgreaterthan128lengthgreaterthan128lengthgreaterthan128lengthgreaterthan128lengthgreaterthan128lengthgreaterthan128lengthgreaterthan128lengthgreaterthan128lengthgreaterthan128length",
            "nonalphanumeric&*"
    };
    private static final String[] VALID_REGISTRATION_IDS = {"lowercase", "lowerand1234567890", "withhyphen-", "1234567890-",
            "lower-123456789"};
    private static final byte[] SIGNATURE = "signature".getBytes(StandardCharsets.UTF_8);

    Tpm mockedTpm = mock(Tpm.class, RETURNS_SELF);

    TPM_HANDLE mockedTpmHandle = new TPM_HANDLE();

    TPM2B_ID_OBJECT mockedTpm2BIdObject = new TPM2B_ID_OBJECT();

    TPM2B_ENCRYPTED_SECRET mockedTpm2BEncryptedSecret = new TPM2B_ENCRYPTED_SECRET();

    TPM2B_PRIVATE mockedTpm2BPrivate = new TPM2B_PRIVATE();

    TPM2B_PUBLIC mockedTpm2BPublic = new TPM2B_PUBLIC();

    TPM2B_DATA mockedTpm2BData = new TPM2B_DATA();

    TPMT_PUBLIC mockedTpmtPublic = new TPMT_PUBLIC(TPM_ALG_ID.SHA256,
            new TPMA_OBJECT(), new byte[0],
            new TPMS_KEYEDHASH_PARMS(new TPMS_SCHEME_HMAC(TPM_ALG_ID.SHA256)),
            new TPM2B_DIGEST_KEYEDHASH());

    CreateResponse mockedCreateResponse = new CreateResponse();

    EncryptDecryptResponse mockedEncryptDecryptResponse = new EncryptDecryptResponse();

    ReadPublicResponse mockedReadPublicResponse = new ReadPublicResponse();

    CreatePrimaryResponse mockedCreatePrimaryResponse = new CreatePrimaryResponse();

    StartAuthSessionResponse mockedStartAuthSessionResponse = new StartAuthSessionResponse();

    private MockedStatic<TpmFactory> staticTpmFactory;
    private MockedStatic<TpmHelpers> staticTpmHelpers;
    private MockedStatic<TPM2B_PUBLIC> staticTPM2B_PUBLIC;
    private MockedStatic<TPM2B_DATA> staticTPM2B_DATA;
    private MockedStatic<TPM2B_ID_OBJECT> staticTPM2B_ID_OBJECT;
    private MockedStatic<TPM2B_ENCRYPTED_SECRET> staticTPM2B_ENCRYPTED_SECRET;
    private MockedStatic<TPM2B_PRIVATE> staticTPM2B_PRIVATE;

    @Before
    public void setUp()
    {
        staticTpmFactory = mockStatic(TpmFactory.class);
        staticTpmHelpers = mockStatic(TpmHelpers.class);
        staticTPM2B_PUBLIC = mockStatic(TPM2B_PUBLIC.class);
        staticTPM2B_DATA = mockStatic(TPM2B_DATA.class);
        staticTPM2B_ID_OBJECT = mockStatic(TPM2B_ID_OBJECT.class);
        staticTPM2B_ENCRYPTED_SECRET = mockStatic(TPM2B_ENCRYPTED_SECRET.class);
        staticTPM2B_PRIVATE = mockStatic(TPM2B_PRIVATE.class);
        staticTpmFactory.when(TpmFactory::localTpmSimulator).thenReturn(mockedTpm);
        staticTPM2B_ID_OBJECT.when(() -> TPM2B_ID_OBJECT.fromTpm(any(TpmBuffer.class)))
                .thenReturn(mockedTpm2BIdObject);
        staticTPM2B_ENCRYPTED_SECRET.when(() -> TPM2B_ENCRYPTED_SECRET.fromTpm(any(TpmBuffer.class)))
                .thenReturn(mockedTpm2BEncryptedSecret);
        staticTPM2B_PRIVATE.when(() -> TPM2B_PRIVATE.fromTpm(any(TpmBuffer.class)))
                .thenReturn(mockedTpm2BPrivate);
        mockedCreatePrimaryResponse.outPublic = mockedTpmtPublic;
        mockedCreatePrimaryResponse.handle = mockedTpmHandle;
        mockedReadPublicResponse.outPublic = mockedTpmtPublic;
        mockedStartAuthSessionResponse.handle = mockedTpmHandle;
        mockedCreateResponse.outPublic = mockedTpmtPublic;
        mockedCreateResponse.outPrivate = mockedTpm2BPrivate;
        SequenceCompleteResponse sequenceCompleteResponse = new SequenceCompleteResponse();
        sequenceCompleteResponse.result = SIGNATURE;
        when(mockedTpm.SequenceComplete(nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(TPM_HANDLE.class))).thenReturn(sequenceCompleteResponse);
    }

    @After
    public void tearDown()
    {
        if (staticTPM2B_PRIVATE != null) { staticTPM2B_PRIVATE.close(); }
        if (staticTPM2B_ENCRYPTED_SECRET != null) { staticTPM2B_ENCRYPTED_SECRET.close(); }
        if (staticTPM2B_ID_OBJECT != null) { staticTPM2B_ID_OBJECT.close(); }
        if (staticTPM2B_DATA != null) { staticTPM2B_DATA.close(); }
        if (staticTPM2B_PUBLIC != null) { staticTPM2B_PUBLIC.close(); }
        if (staticTpmHelpers != null) { staticTpmHelpers.close(); }
        if (staticTpmFactory != null) { staticTpmFactory.close(); }
    }

    private void stubPersistentPrimary()
    {
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.HANDLE);
        when(mockedTpm.CreatePrimary(nullable(TPM_HANDLE.class), nullable(TPMS_SENSITIVE_CREATE.class),
                nullable(TPMT_PUBLIC.class), nullable(byte[].class),
                nullable(TPMS_PCR_SELECTION[].class))).thenReturn(mockedCreatePrimaryResponse);
    }

    private void verifyPersistentPrimaries()
    {
        InOrder order = inOrder(mockedTpm);
        for (int i = 0; i < 2; i++)
        {
            order.verify(mockedTpm)._allowErrors();
            order.verify(mockedTpm).ReadPublic(any(TPM_HANDLE.class));
            order.verify(mockedTpm)._getLastResponseCode();
            order.verify(mockedTpm).CreatePrimary(any(TPM_HANDLE.class), any(TPMS_SENSITIVE_CREATE.class),
                    any(TPMT_PUBLIC.class), any(byte[].class), any(TPMS_PCR_SELECTION[].class));
            order.verify(mockedTpm).EvictControl(any(TPM_HANDLE.class), eq(mockedTpmHandle), any(TPM_HANDLE.class));
            order.verify(mockedTpm).FlushContext(mockedTpmHandle);
        }
        order.verifyNoMoreInteractions();
        verifyNoMoreInteractions(mockedTpm);
    }

    //SRS_SecurityProviderTPMEmulator_25_001: [ The constructor shall start the local TPM Simulator, clear persistent for EK and SRK if it exist, create persistent primary for EK and SRK. ]
    //SRS_SecurityProviderTPMEmulator_25_002: [ The constructor shall set the registration Id to null if none was provided. ]
    @Test
    public void constructorSucceeds() throws Exception
    {
        stubPersistentPrimary();

        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();

        verifyPersistentPrimaries();

        staticTpmFactory.verify(() -> TpmFactory.localTpmSimulator(), times(1));
    }

    @Test
    public void constructorSucceedsWithSuccessHandle() throws Exception
    {
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.SUCCESS);

        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();

        staticTpmFactory.verify(() -> TpmFactory.localTpmSimulator(), times(1));
    }

    @Test
    public void constructorThrowsOnReadPublicResponseNull() throws Exception
    {
        //arrange
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(null);

        //act
        assertThrows(SecurityProviderException.class, SecurityProviderTPMEmulator::new);

        InOrder order = inOrder(mockedTpm);
        order.verify(mockedTpm)._allowErrors();
        order.verify(mockedTpm).ReadPublic(any(TPM_HANDLE.class));
        order.verifyNoMoreInteractions();
        verifyNoMoreInteractions(mockedTpm);
    }

    @Test
    public void constructorThrowsOnResponseCodeNotSuccessNotHandle() throws Exception
    {
        //arrange
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.TESTING);

        //act
        assertThrows(SecurityProviderException.class, SecurityProviderTPMEmulator::new);

        InOrder order = inOrder(mockedTpm);
        order.verify(mockedTpm)._allowErrors();
        order.verify(mockedTpm).ReadPublic(any(TPM_HANDLE.class));
        order.verify(mockedTpm)._getLastResponseCode();
        order.verifyNoMoreInteractions();
        verifyNoMoreInteractions(mockedTpm);
    }

    @Test
    public void constructorThrowsOnResponseCodeNotSuccessNotHandleOnClear() throws Exception
    {
        //arrange
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.TESTING);

        //act
        assertThrows(SecurityProviderException.class, SecurityProviderTPMEmulator::new);

        InOrder order = inOrder(mockedTpm);
        order.verify(mockedTpm)._allowErrors();
        order.verify(mockedTpm).ReadPublic(any(TPM_HANDLE.class));
        order.verify(mockedTpm)._getLastResponseCode();
        order.verifyNoMoreInteractions();
        verifyNoMoreInteractions(mockedTpm);
    }

    @Test
    public void constructorThrowsOnCreatePrimaryResponseNull() throws Exception
    {
        //arrange
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.HANDLE);
        when(mockedTpm.CreatePrimary(nullable(TPM_HANDLE.class), nullable(TPMS_SENSITIVE_CREATE.class),
                nullable(TPMT_PUBLIC.class), nullable(byte[].class), nullable(TPMS_PCR_SELECTION[].class))).thenReturn(null);

        //act
        assertThrows(SecurityProviderException.class, SecurityProviderTPMEmulator::new);

        InOrder order = inOrder(mockedTpm);
        order.verify(mockedTpm)._allowErrors();
        order.verify(mockedTpm).ReadPublic(any(TPM_HANDLE.class));
        order.verify(mockedTpm)._getLastResponseCode();
        order.verify(mockedTpm).CreatePrimary(any(TPM_HANDLE.class), any(TPMS_SENSITIVE_CREATE.class),
                any(TPMT_PUBLIC.class), any(byte[].class), any(TPMS_PCR_SELECTION[].class));
        order.verifyNoMoreInteractions();
        verifyNoMoreInteractions(mockedTpm);
    }

    //SRS_SecurityProviderTPMEmulator_25_005: [ The constructor shall save the registration Id if it was provided. ]
    @Test
    public void constructorSavesValidRegistrationId() throws Exception
    {
        for (String regId : VALID_REGISTRATION_IDS)
        {
            staticTpmFactory.clearInvocations();
            clearInvocations(mockedTpm);
            stubPersistentPrimary();

            SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator(regId);

            verifyPersistentPrimaries();

            staticTpmFactory.verify(() -> TpmFactory.localTpmSimulator(), times(1));
        }
    }

    //SRS_SecurityProviderTPMEmulator_25_004: [ The constructor shall validate and throw IllegalArgumentException if registration id is invalid. Valid registration Id
    @Test
    public void constructorThrowsOnInvalidRegistrationId() throws Exception
    {
        for (String regId : INVALID_REGISTRATION_IDS)
        {
            boolean invalidRegId = false;

            try
            {
                SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator(regId);
            }
            catch (IllegalArgumentException e)
            {
                invalidRegId = true;
            }

            assertTrue(regId + " is invalid Registration Id but was found valid ", invalidRegId);
        }
    }

    //SRS_SecurityProviderTPMEmulator_25_003: [ The constructor shall throw IllegalArgumentException if registration id was null or empty. ]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNullRegistrationId() throws Exception
    {
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator(null);
    }

    //SRS_SecurityProviderTPMEmulator_25_006: [ This method shall return registration Id if it was provided. ]
    @Test
    public void getterReturnsRegistrationIdIfFound() throws Exception
    {
        //arrange
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator(VALID_REGISTRATION_IDS[0]);
        verifyPersistentPrimaries();
        //act
        String testRegId = securityProviderTPMEmulator.getRegistrationId();
        //assert
        assertEquals(VALID_REGISTRATION_IDS[0], testRegId);

    }

    //SRS_SecurityProviderTPMEmulator_25_007: [ This method shall call its super method if registration Id was not provided. ]
    @Test
    public void getterCallsSuperRegistrationIdIfNotFound() throws Exception
    {
        //arrange
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        //act
        String testRegId = securityProviderTPMEmulator.getRegistrationId();
        //assert
        TestCase.assertNotNull(testRegId);
    }

    //SRS_SecurityProviderTPMEmulator_25_009: [ This method shall start Authorization session with TPM. ]
    //SRS_SecurityProviderTPMEmulator_25_011: [ This method shall set the policy secret on to TPM using the endorsement. ]
    //SRS_SecurityProviderTPMEmulator_25_012: [ This method shall activate the credential for the session. ]
    //SRS_SecurityProviderTPMEmulator_25_014: [ This method shall import the activated credential onto TPM. ]
    //SRS_SecurityProviderTPMEmulator_25_016: [ This method shall load SRK onto TPM. ]
    //SRS_SecurityProviderTPMEmulator_25_018: [ This method shall clear the persistent for key role "ID Key" . ]
    //SRS_SecurityProviderTPMEmulator_25_019: [ This method Evict Control once done . ]
    //SRS_SecurityProviderTPMEmulator_25_020: [ This method Flush the context once done . ]
    //SRS_SecurityProviderTPMEmulator_25_022: [ This method shall create TPMS_SENSITIVE_CREATE for the inner wrap key . ]
    //SRS_SecurityProviderTPMEmulator_25_024: [ This method shall load the created response private onto TPM. ]
    //SRS_SecurityProviderTPMEmulator_25_026: [ This method shall Encrypt Decrypt the symmetric Key. ]
    //SRS_SecurityProviderTPMEmulator_25_028: [ This method shall flush the context for the symmetric Key. ]
    @Test
    public void activateIdentityKeySucceeds() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BPublic);
        staticTPM2B_DATA.when(() -> TPM2B_DATA.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BData);
        when(mockedTpm.StartAuthSession(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(byte[].class), nullable(TPM_SE.class), nullable(TPMT_SYM_DEF.class) ,
                nullable(TPM_ALG_ID.class))).thenReturn(mockedStartAuthSessionResponse);
        when(mockedTpm.ActivateCredential(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class),
                nullable(TPMS_ID_OBJECT.class),
                nullable(byte[].class))).thenReturn("innerWrapKey".getBytes(StandardCharsets.UTF_8));
        when(mockedTpm.Import(nullable(TPM_HANDLE.class), nullable(byte[].class), nullable(TPMT_PUBLIC.class),
                nullable(TPM2B_PRIVATE.class), nullable(byte[].class),
                nullable(TPMT_SYM_DEF_OBJECT.class))).thenReturn(mockedTpm2BPrivate);
        when(mockedTpm.Load(nullable(TPM_HANDLE.class), nullable(TPM2B_PRIVATE.class),
                nullable(TPMT_PUBLIC.class))).thenReturn(mockedTpmHandle);
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.SUCCESS);
        mockedTpm2BData.buffer = "len<10".getBytes(StandardCharsets.UTF_8);
        staticTpmHelpers.when(() -> TpmHelpers.getTpmProperty(mockedTpm, TPM_PT.INPUT_BUFFER)).thenReturn(10);
        when(mockedTpm.Create(nullable(TPM_HANDLE.class), nullable(TPMS_SENSITIVE_CREATE.class), nullable(TPMT_PUBLIC.class),
                nullable(byte[].class), nullable(TPMS_PCR_SELECTION[].class))).thenReturn(mockedCreateResponse);
        when(mockedTpm.Load(nullable(TPM_HANDLE.class), nullable(TPM2B_PRIVATE.class),
                nullable(TPMT_PUBLIC.class))).thenReturn(mockedTpmHandle);
        when(mockedTpm.EncryptDecrypt(nullable(TPM_HANDLE.class), anyByte(), nullable(TPM_ALG_ID.class),
                nullable(byte[].class), nullable(byte[].class))).thenReturn(mockedEncryptDecryptResponse);

        //act
        securityProviderTPMEmulator.activateIdentityKey(testKey);
    }

    //SRS_SecurityProviderTPMEmulator_25_008: [ This method shall throw SecurityProviderException if ID Key Public could not be extracted form TPM. ]
    @Test
    public void activateIdentityKeyThrowsOnNullIdKeyPub() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(null);

        //act
        SecurityProviderException exception = assertThrows(SecurityProviderException.class,
                () -> securityProviderTPMEmulator.activateIdentityKey(testKey));
        assertEquals("Id Key Public cannot be null", exception.getMessage());
    }

    //SRS_SecurityProviderTPMEmulator_25_010: [ This method shall throw  SecurityProviderException if Authorization session with TPM could not be started. ]
    @Test
    public void activateIdentityKeyThrowsOnStartAuthSessionFail() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BPublic);
        staticTPM2B_DATA.when(() -> TPM2B_DATA.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BData);
        when(mockedTpm.StartAuthSession(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(byte[].class), nullable(TPM_SE.class), nullable(TPMT_SYM_DEF.class) ,
                nullable(TPM_ALG_ID.class))).thenReturn(null);

        //act
        SecurityProviderException exception = assertThrows(SecurityProviderException.class,
                () -> securityProviderTPMEmulator.activateIdentityKey(testKey));
        assertEquals("StartAuthSessionResponse cannot be null", exception.getMessage());

    }

    //SRS_SecurityProviderTPMEmulator_25_013: [ This method shall throw SecurityProviderException if activating the credential for the session fails. ]
    @Test
    public void activateIdentityKeyThrowsOnInnerWrapKeyNull() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BPublic);
        staticTPM2B_DATA.when(() -> TPM2B_DATA.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BData);
        when(mockedTpm.StartAuthSession(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(byte[].class), nullable(TPM_SE.class), nullable(TPMT_SYM_DEF.class) ,
                nullable(TPM_ALG_ID.class))).thenReturn(mockedStartAuthSessionResponse);
        when(mockedTpm.ActivateCredential(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class),
                nullable(TPMS_ID_OBJECT.class), nullable(byte[].class))).thenReturn(null);

        //act
        SecurityProviderException exception = assertThrows(SecurityProviderException.class,
                () -> securityProviderTPMEmulator.activateIdentityKey(testKey));
        assertEquals("innerWrapKey cannot be null", exception.getMessage());

    }

    //SRS_SecurityProviderTPMEmulator_25_015: [ This method shall throw SecurityProviderException if importing the activated credential onto TPM fails. ]
    @Test
    public void activateIdentityKeyThrowsOnIdKeyPrivateNull() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BPublic);
        staticTPM2B_DATA.when(() -> TPM2B_DATA.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BData);
        when(mockedTpm.StartAuthSession(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(byte[].class), nullable(TPM_SE.class), nullable(TPMT_SYM_DEF.class) ,
                nullable(TPM_ALG_ID.class))).thenReturn(mockedStartAuthSessionResponse);
        when(mockedTpm.ActivateCredential(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class),
                nullable(TPMS_ID_OBJECT.class),
                nullable(byte[].class))).thenReturn("innerWrapKey".getBytes(StandardCharsets.UTF_8));
        when(mockedTpm.Import(nullable(TPM_HANDLE.class), nullable(byte[].class), nullable(TPMT_PUBLIC.class),
                nullable(TPM2B_PRIVATE.class), nullable(byte[].class),
                nullable(TPMT_SYM_DEF_OBJECT.class))).thenReturn(null);

        //act
        SecurityProviderException exception = assertThrows(SecurityProviderException.class,
                () -> securityProviderTPMEmulator.activateIdentityKey(testKey));
        assertEquals("idKeyPrivate cannot be null", exception.getMessage());

    }

    //SRS_SecurityProviderTPMEmulator_25_017: [ This method shall throw SecurityProviderException if loading SRK onto TPM fails. ]
    @Test
    public void activateIdentityKeyThrowsOnHIdKeyNull() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BPublic);
        staticTPM2B_DATA.when(() -> TPM2B_DATA.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BData);
        when(mockedTpm.StartAuthSession(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(byte[].class), nullable(TPM_SE.class), nullable(TPMT_SYM_DEF.class) ,
                nullable(TPM_ALG_ID.class))).thenReturn(mockedStartAuthSessionResponse);
        when(mockedTpm.ActivateCredential(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class),
                nullable(TPMS_ID_OBJECT.class),
                nullable(byte[].class))).thenReturn("innerWrapKey".getBytes(StandardCharsets.UTF_8));
        when(mockedTpm.Import(nullable(TPM_HANDLE.class), nullable(byte[].class), nullable(TPMT_PUBLIC.class),
                nullable(TPM2B_PRIVATE.class), nullable(byte[].class),
                nullable(TPMT_SYM_DEF_OBJECT.class))).thenReturn(mockedTpm2BPrivate);
        when(mockedTpm.Load(nullable(TPM_HANDLE.class), nullable(TPM2B_PRIVATE.class),
                nullable(TPMT_PUBLIC.class))).thenReturn(null);

        //act
        SecurityProviderException exception = assertThrows(SecurityProviderException.class,
                () -> securityProviderTPMEmulator.activateIdentityKey(testKey));
        assertEquals("hIdKey cannot be null", exception.getMessage());
    }

    //SRS_SecurityProviderTPMEmulator_25_021: [ This method shall throw SecurityProviderException if the encoded Uri length is greater than Maximum Uri Length . ]
    @Test
    public void activateIdentityKeyThrowsOnInvalidLengthOfEncUriData() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BPublic);
        staticTPM2B_DATA.when(() -> TPM2B_DATA.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BData);
        when(mockedTpm.StartAuthSession(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(byte[].class), nullable(TPM_SE.class), nullable(TPMT_SYM_DEF.class) ,
                nullable(TPM_ALG_ID.class))).thenReturn(mockedStartAuthSessionResponse);
        when(mockedTpm.ActivateCredential(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class),
                nullable(TPMS_ID_OBJECT.class),
                nullable(byte[].class))).thenReturn("innerWrapKey".getBytes(StandardCharsets.UTF_8));
        when(mockedTpm.Import(nullable(TPM_HANDLE.class), nullable(byte[].class), nullable(TPMT_PUBLIC.class),
                nullable(TPM2B_PRIVATE.class), nullable(byte[].class),
                nullable(TPMT_SYM_DEF_OBJECT.class))).thenReturn(mockedTpm2BPrivate);
        when(mockedTpm.Load(nullable(TPM_HANDLE.class), nullable(TPM2B_PRIVATE.class),
                nullable(TPMT_PUBLIC.class))).thenReturn(mockedTpmHandle);
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.SUCCESS);
        mockedTpm2BData.buffer = "lenGreaterThan10".getBytes(StandardCharsets.UTF_8);
        staticTpmHelpers.when(() -> TpmHelpers.getTpmProperty(mockedTpm, TPM_PT.INPUT_BUFFER)).thenReturn(10);

        //act
        SecurityProviderException exception = assertThrows(SecurityProviderException.class,
                () -> securityProviderTPMEmulator.activateIdentityKey(testKey));
        assertEquals("Too long encrypted URI data string. Max supported length is 10", exception.getMessage());
    }

    //SRS_SecurityProviderTPMEmulator_25_023: [ This method shall throw SecurityProviderException if creating TPMS_SENSITIVE_CREATE for the inner wrap key fails. ]
    @Test
    public void activateIdentityKeyThrowsOnCreateResponseNull() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BPublic);
        staticTPM2B_DATA.when(() -> TPM2B_DATA.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BData);
        when(mockedTpm.StartAuthSession(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(byte[].class), nullable(TPM_SE.class), nullable(TPMT_SYM_DEF.class) ,
                nullable(TPM_ALG_ID.class))).thenReturn(mockedStartAuthSessionResponse);
        when(mockedTpm.ActivateCredential(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class),
                nullable(TPMS_ID_OBJECT.class),
                nullable(byte[].class))).thenReturn("innerWrapKey".getBytes(StandardCharsets.UTF_8));
        when(mockedTpm.Import(nullable(TPM_HANDLE.class), nullable(byte[].class), nullable(TPMT_PUBLIC.class),
                nullable(TPM2B_PRIVATE.class), nullable(byte[].class),
                nullable(TPMT_SYM_DEF_OBJECT.class))).thenReturn(mockedTpm2BPrivate);
        when(mockedTpm.Load(nullable(TPM_HANDLE.class), nullable(TPM2B_PRIVATE.class),
                nullable(TPMT_PUBLIC.class))).thenReturn(mockedTpmHandle);
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.SUCCESS);
        mockedTpm2BData.buffer = "len<10".getBytes(StandardCharsets.UTF_8);
        staticTpmHelpers.when(() -> TpmHelpers.getTpmProperty(mockedTpm, TPM_PT.INPUT_BUFFER)).thenReturn(10);
        when(mockedTpm.Create(nullable(TPM_HANDLE.class), nullable(TPMS_SENSITIVE_CREATE.class), nullable(TPMT_PUBLIC.class),
                nullable(byte[].class), nullable(TPMS_PCR_SELECTION[].class))).thenReturn(null);

        //act
        SecurityProviderException exception = assertThrows(SecurityProviderException.class,
                () -> securityProviderTPMEmulator.activateIdentityKey(testKey));
        assertEquals("CreateResponse cannot be null", exception.getMessage());
    }

    //SRS_SecurityProviderTPMEmulator_25_025: [ This method shall throw if loading the created response private onto TPM fails. ]
    @Test
    public void activateIdentityKeyThrowsOnHSymKeyNull() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BPublic);
        staticTPM2B_DATA.when(() -> TPM2B_DATA.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BData);
        when(mockedTpm.StartAuthSession(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(byte[].class), nullable(TPM_SE.class), nullable(TPMT_SYM_DEF.class) ,
                nullable(TPM_ALG_ID.class))).thenReturn(mockedStartAuthSessionResponse);
        when(mockedTpm.ActivateCredential(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class),
                nullable(TPMS_ID_OBJECT.class),
                nullable(byte[].class))).thenReturn("innerWrapKey".getBytes(StandardCharsets.UTF_8));
        when(mockedTpm.Import(nullable(TPM_HANDLE.class), nullable(byte[].class), nullable(TPMT_PUBLIC.class),
                nullable(TPM2B_PRIVATE.class), nullable(byte[].class),
                nullable(TPMT_SYM_DEF_OBJECT.class))).thenReturn(mockedTpm2BPrivate);

        when(mockedTpm.Load(nullable(TPM_HANDLE.class), nullable(TPM2B_PRIVATE.class),
                nullable(TPMT_PUBLIC.class))).thenReturn(mockedTpmHandle, null);

        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.SUCCESS);
        mockedTpm2BData.buffer = "len<10".getBytes(StandardCharsets.UTF_8);
        staticTpmHelpers.when(() -> TpmHelpers.getTpmProperty(mockedTpm, TPM_PT.INPUT_BUFFER)).thenReturn(10);
        when(mockedTpm.Create(nullable(TPM_HANDLE.class), nullable(TPMS_SENSITIVE_CREATE.class), nullable(TPMT_PUBLIC.class),
                nullable(byte[].class), nullable(TPMS_PCR_SELECTION[].class))).thenReturn(mockedCreateResponse);

        //act
        SecurityProviderException exception = assertThrows(SecurityProviderException.class,
                () -> securityProviderTPMEmulator.activateIdentityKey(testKey));
        assertEquals("hSymKey cannot be null", exception.getMessage());

        InOrder loads = inOrder(mockedTpm);
        loads.verify(mockedTpm).Load(any(TPM_HANDLE.class), eq(mockedTpm2BPrivate), nullable(TPMT_PUBLIC.class));
        loads.verify(mockedTpm).Create(any(TPM_HANDLE.class), any(TPMS_SENSITIVE_CREATE.class),
                any(TPMT_PUBLIC.class), any(byte[].class), any(TPMS_PCR_SELECTION[].class));
        loads.verify(mockedTpm).Load(any(TPM_HANDLE.class), eq(mockedCreateResponse.outPrivate),
                eq(mockedCreateResponse.outPublic));
        verify(mockedTpm, times(2)).Load(any(TPM_HANDLE.class), nullable(TPM2B_PRIVATE.class), nullable(TPMT_PUBLIC.class));
    }

    //SRS_SecurityProviderTPMEmulator_25_0027: [ This method shall throw if Encrypt Decrypt the symmetric Key fails. ]
    @Test
    public void activateIdentityKeyThrowsOnEncryptDecryptResponseNull() throws Exception
    {
        //arrange
        final byte[] testKey = "testKey".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        staticTPM2B_PUBLIC.when(() -> TPM2B_PUBLIC.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BPublic);
        staticTPM2B_DATA.when(() -> TPM2B_DATA.fromTpm(nullable(TpmBuffer.class))).thenReturn(mockedTpm2BData);
        when(mockedTpm.StartAuthSession(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class), nullable(byte[].class),
                nullable(byte[].class), nullable(TPM_SE.class), nullable(TPMT_SYM_DEF.class) ,
                nullable(TPM_ALG_ID.class))).thenReturn(mockedStartAuthSessionResponse);
        when(mockedTpm.ActivateCredential(nullable(TPM_HANDLE.class), nullable(TPM_HANDLE.class),
                nullable(TPMS_ID_OBJECT.class),
                nullable(byte[].class))).thenReturn("innerWrapKey".getBytes(StandardCharsets.UTF_8));
        when(mockedTpm.Import(nullable(TPM_HANDLE.class), nullable(byte[].class), nullable(TPMT_PUBLIC.class),
                nullable(TPM2B_PRIVATE.class), nullable(byte[].class),
                nullable(TPMT_SYM_DEF_OBJECT.class))).thenReturn(mockedTpm2BPrivate);
        when(mockedTpm.Load(nullable(TPM_HANDLE.class), nullable(TPM2B_PRIVATE.class),
                nullable(TPMT_PUBLIC.class))).thenReturn(mockedTpmHandle);
        when(mockedTpm.ReadPublic(nullable(TPM_HANDLE.class))).thenReturn(mockedReadPublicResponse);
        when(mockedTpm._getLastResponseCode()).thenReturn(TPM_RC.SUCCESS);
        mockedTpm2BData.buffer = "len<10".getBytes(StandardCharsets.UTF_8);
        staticTpmHelpers.when(() -> TpmHelpers.getTpmProperty(mockedTpm, TPM_PT.INPUT_BUFFER)).thenReturn(10);
        when(mockedTpm.Create(nullable(TPM_HANDLE.class), nullable(TPMS_SENSITIVE_CREATE.class), nullable(TPMT_PUBLIC.class),
                nullable(byte[].class), nullable(TPMS_PCR_SELECTION[].class))).thenReturn(mockedCreateResponse);
        when(mockedTpm.Load(nullable(TPM_HANDLE.class), nullable(TPM2B_PRIVATE.class),
                nullable(TPMT_PUBLIC.class))).thenReturn(mockedTpmHandle);
        when(mockedTpm.EncryptDecrypt(nullable(TPM_HANDLE.class), anyByte(), nullable(TPM_ALG_ID.class),
                nullable(byte[].class), nullable(byte[].class))).thenReturn(null);

        //act
        SecurityProviderException exception = assertThrows(SecurityProviderException.class,
                () -> securityProviderTPMEmulator.activateIdentityKey(testKey));
        assertEquals("EncryptDecryptResponse cannot be null", exception.getMessage());
    }

    //SRS_SecurityProviderTPMEmulator_25_031: [ This method shall sign the device ID data. ]
    @Test
    public void signWithIdentitySucceeds() throws Exception
    {
        TPM_ALG_ID mockedTpmAlgId = TPM_ALG_ID.SHA256;
        TPMS_SCHEME_HMAC mockedTpmsSchemeHmac = new TPMS_SCHEME_HMAC();
        TPMS_KEYEDHASH_PARMS mockedTpmsKeyedhashParms = new TPMS_KEYEDHASH_PARMS();
        //arrange
        final byte[] deviceIdData = "deviceIdData".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        TestReflection.setField(securityProviderTPMEmulator, "idKeyPub", mockedTpm2BPublic);
        mockedTpm2BPublic.publicArea = mockedTpmtPublic;
        mockedTpmtPublic.parameters = mockedTpmsKeyedhashParms;
        mockedTpmsKeyedhashParms.scheme = mockedTpmsSchemeHmac;
        mockedTpmsSchemeHmac.hashAlg = mockedTpmAlgId;
        staticTpmHelpers.when(() -> TpmHelpers.getTpmProperty(mockedTpm, TPM_PT.INPUT_BUFFER)).thenReturn(10);
        when(mockedTpm.HMAC_Start(nullable(TPM_HANDLE.class), nullable(byte[].class),
                eq(mockedTpmAlgId))).thenReturn(mockedTpmHandle);

        assertArrayEquals(SIGNATURE, securityProviderTPMEmulator.signWithIdentity(deviceIdData));
        InOrder signing = inOrder(mockedTpm);
        signing.verify(mockedTpm).HMAC_Start(any(TPM_HANDLE.class), eq(new byte[0]), eq(mockedTpmAlgId));
        signing.verify(mockedTpm).SequenceUpdate(mockedTpmHandle, Arrays.copyOfRange(deviceIdData, 0, 10));
        signing.verify(mockedTpm).SequenceComplete(eq(mockedTpmHandle),
                eq(Arrays.copyOfRange(deviceIdData, 10, deviceIdData.length)), any(TPM_HANDLE.class));
    }

    //SRS_SecurityProviderTPMEmulator_25_030: [ This method shall throw SecurityProviderException if ID KEY public was not instantiated. ]
    @Test (expected = SecurityProviderException.class)
    public void signWithIdentityThrowsOnNullIdKeyPub() throws Exception
    {
        //arrange
        final byte[] deviceIdData = "deviceIdData".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        TestReflection.setField(securityProviderTPMEmulator, "idKeyPub", null);

        securityProviderTPMEmulator.signWithIdentity(deviceIdData);
    }

    //SRS_SecurityProviderTPMEmulator_25_029: [ This method shall throw IllegalArgumentException if `deviceIdData` is null or empty. ]
    @Test (expected = IllegalArgumentException.class)
    public void signWithIdentityThrowsOnNullDeviceIdData() throws Exception
    {
        //arrange
        final byte[] deviceIdData = null;
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();

        //act
        securityProviderTPMEmulator.signWithIdentity(deviceIdData);
    }

    @Test
    public void signDataReturnsHMACOnSmallerLength() throws Exception
    {
        TPM_ALG_ID mockedTpmAlgId = TPM_ALG_ID.SHA256;
        TPMS_SCHEME_HMAC mockedTpmsSchemeHmac = new TPMS_SCHEME_HMAC();
        TPMS_KEYEDHASH_PARMS mockedTpmsKeyedhashParms = new TPMS_KEYEDHASH_PARMS();
        //arrange
        final byte[] deviceIdData = "less<10".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        TestReflection.setField(securityProviderTPMEmulator, "idKeyPub", mockedTpm2BPublic);
        mockedTpm2BPublic.publicArea = mockedTpmtPublic;
        mockedTpmtPublic.parameters = mockedTpmsKeyedhashParms;
        mockedTpmsKeyedhashParms.scheme = mockedTpmsSchemeHmac;
        mockedTpmsSchemeHmac.hashAlg = mockedTpmAlgId;
        staticTpmHelpers.when(() -> TpmHelpers.getTpmProperty(mockedTpm, TPM_PT.INPUT_BUFFER)).thenReturn(10);

        when(mockedTpm.HMAC(any(TPM_HANDLE.class), eq(deviceIdData), eq(mockedTpmAlgId))).thenReturn(SIGNATURE);
        assertArrayEquals(SIGNATURE, securityProviderTPMEmulator.signWithIdentity(deviceIdData));
        verify(mockedTpm).HMAC(any(TPM_HANDLE.class), eq(deviceIdData), eq(mockedTpmAlgId));
        verify(mockedTpm, never()).HMAC_Start(any(TPM_HANDLE.class), any(byte[].class), any(TPM_ALG_ID.class));
    }

    @Test (expected =  SecurityProviderException.class)
    public void signWithIdentityThrowsOnNullHandle() throws Exception
    {
        TPM_ALG_ID mockedTpmAlgId = TPM_ALG_ID.SHA256;
        TPMS_SCHEME_HMAC mockedTpmsSchemeHmac = new TPMS_SCHEME_HMAC();
        TPMS_KEYEDHASH_PARMS mockedTpmsKeyedhashParms = new TPMS_KEYEDHASH_PARMS();
        //arrange
        final byte[] deviceIdData = "deviceIdData".getBytes(StandardCharsets.UTF_8);
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();
        TestReflection.setField(securityProviderTPMEmulator, "idKeyPub", mockedTpm2BPublic);
        mockedTpm2BPublic.publicArea = mockedTpmtPublic;
        mockedTpmtPublic.parameters = mockedTpmsKeyedhashParms;
        mockedTpmsKeyedhashParms.scheme = mockedTpmsSchemeHmac;
        mockedTpmsSchemeHmac.hashAlg = mockedTpmAlgId;
        staticTpmHelpers.when(() -> TpmHelpers.getTpmProperty(mockedTpm, TPM_PT.INPUT_BUFFER)).thenReturn(10);
        when(mockedTpm.HMAC_Start(nullable(TPM_HANDLE.class), nullable(byte[].class), eq(mockedTpmAlgId))).thenReturn(null);

        securityProviderTPMEmulator.signWithIdentity(deviceIdData);
    }

    //SRS_SecurityProviderTPMEmulator_25_032: [ This method shall return the TPM2B_PUBLIC form of EK. ]
    @Test
    public void getEndorsementKeySucceeds() throws Exception
    {
        //arrange
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();

        //act //assert
        TestCase.assertNotNull(securityProviderTPMEmulator.getEndorsementKey());
    }

    //SRS_SecurityProviderTPMEmulator_25_033: [ This method shall return the TPM2B_PUBLIC form of SRK. ]
    @Test
    public void getStorageRootSucceeds() throws Exception
    {
        //arrange
        stubPersistentPrimary();
        SecurityProviderTPMEmulator securityProviderTPMEmulator = new SecurityProviderTPMEmulator();
        verifyPersistentPrimaries();

        //act //assert
        TestCase.assertNotNull(securityProviderTPMEmulator.getStorageRootKey());
    }
}
