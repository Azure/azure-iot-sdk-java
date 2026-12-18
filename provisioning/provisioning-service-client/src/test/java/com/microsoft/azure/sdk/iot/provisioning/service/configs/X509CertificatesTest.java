// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.configs;

import com.microsoft.azure.sdk.iot.provisioning.service.configs.X509CertificateWithInfo;
import com.microsoft.azure.sdk.iot.provisioning.service.configs.X509Certificates;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import static org.junit.Assert.*;

/**
 * Unit tests for Device Provisioning Service X509 certificates
 * 100% methods, 100% lines covered
 */
public class X509CertificatesTest
{
    //PEM encoded representation of the public key certificate
    private static final String PUBLIC_CERTIFICATE_STRING =
            "-----BEGIN CERTIFICATE-----\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX\n" +
            "-----END CERTIFICATE-----\n";

    /* SRS_X509_CERTIFICATES_21_001: [The constructor shall throw IllegalArgumentException if the primary certificate is null or empty.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnPrimaryNull() throws Exception
    {
        // arrange
        // act
        TestReflection.newInstance(X509Certificates.class, new Class[] {String.class, String.class},null, null);
        // assert
    }

    /* SRS_X509_CERTIFICATES_21_002: [The constructor shall create a new instance of the X509CertificateWithInfo using the provided primary certificate, and store is as the primary Certificate.] */
    /* SRS_X509_CERTIFICATES_21_003: [If the secondary certificate is not null or empty, the constructor shall create a new instance of the X509CertificateWithInfo using the provided secondary certificate, and store it as the secondary Certificate.] */
    @Test
    public void constructorStorePrimaryCertSucceed() throws Exception
    {
        final X509CertificateWithInfo mockedX509CertificateWithInfo = mock(X509CertificateWithInfo.class);

        // arrange

        java.util.List<MockedConstruction.Context> constructedX509CertificateWithInfoContexts = new java.util.ArrayList<>();
        try (MockedConstruction<X509CertificateWithInfo> constructedX509CertificateWithInfo = mockConstruction(X509CertificateWithInfo.class, withSettings().defaultAnswer(delegatesTo(mockedX509CertificateWithInfo)), (created, context) -> constructedX509CertificateWithInfoContexts.add(context)))
        {



        try
        {


        // act
        X509Certificates x509Certificates = TestReflection.newInstance(X509Certificates.class, new Class[] {String.class, String.class},PUBLIC_CERTIFICATE_STRING, null);

        // assert
        assertNotNull(TestReflection.getField(x509Certificates, "primary"));
        assertNull(TestReflection.getField(x509Certificates, "secondary"));

        }
        finally
        {
            assertEquals(1L, constructedX509CertificateWithInfoContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), PUBLIC_CERTIFICATE_STRING)).count());
        }

        }
}

    /* SRS_X509_CERTIFICATES_21_003: [If the secondary certificate is not null or empty, the constructor shall create a new instance of the X509CertificateWithInfo using the provided secondary certificate, and store it as the secondary Certificate.] */
    @Test
    public void constructorStorePrimaryAndSecondaryCertsSucceed() throws Exception
    {
        final X509CertificateWithInfo mockedX509CertificateWithInfo = mock(X509CertificateWithInfo.class);

        // arrange

        java.util.List<MockedConstruction.Context> constructedX509CertificateWithInfoContexts = new java.util.ArrayList<>();
        try (MockedConstruction<X509CertificateWithInfo> constructedX509CertificateWithInfo = mockConstruction(X509CertificateWithInfo.class, withSettings().defaultAnswer(delegatesTo(mockedX509CertificateWithInfo)), (created, context) -> constructedX509CertificateWithInfoContexts.add(context)))
        {



        try
        {


        // act
        X509Certificates x509Certificates = TestReflection.newInstance(X509Certificates.class, new Class[] {String.class, String.class},PUBLIC_CERTIFICATE_STRING, PUBLIC_CERTIFICATE_STRING);

        // assert
        assertNotNull(TestReflection.getField(x509Certificates, "primary"));
        assertNotNull(TestReflection.getField(x509Certificates, "secondary"));

        }
        finally
        {
            assertEquals(2L, constructedX509CertificateWithInfoContexts.stream().filter(context -> context.arguments().size() == 1 && java.util.Objects.deepEquals(context.arguments().get(0), PUBLIC_CERTIFICATE_STRING)).count());
        }

        }
}

    /* SRS_X509_CERTIFICATES_21_004: [The constructor shall throw IllegalArgumentException if the provide X509Certificates is null or if its primary certificate is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorCopyThrowsOnNull() throws Exception
    {
        // arrange
        // act
        new X509Certificates(null);

        // assert
    }

    /* SRS_X509_CERTIFICATES_21_004: [The constructor shall throw IllegalArgumentException if the provide X509Certificates is null or if its primary certificate is null.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorCopyThrowsOnPrimaryCertNull() throws Exception
    {
        // arrange
        X509Certificates x509Certificates = TestReflection.newInstance(X509Certificates.class);

        // act
        new X509Certificates(x509Certificates);

        // assert
    }

    /* SRS_X509_CERTIFICATES_21_005: [The constructor shall create a new instance of X509CertificateWithInfo using the primary certificate on the provided x509Certificates.] */
    /* SRS_X509_CERTIFICATES_21_006: [If the secondary certificate is not null, the constructor shall create a new instance of the X509CertificateWithInfo using the provided secondary certificate, and store it as the secondary Certificate.] */
    @Test
    public void constructorCopiesPrimaryCertSucceed() throws Exception
    {
        final X509CertificateWithInfo mockedX509CertificateWithInfo = mock(X509CertificateWithInfo.class);

        // arrange
        X509Certificates x509Certificates = TestReflection.newInstance(X509Certificates.class, new Class[] {String.class, String.class},PUBLIC_CERTIFICATE_STRING, null);


        java.util.List<MockedConstruction.Context> constructedX509CertificateWithInfoContexts = new java.util.ArrayList<>();
        try (MockedConstruction<X509CertificateWithInfo> constructedX509CertificateWithInfo = mockConstruction(X509CertificateWithInfo.class, (created, context) -> constructedX509CertificateWithInfoContexts.add(context)))
        {

        // act
        X509Certificates x509CertificatesCopy = new X509Certificates(x509Certificates);

        // assert
        assertNotNull(TestReflection.getField(x509CertificatesCopy, "primary"));
        assertNull(TestReflection.getField(x509CertificatesCopy, "secondary"));

        assertEquals(1L, constructedX509CertificateWithInfoContexts.stream().filter(context -> context.arguments().size() == 1).count());

        }
}

    /* SRS_X509_CERTIFICATES_21_006: [If the secondary certificate is not null, the constructor shall create a new instance of the X509CertificateWithInfo using the provided secondary certificate, and store it as the secondary Certificate.] */
    @Test
    public void constructorCopiesPrimaryAndSecondaryCertsSucceed() throws Exception
    {
        final X509CertificateWithInfo mockedX509CertificateWithInfo = mock(X509CertificateWithInfo.class);

        // arrange
        X509Certificates x509Certificates = TestReflection.newInstance(X509Certificates.class, new Class[] {String.class, String.class},PUBLIC_CERTIFICATE_STRING, PUBLIC_CERTIFICATE_STRING);


        java.util.List<MockedConstruction.Context> constructedX509CertificateWithInfoContexts = new java.util.ArrayList<>();
        try (MockedConstruction<X509CertificateWithInfo> constructedX509CertificateWithInfo = mockConstruction(X509CertificateWithInfo.class, (created, context) -> constructedX509CertificateWithInfoContexts.add(context)))
        {

        // act
        X509Certificates x509CertificatesCopy = new X509Certificates(x509Certificates);

        // assert
        assertNotNull(TestReflection.getField(x509CertificatesCopy, "primary"));
        assertNotNull(TestReflection.getField(x509CertificatesCopy, "secondary"));

        assertEquals(2L, constructedX509CertificateWithInfoContexts.stream().filter(context -> context.arguments().size() == 1).count());

        }
}

    /* SRS_X509_CERTIFICATES_21_007: [The getPrimary shall return the stored primary.] */
    /* SRS_X509_CERTIFICATES_21_008: [The getSecondary shall return the stored secondary.] */
    @Test
    public void gettersSucceed() throws Exception
    {
        final X509CertificateWithInfo mockedX509CertificateWithInfo = mock(X509CertificateWithInfo.class);

        // arrange
        X509Certificates x509Certificates = TestReflection.newInstance(X509Certificates.class, new Class[] {String.class, String.class},PUBLIC_CERTIFICATE_STRING, PUBLIC_CERTIFICATE_STRING);

        // act - assert
        assertNotNull(x509Certificates.getPrimary());
        assertNotNull(x509Certificates.getSecondary());
    }

    /* SRS_X509_CERTIFICATES_21_009: [The X509Certificates shall provide an empty constructor to make GSON happy.] */
    @Test
    public void emptyConstructorSucceed() throws Exception
    {
        // arrange
        // act
        X509Certificates x509Certificates = TestReflection.newInstance(X509Certificates.class);

        // assert
        assertNotNull(x509Certificates);
    }
}
