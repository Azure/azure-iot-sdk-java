/*
 * Copyright (c) Microsoft. All rights reserved.
 * Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.service.auth;

import com.microsoft.azure.sdk.iot.provisioning.service.auth.ProvisioningConnectionString;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import static org.junit.Assert.*;

/**
 * Unit test for Device Provisioning Service Authentication With Shared Access Policy Key
 * 100% methods, 100% lines covered
 */
public class ServiceAuthenticationWithSharedAccessPolicyKeyTest
{
    ProvisioningConnectionString mockedProvisioningConnectionString = mock(ProvisioningConnectionString.class);

    /* Tests_SRS_SERVICE_AUTHENTICATION_WITH_SHARED_ACCESS_POLICY_KEY_21_001: [The constructor shall store the provided policyName and key.] */
    @Test
    public void constructorStoreParameters() throws Exception
    {
        // arrange
        final String policyName = "validPolicyName";
        final String key = "validKey";

        // act
        Object authenticationMethodResult = TestReflection.newInstance(com.microsoft.azure.sdk.iot.provisioning.service.auth.ServiceAuthenticationWithSharedAccessPolicyKey.class,
                new Class[] {String.class, String.class},
                policyName, key);

        // assert
        assertEquals(policyName, TestReflection.getField(authenticationMethodResult, "policyName"));
        assertEquals(key, TestReflection.getField(authenticationMethodResult, "key"));
    }

    /* Tests_SRS_SERVICE_AUTHENTICATION_WITH_SHARED_ACCESS_POLICY_KEY_21_002: [If the provided policyName is null or empty, the constructor shall throw IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNullPolicyName() throws Exception
    {
        // arrange
        final String policyName = null;
        final String key = "validKey";

        // act
        Object authenticationMethodResult = TestReflection.newInstance(com.microsoft.azure.sdk.iot.provisioning.service.auth.ServiceAuthenticationWithSharedAccessPolicyKey.class,
                new Class[] {String.class, String.class},
                policyName, key);

        // assert
    }

    /* Tests_SRS_SERVICE_AUTHENTICATION_WITH_SHARED_ACCESS_POLICY_KEY_21_002: [If the provided policyName is null or empty, the constructor shall throw IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnEmptyPolicyName() throws Exception
    {
        // arrange
        final String policyName = "";
        final String key = "validKey";

        // act
        Object authenticationMethodResult = TestReflection.newInstance(com.microsoft.azure.sdk.iot.provisioning.service.auth.ServiceAuthenticationWithSharedAccessPolicyKey.class,
                new Class[] {String.class, String.class},
                policyName, key);

        // assert
    }

    /* Tests_SRS_SERVICE_AUTHENTICATION_WITH_SHARED_ACCESS_POLICY_KEY_21_003: [If the provided key is null or empty, the constructor shall throw IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNullKey() throws Exception
    {
        // arrange
        final String policyName = "validPolicyName";
        final String key = null;

        // act
        Object authenticationMethodResult = TestReflection.newInstance(com.microsoft.azure.sdk.iot.provisioning.service.auth.ServiceAuthenticationWithSharedAccessPolicyKey.class,
                new Class[] {String.class, String.class},
                policyName, key);

        // assert
    }

    /* Tests_SRS_SERVICE_AUTHENTICATION_WITH_SHARED_ACCESS_POLICY_KEY_21_003: [If the provided key is null or empty, the constructor shall throw IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnEmptyKey() throws Exception
    {
        // arrange
        final String policyName = "validPolicyName";
        final String key = "";

        // act
        Object authenticationMethodResult = TestReflection.newInstance(com.microsoft.azure.sdk.iot.provisioning.service.auth.ServiceAuthenticationWithSharedAccessPolicyKey.class,
                new Class[] {String.class, String.class},
                policyName, key);

        // assert
    }

    /* Tests_SRS_SERVICE_AUTHENTICATION_WITH_SHARED_ACCESS_POLICY_KEY_21_004: [If the provided provisioningConnectionString is null, the populateWithAuthenticationProperties shall throw IllegalArgumentException.] */
    @Test (expected = IllegalArgumentException.class)
    public void populateThrowsOnNullConnectionString() throws Exception
    {
        // arrange
        final String policyName = "validPolicyName";
        final String key = "validKey";
        final ProvisioningConnectionString provisioningConnectionString = null;
        Object authenticationMethodResult = TestReflection.newInstance(com.microsoft.azure.sdk.iot.provisioning.service.auth.ServiceAuthenticationWithSharedAccessPolicyKey.class,
                new Class[] {String.class, String.class},
                policyName, key);

        // act
        TestReflection.invoke(
                authenticationMethodResult,
                "populateWithAuthenticationProperties",
                new Class[]{ProvisioningConnectionString.class},
                provisioningConnectionString);

        // assert
    }

    /* Tests_SRS_SERVICE_AUTHENTICATION_WITH_SHARED_ACCESS_POLICY_KEY_21_005: [The populateWithAuthenticationProperties shall save the policyName and key to the target object.] */
    @Test
    public void populateStorePolicyNameAndKey() throws Exception
    {
        // arrange
        final String policyName = "validPolicyName";
        final String key = "validKey";
        final ProvisioningConnectionString provisioningConnectionString = mockedProvisioningConnectionString;
        Object authenticationMethodResult = TestReflection.newInstance(com.microsoft.azure.sdk.iot.provisioning.service.auth.ServiceAuthenticationWithSharedAccessPolicyKey.class,
                new Class[] {String.class, String.class},
                policyName, key);

        // act
        TestReflection.invoke(
                authenticationMethodResult,
                "populateWithAuthenticationProperties",
                new Class[]{ProvisioningConnectionString.class},
                provisioningConnectionString);

        // assert

        verify(mockedProvisioningConnectionString, times(1)).setSharedAccessKeyName(policyName);
        verify(mockedProvisioningConnectionString, times(1)).setSharedAccessKey(key);
    }

    /* Tests_SRS_SERVICE_AUTHENTICATION_WITH_SHARED_ACCESS_POLICY_KEY_21_006: [The populateWithAuthenticationProperties shall set the access token to null.] */
    @Test
    public void populateSetTokenToNull() throws Exception
    {
        // arrange
        final String policyName = "validPolicyName";
        final String key = "validKey";
        final ProvisioningConnectionString provisioningConnectionString = mockedProvisioningConnectionString;
        Object authenticationMethodResult = TestReflection.newInstance(com.microsoft.azure.sdk.iot.provisioning.service.auth.ServiceAuthenticationWithSharedAccessPolicyKey.class,
                new Class[] {String.class, String.class},
                policyName, key);

        // act
        TestReflection.invoke(
                authenticationMethodResult,
                "populateWithAuthenticationProperties",
                new Class[]{ProvisioningConnectionString.class},
                provisioningConnectionString);

        // assert

        verify(mockedProvisioningConnectionString, times(1)).setSharedAccessSignature((String)null);
    }

    /* Tests_SRS_SERVICE_AUTHENTICATION_WITH_SHARED_ACCESS_POLICY_KEY_21_007: [The populateWithAuthenticationProperties shall return the populated connection string.] */
    @Test
    public void populateReturnConnectionString() throws Exception
    {
        // arrange
        final String policyName = "validPolicyName";
        final String key = "validKey";
        final ProvisioningConnectionString provisioningConnectionString = mockedProvisioningConnectionString;
        Object authenticationMethodResult = TestReflection.newInstance(com.microsoft.azure.sdk.iot.provisioning.service.auth.ServiceAuthenticationWithSharedAccessPolicyKey.class,
                new Class[] {String.class, String.class},
                policyName, key);

        // act
        ProvisioningConnectionString resultConnectionString = TestReflection.invoke(
                authenticationMethodResult,
                "populateWithAuthenticationProperties",
                new Class[]{ProvisioningConnectionString.class},
                provisioningConnectionString);

        // assert
        assertEquals(mockedProvisioningConnectionString, resultConnectionString);
    }

}
