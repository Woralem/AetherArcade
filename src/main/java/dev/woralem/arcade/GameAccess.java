package dev.woralem.arcade;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * MinigamesMod publishes game launchers but no render model. Read only the
 * fields required for the selected presentation. Never replace game state.
 * Both supported releases run without name remapping. All calls are on the client thread.
 */
final class GameAccess {
    private static final ClassValue<Map<String, Field>> CACHE = new ClassValue<>() {
        @Override protected Map<String, Field> computeValue(Class<?> type) {
            return new HashMap<>();
        }
    };

    @SuppressWarnings("unchecked")
    static <T> T read(Object owner, String key) {
        Class<?> type = owner.getClass();
        try {
            Field f = CACHE.get(type).get(key);
            if (f == null) {
                f = type.getDeclaredField(key);
                f.setAccessible(true);
                CACHE.get(type).put(key, f);
            }
            return (T) f.get(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(type.getName() + "." + key, e);
        }
    }

    static Method method(Object owner, String key, Class<?>... signature) {
        try {
            var m = owner.getClass().getDeclaredMethod(key, signature);
            m.setAccessible(true);
            return m;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(owner.getClass().getName() + "." + key, e);
        }
    }

    static Object call(Method m, Object owner, Object... args) {
        try {
            return m.invoke(owner, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(m.getName(), e);
        }
    }

    private GameAccess() {}
}
