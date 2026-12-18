// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.configs;

import com.microsoft.azure.sdk.iot.provisioning.service.configs.*;
import com.microsoft.azure.sdk.iot.provisioning.service.exceptions.ProvisioningServiceClientException;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import static org.junit.Assert.*;

/**
 * Unit tests for Device Provisioning Service IndividualEnrollment serializer
 * 100% methods, 100% lines covered
 */
public class AttestationMechanismTest
{

    private TpmAttestation mockedTpmAttestation = mock(TpmAttestation.class);

    private X509Attestation mockedX509Attestation = mock(X509Attestation.class);

    private SymmetricKeyAttestation mockedSymmetricKeyAttestation = mock(SymmetricKeyAttestation.class);

    /* SRS_ATTESTATION_MECHANISM_21_001: [The constructor shall throw IllegalArgumentException if the provided tpm is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNull() throws Exception
    {
        // arrange

        // act
        TestReflection.newInstance(AttestationMechanism.class, new Class[] {Attestation.class}, (Attestation)null);

        // assert
    }

    /* SRS_ATTESTATION_MECHANISM_21_002: [If the provided attestation is instance of TpmAttestation, the constructor shall store the provided tpm keys.] */
    /* SRS_ATTESTATION_MECHANISM_21_003: [If the provided attestation is instance of TpmAttestation, the constructor shall set the attestation type as tpm.] */
    /* SRS_ATTESTATION_MECHANISM_21_004: [If the provided attestation is instance of TpmAttestation, the constructor shall set the x508 as null.] */
    /* SRS_ATTESTATION_MECHANISM_44_014: [If the provided attestation is instance of TpmAttestation, the constructor shall set the symmetricKey as null.] */
    @Test
    public void constructorTpmSucceed() throws Exception
    {
        // arrange

        // act
        AttestationMechanism attestationMechanism = TestReflection.newInstance(AttestationMechanism.class, new Class[] {Attestation.class}, mockedTpmAttestation);

        // assert
        assertEquals("TPM", TestReflection.getField(attestationMechanism, "type").toString());
        assertNotNull(TestReflection.getField(attestationMechanism, "tpm"));
        assertNull(TestReflection.getField(attestationMechanism, "x509"));
        assertNull(TestReflection.getField(attestationMechanism, "symmetricKey"));
    }

    /* SRS_ATTESTATION_MECHANISM_21_005: [The constructor shall throw IllegalArgumentException if the provided attestation is unknown.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnUnknownAttestation() throws Exception
    {
        // arrange
        final class UnknownAttestation extends Attestation {}

        // act
        TestReflection.newInstance(AttestationMechanism.class, new Class[] {Attestation.class}, new UnknownAttestation());

        // assert
    }

    /* SRS_ATTESTATION_MECHANISM_21_006: [If the provided attestation is instance of X509Attestation, the constructor shall store the provided x509 certificates.] */
    /* SRS_ATTESTATION_MECHANISM_21_007: [If the provided attestation is instance of X509Attestation, the constructor shall set the attestation type as x509.] */
    /* SRS_ATTESTATION_MECHANISM_21_008: [If the provided attestation is instance of X509Attestation, the constructor shall set the tpm as null.] */
    /* SRS_ATTESTATION_MECHANISM_44_015: [If the provided attestation is instance of X509Attestation, the constructor shall set the symmetricKey as null.] */
    @Test
    public void constructorX509Succeed() throws Exception
    {
        // arrange

        // act
        AttestationMechanism attestationMechanism = TestReflection.newInstance(AttestationMechanism.class, new Class[] {Attestation.class}, mockedX509Attestation);

        // assert
        assertEquals("X509", TestReflection.getField(attestationMechanism, "type").toString());
        assertNotNull(TestReflection.getField(attestationMechanism, "x509"));
        assertNull(TestReflection.getField(attestationMechanism, "tpm"));
        assertNull(TestReflection.getField(attestationMechanism, "symmetricKey"));
    }

    /* SRS_ATTESTATION_MECHANISM_44_016: [If the provided attestation is instance of SymmetricKeyAttestation, the constructor shall store the provided symmetric keys.] */
    /* SRS_ATTESTATION_MECHANISM_44_017: [If the provided attestation is instance of SymmetricKeyAttestation, the constructor shall set the tpm as null.] */
    /* SRS_ATTESTATION_MECHANISM_44_018: [If the provided attestation is instance of SymmetricKeyAttestation, the constructor shall set the x509 as null.] */
    /* SRS_ATTESTATION_MECHANISM_44_019: [If the provided attestation is instance of SymmetricKeyAttestation, the constructor shall set the attestation type as SYMMETRIC_KEY.] */
    @Test
    public void constructorSymmetricKeySucceed() throws Exception
    {
        // arrange

        // act
        AttestationMechanism attestationMechanism = TestReflection.newInstance(AttestationMechanism.class, new Class[] {Attestation.class}, mockedSymmetricKeyAttestation);

        // assert
        assertEquals("SYMMETRIC_KEY", TestReflection.getField(attestationMechanism, "type").toString());
        assertNotNull(TestReflection.getField(attestationMechanism, "symmetricKey"));
        assertNull(TestReflection.getField(attestationMechanism, "tpm"));
        assertNull(TestReflection.getField(attestationMechanism, "x509"));
    }

    /* SRS_ATTESTATION_MECHANISM_21_009: [The getType shall return a AttestationMechanismType with the stored mechanism type.] */
    @Test
    public void getTypeSucceed() throws Exception
    {
        // arrange
        AttestationMechanism attestationMechanism = TestReflection.newInstance(AttestationMechanism.class, new Class[] {Attestation.class}, mockedX509Attestation);

        // act - assert
        assertEquals("X509", TestReflection.invoke(attestationMechanism, "getType").toString());
    }

    /* SRS_ATTESTATION_MECHANISM_21_010: [If the type is `tpm`, the getAttestation shall return the stored TpmAttestation.] */
    @Test
    public void getAttestationTpmSucceed() throws Exception
    {
        // arrange
        AttestationMechanism attestationMechanism = TestReflection.newInstance(AttestationMechanism.class, new Class[] {Attestation.class}, mockedTpmAttestation);

        // act - assert
        assertNotNull(TestReflection.invoke(attestationMechanism, "getAttestation"));
    }

    /* SRS_ATTESTATION_MECHANISM_21_011: [If the type is `x509`, the getAttestation shall return the stored X509Attestation.] */
    @Test
    public void getAttestationX509Succeed() throws Exception
    {
        when(mockedX509Attestation.getClientCertificates()).thenReturn(
                TestReflection.newInstance(X509Certificates.class, new Class[]{String.class, String.class}, "certificate", null));

        // arrange
        AttestationMechanism attestationMechanism = TestReflection.newInstance(AttestationMechanism.class, new Class[] {Attestation.class}, mockedX509Attestation);

        // act - assert
        assertNotNull(TestReflection.invoke(attestationMechanism, "getAttestation"));
    }

    /* SRS_ATTESTATION_MECHANISM_44_020: [If the type is `SYMMETRIC_KEY`, the getAttestation shall return the stored SymmetricKeyAttestation.] */
    @Test
    public void getAttestationSymmetricKeySucceed() throws Exception
    {
        // arrange
        AttestationMechanism attestationMechanism = TestReflection.newInstance(AttestationMechanism.class, new Class[] {Attestation.class}, mockedSymmetricKeyAttestation);

        // act - assert
        assertNotNull(TestReflection.invoke(attestationMechanism, "getAttestation"));
    }

    /* SRS_ATTESTATION_MECHANISM_21_012: [If the type is not `x509` or `tpm`, the getAttestation shall throw ProvisioningServiceClientException.] */
    @Test (expected = ProvisioningServiceClientException.class)
    public void getAttestationThrowsOnUnknownAttestation() throws Exception
    {
        // arrange
        AttestationMechanism attestationMechanism = TestReflection.newInstance(AttestationMechanism.class);

        // act
        assertEquals(mockedTpmAttestation, TestReflection.invoke(attestationMechanism, "getAttestation"));
    }


    /* SRS_ATTESTATION_MECHANISM_21_013: [The AttestationMechanism shall that an empty constructor to make GSON happy.] */
    @Test
    public void constructorSucceed() throws Exception
    {
        // arrange

        // act
        AttestationMechanism attestationMechanism = TestReflection.newInstance(AttestationMechanism.class);

        // assert
        assertEquals("NONE", TestReflection.getField(attestationMechanism, "type").toString());
        assertNull(TestReflection.getField(attestationMechanism, "x509"));
        assertNull(TestReflection.getField(attestationMechanism, "tpm"));
    }

}
