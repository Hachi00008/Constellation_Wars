package com.hachi00008.constellationwars.constellation;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public class ConstellationRegistry {
    private static final Map<ConstellationTypes, Function<ConstellationContext, Constellation>> constellations = new HashMap<>();

    public static void register(ConstellationTypes types, Function<ConstellationContext, Constellation> factory) {
        constellations.put(types, factory);
    }

    @Nullable
    public static Constellation create(ConstellationTypes types, ConstellationContext context) {
        Function<ConstellationContext, Constellation> factory = constellations.get(types);
        if (factory == null) return null;
        return factory.apply(context);
    }

    public static Set<ConstellationTypes> getTypes() {
        return constellations.keySet();
    }

    public static int getSize() {
        return constellations.size();
    }

    @Nullable
    public static ConstellationTypes getType(String type) {
        ConstellationTypes constellationType = ConstellationTypes.valueOf(type.toUpperCase());
        if (constellations.containsKey(constellationType)) {
            return constellationType;
        } else {
            return null;
        }
    }
}
