// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.configs;


import com.microsoft.azure.sdk.iot.provisioning.service.configs.X509CAReferences;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import static org.junit.Assert.*;

/**
 * Unit tests for Device Provisioning Service X509 CA references
 * 100% methods, 100% lines covered
 */
public class X509CAReferencesTest
{
    private static final String CA_REFERENCE_STRING = "validCAReference";

    /* SRS_X509_CAREFERENCE_21_002: [The constructor shall store the primary and secondary CA references.] */
    @Test
    public void constructorSucceedOnValidPrimaryWithoutSecondary() throws Exception
    {
        // arrange
        // act
        X509CAReferences x509CAReferences = TestReflection.newInstance(X509CAReferences.class, new Class[] {String.class, String.class},CA_REFERENCE_STRING, null);

        // assert
        assertEquals(CA_REFERENCE_STRING, TestReflection.getField(x509CAReferences, "primary"));
        assertNull(TestReflection.getField(x509CAReferences, "secondary"));
    }

    /* SRS_X509_CAREFERENCE_21_002: [The constructor shall store the primary and secondary CA references.] */
    @Test
    public void constructorSucceedOnValidPrimaryAndSecondary() throws Exception
    {
        // arrange
        // act
        X509CAReferences x509CAReferences = TestReflection.newInstance(X509CAReferences.class, new Class[] {String.class, String.class},CA_REFERENCE_STRING, CA_REFERENCE_STRING);

        // assert
        assertEquals(CA_REFERENCE_STRING, TestReflection.getField(x509CAReferences, "primary"));
        assertEquals(CA_REFERENCE_STRING, TestReflection.getField(x509CAReferences, "secondary"));
    }

    /* SRS_X509_CAREFERENCE_21_004: [The constructor shall create a copy of the primary and secondary CA references and store it.] */
    @Test
    public void constructorCopySucceedOnValidPrimaryAndSecondary() throws Exception
    {
        // arrange
        X509CAReferences x509CAReferencesOld = TestReflection.newInstance(X509CAReferences.class, new Class[] {String.class, String.class},CA_REFERENCE_STRING, CA_REFERENCE_STRING);

        // act
        X509CAReferences x509CAReferences = new X509CAReferences(x509CAReferencesOld);

        // assert
        assertEquals(CA_REFERENCE_STRING, TestReflection.getField(x509CAReferences, "primary"));
        assertEquals(CA_REFERENCE_STRING, TestReflection.getField(x509CAReferences, "secondary"));
    }

    /* SRS_X509_CAREFERENCE_21_005: [The getPrimary shall return the stored primary.] */
    /* SRS_X509_CAREFERENCE_21_006: [The getSecondary shall return the stored secondary.] */
    @Test
    public void gettersSucceed() throws Exception
    {
        // arrange
        X509CAReferences x509CAReferences = TestReflection.newInstance(X509CAReferences.class, new Class[] {String.class, String.class},CA_REFERENCE_STRING, CA_REFERENCE_STRING);

        // act - assert
        assertEquals(CA_REFERENCE_STRING, x509CAReferences.getPrimary());
        assertEquals(CA_REFERENCE_STRING, x509CAReferences.getSecondary());
    }

    /* SRS_X509_CAREFERENCE_21_007: [The X509CAReferences shall provide an empty constructor to make GSON happy.] */
    @Test
    public void constructorSucceed() throws Exception
    {
        // act
        X509CAReferences x509CAReferences = TestReflection.newInstance(X509CAReferences.class);

        // assert
        assertNotNull(x509CAReferences);
    }
}
