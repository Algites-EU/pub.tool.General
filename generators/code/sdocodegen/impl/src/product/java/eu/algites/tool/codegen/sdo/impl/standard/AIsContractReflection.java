package eu.algites.tool.codegen.sdo.impl.standard;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Objects;

/** Projects product annotations into the generator API without sharing product classes. */
final class AIsContractReflection {
    private AIsContractReflection() { }

    private static Class<?> resolve(Class<?> aReference, Class<?> aContract) {
        try {
            return Class.forName(aReference.getName(), false, aContract.getClassLoader());
        } catch (ClassNotFoundException locMissing) {
            return null;
        }
    }

    static boolean isContractAssignable(Class<?> aReference, Class<?> aContract) {
        Class<?> locType = resolve(aReference, aContract);
        return locType != null && locType.isAssignableFrom(aContract);
    }

    static boolean isContractType(Class<?> aReference, Class<?> aContract) {
        return resolve(aReference, aContract) == aContract;
    }

    private static Class<? extends Annotation> annotationType(AnnotatedElement aElement,
            Class<? extends Annotation> aReference) {
        Class<?> locOwner = aElement instanceof Class<?> locClass ? locClass
                : ((Method) aElement).getDeclaringClass();
        Class<?> locType = resolve(aReference, locOwner);
        return locType == null ? null : locType.asSubclass(Annotation.class);
    }

    static <T extends Annotation> T getDeclaredAnnotation(AnnotatedElement aElement, Class<T> aType) {
        var locType = annotationType(aElement, aType);
        return locType == null ? null : adapt(aElement.getDeclaredAnnotation(locType), aType);
    }

    static <T extends Annotation> T getAnnotation(AnnotatedElement aElement, Class<T> aType) {
        var locType = annotationType(aElement, aType);
        return locType == null ? null : adapt(aElement.getAnnotation(locType), aType);
    }

    static boolean isAnnotationPresent(AnnotatedElement aElement, Class<? extends Annotation> aType) {
        var locType = annotationType(aElement, aType);
        return locType != null && aElement.isAnnotationPresent(locType);
    }

    @SuppressWarnings("unchecked")
    static <T extends Annotation> T[] getAnnotationsByType(AnnotatedElement aElement, Class<T> aType) {
        var locType = annotationType(aElement, aType);
        Annotation[] locValues = locType == null ? new Annotation[0] : aElement.getAnnotationsByType(locType);
        T[] locResult = (T[]) Array.newInstance(aType, locValues.length);
        for (int locIndex = 0; locIndex < locValues.length; locIndex++)
            locResult[locIndex] = adapt(locValues[locIndex], aType);
        return locResult;
    }

    private static <T extends Annotation> T adapt(Annotation aValue, Class<T> aType) {
        if (aValue == null) return null;
        if (aType.isInstance(aValue)) return aType.cast(aValue);
        return aType.cast(Proxy.newProxyInstance(aType.getClassLoader(), new Class<?>[]{aType},
                (aProxy, aMethod, aArgs) -> switch (aMethod.getName()) {
                    case "annotationType" -> aType;
                    case "toString" -> aValue.toString();
                    case "equals" -> equalMembers(aProxy, aArgs[0], aType);
                    case "hashCode" -> memberHash(aProxy, aType);
                    default -> convert(invoke(aValue.annotationType().getMethod(aMethod.getName()), aValue),
                            aMethod.getReturnType());
                }));
    }

    private static Object invoke(Method aMethod, Object aTarget) {
        try {
            return aMethod.invoke(aTarget);
        } catch (InvocationTargetException locError) {
            throw new IllegalArgumentException("Cannot read contract annotation member " + aMethod, locError.getCause());
        } catch (ReflectiveOperationException locError) {
            throw new IllegalArgumentException("Cannot read contract annotation member " + aMethod, locError);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object convert(Object aValue, Class<?> aType) {
        if (aType.isArray()) {
            Object locArray = Array.newInstance(aType.getComponentType(), Array.getLength(aValue));
            for (int locIndex = 0; locIndex < Array.getLength(aValue); locIndex++)
                Array.set(locArray, locIndex, convert(Array.get(aValue, locIndex), aType.getComponentType()));
            return locArray;
        }
        if (aType.isAnnotation()) return adapt((Annotation) aValue, aType.asSubclass(Annotation.class));
        if (aType.isEnum()) return Enum.valueOf((Class) aType, ((Enum<?>) aValue).name());
        // Class-valued members deliberately retain their product identity.
        return aValue;
    }

    private static boolean equalMembers(Object aLeft, Object aRight, Class<?> aType) {
        if (aLeft == aRight) return true;
        if (!aType.isInstance(aRight)) return false;
        for (Method locMember : aType.getDeclaredMethods())
            if (!Objects.deepEquals(invoke(locMember, aLeft), invoke(locMember, aRight))) return false;
        return true;
    }

    private static int memberHash(Object aValue, Class<?> aType) {
        int locHash = 0;
        for (Method locMember : aType.getDeclaredMethods()) {
            Object locValue = invoke(locMember, aValue);
            int locValueHash = locValue.hashCode();
            if (locValue.getClass().isArray()) {
                locValueHash = 1;
                for (int locIndex = 0; locIndex < Array.getLength(locValue); locIndex++)
                    locValueHash = 31 * locValueHash + Objects.hashCode(Array.get(locValue, locIndex));
            }
            locHash += (127 * locMember.getName().hashCode()) ^ locValueHash;
        }
        return locHash;
    }
}
