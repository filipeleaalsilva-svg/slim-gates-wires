package io.github.filipeleaalsilva_svg.slimgates;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Java 8 equivalents used by the shared Forge and Cleanroom build. */
public final class Java8 {
    private Java8() {}

    @SafeVarargs
    public static <T> List<T> list(T... values) {
        return copyOf(Arrays.asList(values));
    }

    public static <T> List<T> copyOf(List<T> values) {
        List<T> result = new ArrayList<>(values.size());
        for (T value : values) result.add(Objects.requireNonNull(value));
        return Collections.unmodifiableList(result);
    }

    public static int clamp(long value, int min, int max) {
        if (min > max) throw new IllegalArgumentException();
        return (int) Math.max(min, Math.min(max, value));
    }

    public static double clamp(double value, double min, double max) {
        if (!(min <= max)) throw new IllegalArgumentException();
        return Math.min(max, Math.max(min, value));
    }

    public static int checkIndex(int index, int length) {
        if (index < 0 || index >= length) throw new IndexOutOfBoundsException();
        return index;
    }
}
