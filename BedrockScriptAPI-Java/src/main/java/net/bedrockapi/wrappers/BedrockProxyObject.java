package net.bedrockapi.wrappers;

import org.graalvm.polyglot.proxy.ProxyObject;
import org.graalvm.polyglot.proxy.ProxyExecutable;
import org.graalvm.polyglot.HostAccess;
import org.graalvm.polyglot.Value;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.List;
import java.util.ArrayList;

public class BedrockProxyObject implements ProxyObject {

    @Override
    public Object getMember(String key) {
        try {
            Field field = this.getClass().getField(key);
            if (field.isAnnotationPresent(HostAccess.Export.class)) {
                return field.get(this);
            }
        } catch (Exception e) {}

        String getterName = "get" + Character.toUpperCase(key.charAt(0)) + key.substring(1);
        try {
            Method method = this.getClass().getMethod(getterName);
            if (method.isAnnotationPresent(HostAccess.Export.class) && method.getParameterCount() == 0) {
                return method.invoke(this);
            }
        } catch (Exception e) {}

        String isGetterName = "getIs" + Character.toUpperCase(key.charAt(0)) + key.substring(1);
        if (key.startsWith("is")) {
            isGetterName = "get" + Character.toUpperCase(key.charAt(0)) + key.substring(1);
        }
        try {
            Method method = this.getClass().getMethod(isGetterName);
            if (method.isAnnotationPresent(HostAccess.Export.class) && method.getParameterCount() == 0) {
                return method.invoke(this);
            }
        } catch (Exception e) {}

        List<Method> matchingMethods = new ArrayList<>();
        for (Method m : this.getClass().getMethods()) {
            if (m.getName().equals(key) && m.isAnnotationPresent(HostAccess.Export.class)) {
                matchingMethods.add(m);
            }
        }

        if (!matchingMethods.isEmpty()) {
            return (ProxyExecutable) arguments -> {
                int argCount = arguments.length;
                Method bestMethod = null;
                for (Method m : matchingMethods) {
                    if (m.getParameterCount() == argCount) {
                        bestMethod = m;
                        break;
                    }
                }
                
                if (bestMethod == null && !matchingMethods.isEmpty()) {
                    bestMethod = matchingMethods.get(0);
                }
                
                if (bestMethod == null) {
                    System.err.println("[BedrockJS] Warning: Method " + key + " expected different argument count than " + argCount);
                    return null;
                }

                Class<?>[] paramTypes = bestMethod.getParameterTypes();
                Object[] convertedArgs = new Object[paramTypes.length];
                for (int i = 0; i < paramTypes.length; i++) {
                    Value v = i < arguments.length ? arguments[i] : null;
                    if (v == null || v.isNull()) {
                        convertedArgs[i] = null;
                    } else if (paramTypes[i] == double.class || paramTypes[i] == Double.class) {
                        convertedArgs[i] = v.isNumber() ? v.asDouble() : 0.0;
                    } else if (paramTypes[i] == boolean.class || paramTypes[i] == Boolean.class) {
                        convertedArgs[i] = v.isBoolean() ? v.asBoolean() : false;
                    } else if (paramTypes[i] == String.class) {
                        convertedArgs[i] = v.isString() ? v.asString() : v.toString();
                    } else {
                        convertedArgs[i] = v.as(Object.class);
                    }
                }
                try {
                    return bestMethod.invoke(this, convertedArgs);
                } catch (Exception e) {
                    Throwable cause = e.getCause() != null ? e.getCause() : e;
                    System.err.println("[BedrockJS] ERROR invoking method '" + key + "': " + cause.getMessage());
                    cause.printStackTrace();
                    throw new RuntimeException("Error invoking '" + key + "': " + cause.getMessage(), cause);
                }
            };
        }

        return null;
    }

    @Override
    public Object getMemberKeys() {
        List<String> keys = new ArrayList<>();
        for (Field f : this.getClass().getFields()) {
            if (f.isAnnotationPresent(HostAccess.Export.class)) {
                keys.add(f.getName());
            }
        }
        for (Method m : this.getClass().getMethods()) {
            if (m.isAnnotationPresent(HostAccess.Export.class)) {
                keys.add(m.getName());
                if (m.getName().startsWith("get") && m.getParameterCount() == 0 && !m.getName().equals("getClass")) {
                    String prop = m.getName().substring(3);
                    prop = Character.toLowerCase(prop.charAt(0)) + prop.substring(1);
                    keys.add(prop);
                }
            }
        }
        return keys.toArray(new String[0]);
    }

    @Override
    public boolean hasMember(String key) {
        for (String k : (String[])getMemberKeys()) {
            if (k.equals(key)) return true;
        }
        return false;
    }

    @Override
    public void putMember(String key, Value value) {
    }
}
