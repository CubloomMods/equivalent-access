package com.equivalentaccess.features.bestiary.client.calculators;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Finds the head of a model that the mod knows nothing about. Each mod library names and nests its
 * parts its own way, so this looks them up by name at run time and finds nothing rather than fail.
 */
public final class HeadCalculator {
    /** The name a model usually gives its head. */
    private static final String HEAD = "head";

    /** Holds functions only: never made. */
    private HeadCalculator() {}

    /** A field of the model called head, or a part called head anywhere below its root. */
    public static Optional<Object> part(Object model) {
        Optional<Object> field = field(model, HEAD);
        if (field.isPresent()) return field;
        return call(model, "root").flatMap(HeadCalculator::below);
    }

    /** The first part called head below a vanilla model part, nearest to the root. */
    private static Optional<Object> below(Object root) {
        Deque<Object> waiting = new ArrayDeque<>(List.of(root));
        while (!waiting.isEmpty()) {
            Optional<Object> children = field(waiting.poll(), "children");
            if (children.isEmpty() || !(children.get() instanceof Map<?, ?> map)) continue;
            for (Map.Entry<?, ?> child : map.entrySet()) {
                if (HEAD.equalsIgnoreCase(String.valueOf(child.getKey()))) {
                    return Optional.of(child.getValue());
                }
                waiting.add(child.getValue());
            }
        }
        return Optional.empty();
    }

    /** The value of a field of that name, ignoring case, declared here or above. */
    private static Optional<Object> field(Object owner, String name) {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getName().equalsIgnoreCase(name)) continue;
                try {
                    field.setAccessible(true);
                    return Optional.ofNullable(field.get(owner));
                } catch (ReflectiveOperationException | RuntimeException ex) {
                    return Optional.empty();
                }
            }
        }
        return Optional.empty();
    }

    /** What a public method of that name and number of arguments gives. */
    public static Optional<Object> call(Object owner, String name, Object... arguments) {
        for (Method method : owner.getClass().getMethods()) {
            if (!method.getName().equals(name)
                    || method.getParameterCount() != arguments.length
                    || method.isBridge()) {
                continue;
            }
            try {
                method.setAccessible(true);
                Object result = method.invoke(owner, arguments);
                return result instanceof Optional<?> found
                        ? found.map(Object.class::cast)
                        : Optional.ofNullable(result);
            } catch (ReflectiveOperationException | RuntimeException ex) {
                // another overload may fit, so the search goes on
            }
        }
        return Optional.empty();
    }
}
