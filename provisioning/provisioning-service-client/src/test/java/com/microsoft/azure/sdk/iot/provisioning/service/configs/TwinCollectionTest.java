// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.provisioning.service.configs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import org.junit.Test;
import com.microsoft.azure.sdk.iot.test.TestReflection;
import org.mockito.MockedStatic;
import org.mockito.MockedConstruction;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import static org.mockito.AdditionalAnswers.delegatesTo;
import com.microsoft.azure.sdk.iot.provisioning.service.Helpers;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for Device Provisioning Service TwinCollection
 * 100% methods, 100% lines covered
 */
public class TwinCollectionTest
{
    private static final String VALID_KEY_NAME = "Brand";
    private static final String VALID_VALUE_NAME = "NiceCar";
    private static final Integer VERSION = 4;
    private static final Map<String, Object> PROPERTIES_SAMPLE = new HashMap<String, Object>()
    {
        {
            put(VALID_KEY_NAME, VALID_VALUE_NAME);
            put("MaxSpeed", new HashMap<String, Object>()
            {
                {
                    put("Value", 500.0);
                    put("NewValue", 300.0);
                    put("Inner1", new HashMap<String, Object>()
                    {
                        {
                            put("Inner2", "FinalInnerValue");
                        }
                    });
                }
            });
        }
    };

    private static final String JSON_SAMPLE =
            "    {  \n" +
            "      \"Brand\":\"NiceCar\",\n" +
            "      \"MaxSpeed\":{  \n" +
            "        \"Value\":500,\n" +
            "        \"NewValue\":300,\n" +
            "        \"Inner1\":{" +
            "          \"Inner2\":\"FinalInnerValue\"" +
            "        }\n" +
            "      }\n" +
            "    }\n";

    private static final String JSON_FULL_SAMPLE =
        "    {  \n" +
        "      \"Brand\":\"NiceCar\",\n" +
        "      \"MaxSpeed\":{  \n" +
        "        \"Value\":500,\n" +
        "        \"NewValue\":300,\n" +
        "        \"Inner1\":{" +
        "          \"Inner2\":\"FinalInnerValue\"" +
        "        }\n" +
        "      },\n" +
        "      \"$metadata\":{  \n" +
        "        \"$lastUpdated\":\"2017-09-21T02:07:44.238Z\",\n" +
        "        \"$lastUpdatedVersion\":1,\n" +
        "        \"Brand\":{" +
        "          \"$lastUpdated\":\"2017-08-09T02:07:44.238Z\",\n" +
        "          \"$lastUpdatedVersion\":2" +
        "        },\n" +
        "        \"MaxSpeed\":{  \n" +
        "          \"$lastUpdated\":\"2017-10-21T02:07:44.238Z\",\n" +
        "          \"$lastUpdatedVersion\":3,\n" +
        "          \"Value\":{  \n" +
        "            \"$lastUpdated\":\"2017-11-21T02:07:44.238Z\",\n" +
        "            \"$lastUpdatedVersion\":4\n" +
        "          },\n" +
        "          \"NewValue\":{  \n" +
        "            \"$lastUpdated\":\"2017-09-21T02:07:44.238Z\",\n" +
        "            \"$lastUpdatedVersion\":5\n" +
        "          },\n" +
        "          \"Inner1\":{  \n" +
        "            \"$lastUpdated\":\"2017-09-21T02:07:44.238Z\",\n" +
        "            \"$lastUpdatedVersion\":6,\n" +
        "            \"Inner2\":{  \n" +
        "              \"$lastUpdated\":\"2017-09-21T02:07:44.238Z\",\n" +
        "              \"$lastUpdatedVersion\":7\n" +
        "            }\n" +
        "          }\n" +
        "        }\n" +
        "      },\n" +
        "      \"$version\":" + VERSION + "\n" +
        "    }\n";

    /* SRS_TWIN_COLLECTION_21_001: [The constructor shall create a new instance of the super class.] */
    @Test
    public void constructorCreatesSuperSucceed() throws Exception
    {
        // arrange
        // act
        TwinCollection twinCollection = new TwinCollection();

        // assert
        assertNotNull(twinCollection);
        assertEquals(0, twinCollection.size());
    }

    /* SRS_TWIN_COLLECTION_21_002: [If the Map is null or empty, the constructor shall create a new empty instance.] */
    @Test
    public void constructorMapCreatesEmptySuperOnNullSucceed() throws Exception
    {
        // arrange
        // act
        TwinCollection twinCollection = new TwinCollection(null);

        // assert
        assertNotNull(twinCollection);
        assertEquals(0, twinCollection.size());
    }

    /* SRS_TWIN_COLLECTION_21_002: [If the Map is null or empty, the constructor shall create a new empty instance.] */
    @Test
    public void constructorMapCreatesEmptySuperOnEmptySucceed() throws Exception
    {
        // arrange
        // act
        TwinCollection twinCollection = new TwinCollection(new HashMap<>());

        // assert
        assertNotNull(twinCollection);
        assertEquals(0, twinCollection.size());
    }

    /* SRS_TWIN_COLLECTION_21_003: [The constructor shall create a new instance of the super class and add the provided Map by calling putAll.] */
    @Test
    public void constructorWithMapSucceed() throws Exception
    {
        // arrange
        final class MockedTwinCollection extends TwinCollection
        {
            private Map<? extends String, ?> mockedMap;

            @SuppressWarnings("SameParameterValue") // Since this is a constructor "map" can be passed any value.
            private MockedTwinCollection(Map<? extends String, Object> map)
            {
                super(map);
            }

            @Override
            public void putAll(Map<? extends String, ?> map)
            {
                this.mockedMap = map;
            }
        }

        // act
        MockedTwinCollection twinCollection = new MockedTwinCollection(PROPERTIES_SAMPLE);

        // assert
        assertNotNull(twinCollection.mockedMap);
    }

    /* SRS_TWIN_COLLECTION_21_004: [The putAll shall throw IllegalArgumentException if the provided Map is null, empty or invalid.] */
    @Test (expected = IllegalArgumentException.class)
    public void putAllThrowsOnNull() throws Exception
    {
        // arrange
        TwinCollection twinCollection = new TwinCollection();

        // act
        twinCollection.putAll(null);

        // assert
    }

    /* SRS_TWIN_COLLECTION_21_004: [The putAll shall throw IllegalArgumentException if the provided Map is null, empty or invalid.] */
    @Test (expected = IllegalArgumentException.class)
    public void putAllThrowsOnEmptyMap() throws Exception
    {
        // arrange
        TwinCollection twinCollection = new TwinCollection();

        // act
        twinCollection.putAll(new HashMap<>());

        // assert
    }

    /* SRS_TWIN_COLLECTION_21_005: [The putAll shall copy all entries in the provided Map to the TwinCollection.] */
    @Test
    public void putAllSucceedOn5InnerMaps() throws Exception
    {
        // arrange
        final Map<String, Object> rawMap = new HashMap<String, Object>()
        {
            {
                put(VALID_KEY_NAME, VALID_VALUE_NAME);
                put("MaxSpeed", new TwinCollection()
                {
                    {
                        put("Value", 500.0);
                        put("NewValue", 300.0);
                        put("Inner1", new TwinCollection()
                        {
                            {
                                put("Inner2", new TwinCollection()
                                {
                                    {
                                        put("Inner3", new TwinCollection()
                                        {
                                            {
                                                put("Inner4", "FinalInnerValue");
                                            }
                                        });
                                    }
                                });
                            }
                        });
                    }
                });
            }
        };
        TwinCollection twinCollection = new TwinCollection();

        // act
        twinCollection.putAll(rawMap);

        // assert
        Helpers.assertMap(twinCollection, rawMap);
    }

    /* SRS_TWIN_COLLECTION_21_006: [The put shall return the previous value of the key.] */
    @Test
    public void putReturnsPreviousValueSucceed() throws Exception
    {
        // arrange
        final Map<String, Object> rawMap = new HashMap<String, Object>()
        {
            {
                put(VALID_KEY_NAME, VALID_VALUE_NAME);
            }
        };
        TwinCollection twinCollection = new TwinCollection(rawMap);

        // act
        String lastBrand = (String)twinCollection.put(VALID_KEY_NAME, "NewNiceCar");

        // assert
        assertEquals(VALID_VALUE_NAME, lastBrand);
    }

    /* SRS_TWIN_COLLECTION_21_006: [The put shall return the previous value of the key.] */
    @Test
    public void putNoPreviousValueSucceed() throws Exception
    {
        // arrange
        TwinCollection twinCollection = new TwinCollection();

        // act
        Object lastBrand = twinCollection.put(VALID_KEY_NAME, "NewNiceCar");

        // assert
        assertNull(lastBrand);
    }

    /* SRS_TWIN_COLLECTION_21_007: [The put shall add the new pair key value to the TwinCollection.] */
    @Test
    public void putAddNewPairSucceed() throws Exception
    {
        // arrange
        TwinCollection twinCollection = new TwinCollection();

        // act
        twinCollection.put(VALID_KEY_NAME, "NewNiceCar");

        // assert
        assertEquals("NewNiceCar", twinCollection.get(VALID_KEY_NAME));
    }

    /* SRS_TWIN_COLLECTION_21_008: [If the value contains a Map, the put shall convert this map in inner TwinCollection.] */
    @Test
    public void putSucceedOn5InnerMaps() throws Exception
    {
        // arrange
        final Map<String, Object> rawMap = new HashMap<String, Object>()
        {
            {
                put("Value", 500.0);
                put("NewValue", 300.0);
                put("Inner1", new TwinCollection()
                {
                    {
                        put("Inner2", new TwinCollection()
                        {
                            {
                                put("Inner3", new TwinCollection()
                                {
                                    {
                                        put("Inner4", "FinalInnerValue");
                                    }
                                });
                            }
                        });
                    }
                });
            }
        };
        TwinCollection twinCollection = new TwinCollection();

        // act
        twinCollection.put("MaxSpeed", rawMap);

        // assert
        Object inner = twinCollection.get("MaxSpeed");
        assertTrue(inner instanceof TwinCollection);
    }

    /* SRS_TWIN_COLLECTION_21_010: [The put shall throw IllegalArgumentException if the provided key is null, empty, or invalid, or if the value is invalid.] */
    @Test (expected = IllegalArgumentException.class)
    public void putThrowsOnValueInvalidArray() throws Exception
    {
        // arrange
        TwinCollection twinCollection = new TwinCollection();

        // act
        twinCollection.put(VALID_KEY_NAME, new int[]{1,2,3});

        // assert
    }

    /* SRS_TWIN_COLLECTION_21_010: [The put shall throw IllegalArgumentException if the provided key is null, empty, or invalid, or if the value is invalid.] */
    @Test (expected = IllegalArgumentException.class)
    public void putThrowsOnValueInvalidType() throws Exception
    {
        // arrange
        final class UserType
        {
            int a = 10;
            final String b = VALID_VALUE_NAME;
        }

        TwinCollection twinCollection = new TwinCollection();

        // act
        twinCollection.put(VALID_KEY_NAME, new UserType());

        // assert
    }

    /* SRS_TWIN_COLLECTION_21_011: [The constructor shall convert the provided rawCollection in a valid TwinCollection.] */
    @Test
    public void constructor2LevelsWithoutMetadataSucceed() throws Exception
    {
        // arrange
        // act
        TwinCollection twinCollection = TestReflection.invoke(TwinCollection.class, "createFromRawCollection", PROPERTIES_SAMPLE);

        // assert
        Helpers.assertMap(twinCollection, PROPERTIES_SAMPLE);
    }

    /* SRS_TWIN_COLLECTION_21_012: [If the entity contains the key `$version`, the constructor shall set the version with the value of this entity.] */
    @Test
    public void constructor2LevelsWithVersionSucceed() throws Exception
    {
        // arrange
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().disableHtmlEscaping().create();
        TwinCollection rawMap = gson.fromJson(JSON_FULL_SAMPLE, TwinCollection.class);

        // act
        TwinCollection twinCollection = TestReflection.invoke(TwinCollection.class, "createFromRawCollection", rawMap);

        // assert
        assertEquals(TestReflection.getField(twinCollection, "version") ,VERSION);
    }

    /* SRS_TWIN_COLLECTION_21_013: [The constructor shall throw IllegalArgumentException if the entity contains the key `$version` and its value is not a integer.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructor2LevelsWithInvalidVersionFailed() throws Exception
    {
        // arrange
        final Map<String, Object> property = new HashMap<>(PROPERTIES_SAMPLE);
        property.put("$version", "invalidString");

        // act
        TestReflection.invoke(TwinCollection.class, "createFromRawCollection", property);

        // assert
    }

    /* SRS_TWIN_COLLECTION_21_014: [If the entity contains the key `$metadata`, the constructor shall create a TwinMetadata with the value of this entity.] */
    /* SRS_TWIN_COLLECTION_21_021: [The getVersion shall return a Integer with the stored version.] */
    /* SRS_TWIN_COLLECTION_21_022: [The getTwinMetadata shall return the metadata of the whole TwinCollection.] */
    /* SRS_TWIN_COLLECTION_21_023: [The getTwinMetadata shall return the metadata of the entry that correspond to the provided key.] */
    @Test
    public void constructor2LevelsWithMetadataSucceed() throws Exception
    {
        // arrange
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().disableHtmlEscaping().create();
        TwinCollection rawMap = gson.fromJson(JSON_FULL_SAMPLE, TwinCollection.class);

        // act
        TwinCollection twinCollection = TestReflection.invoke(TwinCollection.class, "createFromRawCollection", rawMap);

        // act(getters) - assert
        assertEquals(VERSION, twinCollection.getVersion());
        assertEquals(1L, (long)twinCollection.getTwinMetadata().getLastUpdatedVersion());

        assertEquals(VALID_VALUE_NAME, twinCollection.get(VALID_KEY_NAME));
        Helpers.assertDateWithError(twinCollection.getTwinMetadata(VALID_KEY_NAME).getLastUpdated(), "2017-08-09T02:07:44.238Z");
        assertEquals(2L, (long)twinCollection.getTwinMetadata(VALID_KEY_NAME).getLastUpdatedVersion());

        Helpers.assertDateWithError(twinCollection.getTwinMetadata("MaxSpeed").getLastUpdated(), "2017-10-21T02:07:44.238Z");
        assertEquals(3L, (long)twinCollection.getTwinMetadata("MaxSpeed").getLastUpdatedVersion());
        TwinCollection innerMaxSpeed = (TwinCollection) twinCollection.get("MaxSpeed");

        assertEquals(3L, (long)innerMaxSpeed.getTwinMetadata().getLastUpdatedVersion());

        assertEquals(500.0, innerMaxSpeed.get("Value"));
        Helpers.assertDateWithError(innerMaxSpeed.getTwinMetadata("Value").getLastUpdated(), "2017-11-21T02:07:44.238Z");
        assertEquals(4L, (long)innerMaxSpeed.getTwinMetadata("Value").getLastUpdatedVersion());
    }

    /* SRS_TWIN_COLLECTION_21_014: [If the entity contains the key `$metadata`, the constructor shall create a TwinMetadata with the value of this entity.] */
    @Test
    public void constructorTwinCollectionWithoutBaseMetadataSucceed() throws Exception
    {
        // arrange
        final String inconsistentJson =
                "    {  \n" +
                "      \"Brand\":\"NiceCar\",\n" +
                "      \"$metadata\":{  \n" +
                "        \"Brand\":{" +
                "          \"$lastUpdated\":\"2017-08-09T02:07:44.238Z\",\n" +
                "          \"$lastUpdatedVersion\":2" +
                "        }\n" +
                "      },\n" +
                "      \"$version\":" + VERSION + "\n" +
                "    }\n";
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().disableHtmlEscaping().create();
        TwinCollection rawMap = gson.fromJson(inconsistentJson, TwinCollection.class);

        // act
        TwinCollection twinCollection = TestReflection.invoke(TwinCollection.class, "createFromRawCollection", rawMap);

        // act(getters) - assert
        assertEquals(VERSION, twinCollection.getVersion());
        assertNull(twinCollection.getTwinMetadata());

        assertEquals(VALID_VALUE_NAME, twinCollection.get(VALID_KEY_NAME));
        Helpers.assertDateWithError(twinCollection.getTwinMetadata(VALID_KEY_NAME).getLastUpdated(), "2017-08-09T02:07:44.238Z");
        assertEquals(2L, (long)twinCollection.getTwinMetadata(VALID_KEY_NAME).getLastUpdatedVersion());
    }

    /* SRS_TWIN_COLLECTION_21_024: [The constructor shall throw IllegalArgumentException if the metadata is inconsistent with the TwinCollection.] */
    @Test (expected = IllegalArgumentException.class)
    public void constructorInconsistentMetadataFailed() throws Exception
    {
        // arrange
        final String inconsistentJson =
                "    {  \n" +
                "      \"Brand\":\"NiceCar\",\n" +
                "      \"MaxSpeed\":{  \n" +
                "        \"Value\":500,\n" +
                "        \"NewValue\":300,\n" +
                "        \"Inner1\":{" +
                "          \"Inner2\":\"FinalInnerValue\"" +
                "        }\n" +
                "      },\n" +
                "      \"$metadata\":{  \n" +
                "        \"$lastUpdated\":\"2017-09-21T02:07:44.238Z\",\n" +
                "        \"$lastUpdatedVersion\":1,\n" +
                "        \"Brand\":{" +
                "          \"$lastUpdated\":\"2017-08-09T02:07:44.238Z\",\n" +
                "          \"$lastUpdatedVersion\":2" +
                "        },\n" +
                "        \"MaxSpeed\":{  \n" +
                "          \"$lastUpdated\":\"2017-10-21T02:07:44.238Z\",\n" +
                "          \"$lastUpdatedVersion\":3,\n" +
                "          \"Value\":{  \n" +
                "            \"$lastUpdated\":\"2017-11-21T02:07:44.238Z\",\n" +
                "            \"$lastUpdatedVersion\":4\n" +
                "          },\n" +
                "          \"WrongEntity\":{  \n" +
                "            \"$lastUpdated\":\"2017-09-21T02:07:44.238Z\",\n" +
                "            \"$lastUpdatedVersion\":5\n" +
                "          },\n" +
                "          \"Inner1\":{  \n" +
                "            \"$lastUpdated\":\"2017-09-21T02:07:44.238Z\",\n" +
                "            \"$lastUpdatedVersion\":6,\n" +
                "            \"Inner2\":{  \n" +
                "              \"$lastUpdated\":\"2017-09-21T02:07:44.238Z\",\n" +
                "              \"$lastUpdatedVersion\":7\n" +
                "            }\n" +
                "          }\n" +
                "        }\n" +
                "      },\n" +
                "      \"$version\":" + VERSION + "\n" +
                "    }\n";
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().disableHtmlEscaping().create();
        TwinCollection rawMap = gson.fromJson(inconsistentJson, TwinCollection.class);

        // act
        TestReflection.invoke(TwinCollection.class, "createFromRawCollection", rawMap);

        // assert
    }

    /* SRS_TWIN_COLLECTION_21_016: [The toJsonElement shall return a JsonElement with the information in this class in a JSON format.] */
    @Test
    public void toJsonElementSerializeSucceed() throws Exception
    {
        // arrange
        final TwinCollection twinCollection = new TwinCollection()
        {
            {
                put(VALID_KEY_NAME, VALID_VALUE_NAME);
                put("MaxSpeed", new TwinCollection()
                {
                    {
                        put("Value", 500.0);
                        put("NewValue", 300.0);
                        put("Inner1", new TwinCollection()
                        {
                            {
                                put("Inner2", "FinalInnerValue");
                            }
                        });
                    }
                });
            }
        };

        // act
        JsonElement jsonElement = twinCollection.toJsonElement();

        // assert
        Helpers.assertJson(jsonElement.toString(), JSON_SAMPLE);
    }

    /* SRS_TWIN_COLLECTION_21_017: [The toJsonElement shall not include any metadata in the returned JsonElement.] */
    @Test
    public void toJsonElementNotIncludeMetadataOrVersion() throws Exception
    {
        // arrange
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().disableHtmlEscaping().create();
        TwinCollection rawMap = gson.fromJson(JSON_FULL_SAMPLE, TwinCollection.class);
        TwinCollection twinCollection = TestReflection.invoke(TwinCollection.class, "createFromRawCollection", rawMap);

        // act
        JsonElement jsonElement = twinCollection.toJsonElement();

        // assert
        Helpers.assertJson(jsonElement.toString(), JSON_SAMPLE);
    }

    /* SRS_TWIN_COLLECTION_21_018: [The toJsonElementWithMetadata shall return a JsonElement with the information in this class in a JSON format.] */
    @Test
    public void toJsonElementWithMetadataIncludeMetadataOrVersion() throws Exception
    {
        // arrange
        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().disableHtmlEscaping().create();
        TwinCollection rawMap = gson.fromJson(JSON_FULL_SAMPLE, TwinCollection.class);
        TwinCollection twinCollection = TestReflection.invoke(TwinCollection.class, "createFromRawCollection", rawMap);

        // act
        JsonElement jsonElement = TestReflection.invoke(twinCollection, "toJsonElementWithMetadata");

        // assert
        Helpers.assertJson(jsonElement.toString(), JSON_FULL_SAMPLE);
    }

    /* SRS_TWIN_COLLECTION_21_019: [If version is not null, the toJsonElementWithMetadata shall include the $version in the returned jsonElement.] */
    /* SRS_TWIN_COLLECTION_21_020: [If twinMetadata is not null, the toJsonElementWithMetadata shall include the $metadata in the returned jsonElement.] */
    @Test
    public void toJsonElementWithMetadataIgnoreEmptyMetadataAndVersion() throws Exception
    {
        // arrange
        TwinCollection twinCollection = new TwinCollection(PROPERTIES_SAMPLE);

        // act
        JsonElement jsonElement = TestReflection.invoke(twinCollection, "toJsonElementWithMetadata");

        // assert
        Helpers.assertJson(jsonElement.toString(), JSON_SAMPLE);
    }

    /* Tests_SRS_TWIN_COLLECTION_34_028: [The put shall not validate the map if the provided key is a metadata tag, or a version tag.] */
    @Test
    public void putDoesNotThrowOn6InnerMapsIfHighestLevelIsMetaData() throws Exception
    {
        final ParserUtility mockedParserUtility = mock(ParserUtility.class);
        final JsonElement mockedJsonElement = mock(JsonElement.class);

        // arrange
        final Map<String, Object> rawMap = new HashMap<String, Object>()
        {
            {
                put(VALID_KEY_NAME, VALID_VALUE_NAME);
                put("MaxSpeed", new TwinCollection()
                {
                    {
                        put("Value", 500.0);
                        put("NewValue", 300.0);
                        put("Inner1", new TwinCollection()
                        {
                            {
                                put("Inner2", new TwinCollection()
                                {
                                    {
                                        put("Inner3", new TwinCollection()
                                        {
                                            {
                                                put("Inner4", new TwinCollection()
                                                {
                                                    {
                                                        put("Inner5", "FinalInnerValue");
                                                    }
                                                });
                                            }
                                        });
                                    }
                                });
                            }
                        });
                    }
                });
            }
        };
        final TwinCollection twinCollection = new TwinCollection();

        // act
        twinCollection.put(TestReflection.getField(TwinCollection.class, "METADATA_TAG").toString(), rawMap);

        // assert


        try (MockedStatic<ParserUtility> staticParserUtility = mockStatic(ParserUtility.class))
        {

        staticParserUtility.verify(() -> ParserUtility.validateMap(twinCollection), times(0));

        }
}

    /* Tests_SRS_TWIN_COLLECTION_34_028: [The put shall not validate the map if the provided key is a metadata tag, or a version tag.] */
    @Test
    public void putDoesNotThrowOn6InnerMapsIfHighestLevelIsVersion() throws Exception
    {
        final ParserUtility mockedParserUtility = mock(ParserUtility.class);
        final JsonElement mockedJsonElement = mock(JsonElement.class);

        // arrange
        final Map<String, Object> rawMap = new HashMap<String, Object>()
        {
            {
                put(VALID_KEY_NAME, VALID_VALUE_NAME);
                put("MaxSpeed", new TwinCollection()
                {
                    {
                        put("Value", 500.0);
                        put("NewValue", 300.0);
                        put("Inner1", new TwinCollection()
                        {
                            {
                                put("Inner2", new TwinCollection()
                                {
                                    {
                                        put("Inner3", new TwinCollection()
                                        {
                                            {
                                                put("Inner4", new TwinCollection()
                                                {
                                                    {
                                                        put("Inner5", "FinalInnerValue");
                                                    }
                                                });
                                            }
                                        });
                                    }
                                });
                            }
                        });
                    }
                });
            }
        };
        final TwinCollection twinCollection = new TwinCollection();

        // act
        twinCollection.put(TestReflection.getField(TwinCollection.class, "VERSION_TAG").toString(), rawMap);

        // assert


        try (MockedStatic<ParserUtility> staticParserUtility = mockStatic(ParserUtility.class))
        {

        staticParserUtility.verify(() -> ParserUtility.validateMap(twinCollection), times(0));

        }
}
}
