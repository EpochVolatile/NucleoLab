package com.nucleolab.physics;

import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure-Java solver boundary sweep:
 * Automatically discovers EVERY *Simulator class under com.nucleolab.physics.** ,
 * invokes public static evaluation methods with boundary, zero, negative, and high-magnitude inputs
 * with sampled enum variants and booleans. Recursively checks for non-finite results and
 * unhandled runtime crashes across all returned result records and arrays!
 */
final class UniversalPhysicsFuzzTest {
    private static final Path PHYSICS_SRC = Path.of(
            System.getProperty("nucleolab.projectRoot", "."),
            "src/main/java/com/nucleolab/physics");

    @Test
    void simulatorsReturnFiniteValuesOnExtremeBoundaryInputs() throws Exception {
        List<Class<?>> simClasses = new ArrayList<>();
        try (var walk = Files.walk(PHYSICS_SRC)) {
            for (Path p : walk.filter(f -> f.getFileName().toString().endsWith("Simulator.java")).sorted().toList()) {
                String rel = PHYSICS_SRC.relativize(p).toString()
                        .replace('\\', '.').replace('/', '.').replace(".java", "");
                simClasses.add(Class.forName("com.nucleolab.physics." + rel));
            }
        }
        assertTrue(simClasses.size() >= 60, "Expected >= 60 pure-Java Simulator classes, found " + simClasses.size());

        int invokedMethods = 0;
        int totalFuzzCalls = 0;
        List<String> failures = new ArrayList<>();

        for (Class<?> cls : simClasses) {
            for (Method m : cls.getDeclaredMethods()) {
                int mod = m.getModifiers();
                if (!Modifier.isPublic(mod) || !Modifier.isStatic(mod)) continue;
                if (m.getReturnType() == void.class) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length == 0) continue;

                // Retain the six original profiles. Add invalid floating-point inputs, including nested records.
                boolean anyConstructed = false;
                for (int profile = 0; profile < 9; profile++) {
                    Object[] args = new Object[params.length];
                    boolean ok = true;
                    for (int i = 0; i < params.length; i++) {
                        Object v = synthesize(params[i], profile, 0);
                        if (v == UNSUPPORTED) { ok = false; break; }
                        args[i] = v;
                    }
                    if (!ok) continue;
                    anyConstructed = true;
                    try {
                        Object result = m.invoke(null, args);
                        totalFuzzCalls++;
                        assertAllFinite(result, cls.getSimpleName() + "." + m.getName() + "[p=" + profile + "]", failures, 0);
                    } catch (InvocationTargetException ite) {
                        Throwable cause = ite.getCause();
                        // IllegalArgumentException is an intentional contract check; Arithmetic/NPE/AIOOBE are real bugs!
                        if (!(cause instanceof IllegalArgumentException)) {
                            failures.add(cls.getSimpleName() + "." + m.getName() + "[p=" + profile + "] threw "
                                    + cause.getClass().getSimpleName() + ": " + cause.getMessage());
                        }
                    }
                }
                if (anyConstructed) invokedMethods++;
            }
        }

        System.out.printf("UniversalPhysicsFuzzTest: scanned=%d simulators, fuzzedMethods=%d, totalCalls=%d, failures=%d%n",
                simClasses.size(), invokedMethods, totalFuzzCalls, failures.size());
        assertTrue(invokedMethods >= 45, "Expected >= 45 simulator methods fuzzed, got " + invokedMethods);
        assertTrue(failures.isEmpty(), "Physics NaN/Inf/Crash failures:\n" + String.join("\n", failures));
    }

    private static final Object UNSUPPORTED = new Object();

    private static Object synthesize(Class<?> type, int profile, int depth) {
        if (depth > 4) return UNSUPPORTED;
        if (type == boolean.class || type == Boolean.class) return (profile % 2) == 0;
        if (type == int.class || type == Integer.class) {
            return switch (profile) {
                case 0 -> 0;
                case 1 -> -5;
                case 2 -> 1;
                case 3 -> 50;
                case 4 -> 5000;
                default -> 16;
            };
        }
        if (type == long.class || type == Long.class) {
            return switch (profile) {
                case 0 -> 0L;
                case 1 -> -10L;
                case 2 -> 1L;
                default -> 12345L;
            };
        }
        if (type == double.class || type == Double.class) {
            return switch (profile) {
                case 0 -> 0.0;
                case 1 -> -10.0;
                case 2 -> 0.25;
                case 3 -> 1.0;
                case 4 -> 5000.0;
                case 6 -> Double.NaN;
                case 7 -> Double.POSITIVE_INFINITY;
                case 8 -> Double.NEGATIVE_INFINITY;
                default -> 15.0;
            };
        }
        if (type == float.class || type == Float.class) {
            return switch (profile) {
                case 0 -> 0.0f;
                case 1 -> -5.0f;
                case 2 -> 0.5f;
                default -> 100.0f;
            };
        }
        if (type == String.class) {
            return switch (profile) {
                case 0 -> "cs137";
                case 1 -> "co60";
                case 2 -> "u235";
                case 3 -> "";
                default -> "f18";
            };
        }
        if (type == com.nucleolab.physics.detector.DetectorArchetype.class) {
            var detectors = com.nucleolab.physics.detector.DetectorArchetype.CATALOG;
            return detectors.get(profile % detectors.size());
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            if (constants == null || constants.length == 0) return UNSUPPORTED;
            return constants[Math.floorMod(profile, constants.length)];
        }
        if (type.isRecord()) {
            RecordComponent[] comps = type.getRecordComponents();
            Class<?>[] cTypes = new Class<?>[comps.length];
            Object[] cArgs = new Object[comps.length];
            for (int i = 0; i < comps.length; i++) {
                cTypes[i] = comps[i].getType();
                Object v = synthesize(cTypes[i], profile >= 6 ? profile : (profile + i) % 6, depth + 1);
                if (v == UNSUPPORTED) return UNSUPPORTED;
                cArgs[i] = v;
            }
            try {
                Constructor<?> ctor = type.getDeclaredConstructor(cTypes);
                ctor.setAccessible(true);
                return ctor.newInstance(cArgs);
            } catch (Exception e) {
                return UNSUPPORTED;
            }
        }
        if (type == double[].class) {
            return new double[]{0.1, 0.5, 1.0, 2.0};
        }
        if (type == int[].class) {
            return new int[]{0, 1, 2, 3};
        }
        if (type == boolean[].class) {
            return new boolean[]{true, false, true, true, false, true};
        }
        if (type == List.class) return List.of();
        if (type == Set.class) return Set.of();
        if (type == Map.class) return Map.of();
        return UNSUPPORTED;
    }

    private static void assertAllFinite(Object obj, String path, List<String> failures, int depth) {
        if (obj == null || depth > 5) return;
        Class<?> c = obj.getClass();
        if (obj instanceof Double d) {
            boolean expectedColdLawsonInf = d == Double.POSITIVE_INFINITY && path.contains(".lawson[");
            if (!Double.isFinite(d) && !expectedColdLawsonInf) failures.add("Non-finite double " + d + " at " + path);
            return;
        }
        if (obj instanceof Float f) {
            if (!Float.isFinite(f)) failures.add("Non-finite float " + f + " at " + path);
            return;
        }
        if (obj instanceof double[] arr) {
            for (int i = 0; i < arr.length; i++) {
                if (!Double.isFinite(arr[i])) {
                    failures.add("Non-finite double[" + i + "]=" + arr[i] + " at " + path);
                    break;
                }
            }
            return;
        }
        if (obj instanceof float[] arr) {
            for (int i = 0; i < arr.length; i++) {
                if (!Float.isFinite(arr[i])) {
                    failures.add("Non-finite float[" + i + "]=" + arr[i] + " at " + path);
                    break;
                }
            }
            return;
        }
        if (c.isRecord()) {
            for (RecordComponent rc : c.getRecordComponents()) {
                try {
                    Method acc = rc.getAccessor();
                    acc.setAccessible(true);
                    assertAllFinite(acc.invoke(obj), path + "." + rc.getName(), failures, depth + 1);
                } catch (ReflectiveOperationException e) { failures.add(path + ": " + e); }
            }
        } else if (obj instanceof Collection<?> col) {
            int idx = 0;
            for (Object item : col) {
                assertAllFinite(item, path + "[" + idx++ + "]", failures, depth + 1);
                if (idx > 64) break;
            }
        }
    }
}
