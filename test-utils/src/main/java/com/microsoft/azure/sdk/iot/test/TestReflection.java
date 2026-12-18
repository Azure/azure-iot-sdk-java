// Copyright (c) Microsoft. All rights reserved.
// Licensed under the MIT license. See LICENSE file in the project root for full license information.

package com.microsoft.azure.sdk.iot.test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Reflection support for testing non-public SDK implementation details. */
public final class TestReflection
{
    private TestReflection()
    {
    }

    @SuppressWarnings("unchecked")
    public static <T> T getField(Object target, String name)
    {
        try
        {
            Field field = field(target, name, null);
            return (T) field.get(instance(target));
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalArgumentException(e);
        }
    }

    public static <T> T getField(Object target, Class<T> type)
    {
        try
        {
            return type.cast(field(target, null, type).get(instance(target)));
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalArgumentException(e);
        }
    }

    public static void setField(Object target, String name, Object value)
    {
        try
        {
            field(target, name, null).set(instance(target), value);
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalArgumentException(e);
        }
    }

    public static void setField(Object target, Object value)
    {
        if (value == null)
        {
            throw new IllegalArgumentException("A field name is required for a null value");
        }
        try
        {
            field(target, null, value.getClass()).set(instance(target), value);
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalArgumentException(e);
        }
    }

    public static <T> T invoke(Object target, String name, Object... arguments)
    {
        return invoke(target, name, types(arguments), values(arguments));
    }

    @SuppressWarnings("unchecked")
    public static <T> T invoke(Object target, String name, Class<?>[] types, Object... arguments)
    {
        List<Method> methods = new ArrayList<>();
        for (Class<?> type = type(target); type != null; type = type.getSuperclass())
        {
            for (Method method : type.getDeclaredMethods())
            {
                if (method.getName().equals(name) && !method.isBridge()
                    && (!(target instanceof Class<?>) || Modifier.isStatic(method.getModifiers())))
                {
                    methods.add(method);
                }
            }
        }
        Method method = matching(methods, types);
        try
        {
            method.setAccessible(true);
            return (T) method.invoke(instance(target), arguments);
        }
        catch (InvocationTargetException e)
        {
            return rethrow(e.getCause());
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalArgumentException(e);
        }
    }

    public static <T> T newInstance(Class<T> type, Object... arguments)
    {
        return newInstance(type, types(arguments), values(arguments));
    }

    @SuppressWarnings("unchecked")
    public static <T> T newInstance(Class<T> type, Class<?>[] types, Object... arguments)
    {
        Constructor<?> constructor = matching(Arrays.asList(type.getDeclaredConstructors()), types);
        try
        {
            constructor.setAccessible(true);
            return (T) constructor.newInstance(arguments);
        }
        catch (InvocationTargetException e)
        {
            return rethrow(e.getCause());
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalArgumentException(e);
        }
    }

    public static <T> T newInstance(String className, Object... arguments)
    {
        try
        {
            @SuppressWarnings("unchecked")
            Class<T> type = (Class<T>) Class.forName(className);
            return newInstance(type, arguments);
        }
        catch (ClassNotFoundException e)
        {
            throw new IllegalArgumentException(e);
        }
    }

    public static <T> T newInstance(String className, Class<?>[] types, Object... arguments)
    {
        try
        {
            @SuppressWarnings("unchecked")
            Class<T> type = (Class<T>) Class.forName(className);
            return newInstance(type, types, arguments);
        }
        catch (ClassNotFoundException e)
        {
            throw new IllegalArgumentException(e);
        }
    }

    public static <T> T newInnerInstance(String name, Object enclosing, Object... arguments)
    {
        Object[] allArguments = new Object[arguments.length + 1];
        allArguments[0] = enclosing;
        System.arraycopy(arguments, 0, allArguments, 1, arguments.length);
        for (Class<?> inner : enclosing.getClass().getDeclaredClasses())
        {
            if (inner.getSimpleName().equals(name))
            {
                @SuppressWarnings("unchecked")
                Class<T> type = (Class<T>) inner;
                return newInstance(type, allArguments);
            }
        }
        throw new IllegalArgumentException("No inner class: " + name);
    }

    private static Field field(Object target, String name, Class<?> fieldType)
    {
        for (Class<?> type = type(target); type != null; type = type.getSuperclass())
        {
            for (Field field : type.getDeclaredFields())
            {
                if ((name != null ? field.getName().equals(name) : field.getType().isAssignableFrom(fieldType))
                    && (!(target instanceof Class<?>) || Modifier.isStatic(field.getModifiers())))
                {
                    field.setAccessible(true);
                    return field;
                }
            }
        }
        throw new IllegalArgumentException("No matching field: " + name);
    }

    private static Class<?> type(Object target)
    {
        return target instanceof Class<?> ? (Class<?>) target : target.getClass();
    }

    private static Object instance(Object target)
    {
        return target instanceof Class<?> ? null : target;
    }

    private static Class<?>[] types(Object[] arguments)
    {
        Class<?>[] types = new Class<?>[arguments.length];
        for (int i = 0; i < arguments.length; i++)
        {
            Object argument = arguments[i];
            types[i] = argument instanceof Class<?> ? (Class<?>) argument
                : argument == null ? null : argument.getClass();
        }
        return types;
    }

    private static Object[] values(Object[] arguments)
    {
        Object[] values = arguments.clone();
        for (int i = 0; i < values.length; i++)
        {
            if (values[i] instanceof Class<?>)
            {
                values[i] = null;
            }
        }
        return values;
    }

    private static <T extends Executable> T matching(List<T> candidates, Class<?>[] types)
    {
        T best = null;
        int bestScore = -1;
        for (T candidate : candidates)
        {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length != types.length)
            {
                continue;
            }
            int score = 0;
            for (int i = 0; i < types.length; i++)
            {
                if (types[i] == null ? parameters[i].isPrimitive()
                    : !boxed(parameters[i]).isAssignableFrom(boxed(types[i])))
                {
                    score = -1;
                    break;
                }
                score += types[i] == parameters[i] ? 2 : 1;
            }
            if (score > bestScore)
            {
                best = candidate;
                bestScore = score;
            }
        }
        if (best == null)
        {
            throw new IllegalArgumentException("No matching method or constructor for " + Arrays.toString(types));
        }
        return best;
    }

    private static Class<?> boxed(Class<?> type)
    {
        if (!type.isPrimitive())
        {
            return type;
        }
        if (type == boolean.class) { return Boolean.class; }
        if (type == byte.class) { return Byte.class; }
        if (type == short.class) { return Short.class; }
        if (type == int.class) { return Integer.class; }
        if (type == long.class) { return Long.class; }
        if (type == float.class) { return Float.class; }
        if (type == double.class) { return Double.class; }
        if (type == char.class) { return Character.class; }
        return Void.class;
    }

    @SuppressWarnings("unchecked")
    private static <T, E extends Throwable> T rethrow(Throwable cause) throws E
    {
        throw (E) cause;
    }
}
