/*
 * Copyright (c) Microsoft. All rights reserved.
 * Licensed under the MIT license. See LICENSE file in the project root for full license information.
 */

package com.microsoft.azure.sdk.iot.provisioning.service.auth;

import com.microsoft.azure.sdk.iot.provisioning.service.auth.ProvisioningConnectionString;
import com.microsoft.azure.sdk.iot.provisioning.service.auth.ProvisioningConnectionStringBuilder;
import com.microsoft.azure.sdk.iot.provisioning.service.auth.ProvisioningSasToken;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.apache.commons.codec.binary.Base64.decodeBase64;
import static org.apache.commons.codec.binary.Base64.encodeBase64String;
import static org.junit.Assert.assertTrue;

/**
 * Unit test for Provisioning Service SasToken
 * 100% methods, 100% lines covered
 */
public class ProvisioningServiceSasTokenTest
{
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_001: [The constructor shall throw IllegalArgumentException if the input object is null]
    @Test (expected = IllegalArgumentException.class)
    public void constructorThrowsOnNullConnectionString() throws Exception
    {
        // Arrange
        ProvisioningConnectionString provisioningConnectionString = null;
        // Act
        ProvisioningSasToken provisioningServiceSasToken = new ProvisioningSasToken(provisioningConnectionString);
    }

    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_002: [The constructor shall create a target uri from the url encoded host name)]
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_003: [The constructor shall create a string to sign by concatenating the target uri and the expiry time string]
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_004: [The constructor shall create a key from the shared access key signing with HmacSHA256]
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_005: [The constructor shall compute the final signature by url encoding the signed key]
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_006: [The constructor shall concatenate the target uri, the signature, the expiry time and the key name using the format: "SharedAccessSignature sr=%s&sig=%s&se=%s&skn=%s"]
    @Test
    public void constructorSucceeded() throws Exception
    {
        String hostName = "HOSTNAME.b.c.d";
        String keyName = "ACCESSKEYNAME";
        String key = encodeBase64String("key".getBytes(StandardCharsets.UTF_8));
        ProvisioningConnectionString connection = ProvisioningConnectionStringBuilder.createConnectionString(
                "HostName=" + hostName + ";SharedAccessKeyName=" + keyName + ";SharedAccessKey=" + key);
        long before = System.currentTimeMillis() / 1000;
        ProvisioningSasToken token = new ProvisioningSasToken(connection);
        long after = System.currentTimeMillis() / 1000;
        long expiry = TestReflection.getField(token, "expiryTime");
        long validity = TestReflection.getField(ProvisioningSasToken.class, "TOKEN_VALID_SECONDS");
        assertTrue(expiry >= before + validity && expiry <= after + validity);
        String target = URLEncoder.encode(hostName.toLowerCase(), "UTF-8");
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(decodeBase64(key), "HmacSHA256"));
        String signature = URLEncoder.encode(encodeBase64String(
                mac.doFinal((target + "\n" + expiry).getBytes(StandardCharsets.UTF_8))), "UTF-8");
        assertEquals("SharedAccessSignature sr=" + target + "&sig=" + signature + "&se=" + expiry
                + "&skn=" + keyName, token.toString());
    }

    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_002: [The constructor shall create a target uri from the url encoded host name)]
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_003: [The constructor shall create a string to sign by concatenating the target uri and the expiry time string (one year)]
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_004: [The constructor shall create a key from the shared access key signing with HmacSHA256]
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_005: [The constructor shall compute the final signature by url encoding the signed key]
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_006: [The constructor shall concatenate the target uri, the signature, the expiry time and the key name using the format: "SharedAccessSignature sr=%s&sig=%s&se=%s&skn=%s"]
    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_008: [The function shall return with the generated token]
    @Test
    public void constructorCheckFormatSucceeded() throws Exception
    {
        // Arrange
        String deviceProvisioningServiceName = "b.c.d";
        String hostName = "HOSTNAME." + deviceProvisioningServiceName;
        String sharedAccessKeyName = "ACCESSKEYNAME";
        String policyName = "SharedAccessKey";
        String sharedAccessKey = encodeBase64String("key".getBytes(StandardCharsets.UTF_8));
        String connectionString = "HostName=" + hostName + ";SharedAccessKeyName=" + sharedAccessKeyName + ";" + policyName + "=" + sharedAccessKey;
        ProvisioningConnectionString provisioningConnectionString = ProvisioningConnectionStringBuilder.createConnectionString(connectionString);

        // Act
        ProvisioningSasToken provisioningServiceSasToken = new ProvisioningSasToken(provisioningConnectionString);
        String token = provisioningServiceSasToken.toString();

        // Assert
        assertTrue(token.contains("SharedAccessSignature sr=hostname.b.c.d&sig="));
        assertTrue(token.contains("&se="));
        assertTrue(token.contains("&skn=ACCESSKEYNAME"));
    }

    // Tests_SRS_PROVISIONING_SERVICE_SASTOKEN_12_007: [The constructor shall throw Exception if building the token failed]
    @Test (expected = Exception.class)
    public void constructorThrowsOnBuildToken() throws Exception
    {
        // Arrange
        String deviceProvisioningServiceName = "b.c.d";
        String hostName = "HOSTNAME." + deviceProvisioningServiceName;
        String sharedAccessKeyName = "ACCESSKEYNAME";
        String policyName = "SharedAccessKey";
        String sharedAccessKey = encodeBase64String("key".getBytes(StandardCharsets.UTF_8));
        String connectionString = "HostName=" + hostName + ";SharedAccessKeyName=" + sharedAccessKeyName + ";" + policyName + "=" + sharedAccessKey;

        // Act
        ProvisioningConnectionString provisioningConnectionString = ProvisioningConnectionStringBuilder.createConnectionString(connectionString);
        TestReflection.setField(provisioningConnectionString, "hostName", null);
        ProvisioningSasToken provisioningServiceSasToken = new ProvisioningSasToken(provisioningConnectionString);
    }
}
