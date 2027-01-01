package chylex.hee.system.util;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.launchwrapper.Launch;

import com.gtnewhorizon.gtnhlib.reflect.Fields;

import chylex.hee.system.logging.Log;
import cpw.mods.fml.relauncher.CoreModManager;
import cpw.mods.fml.relauncher.ReflectionHelper;

@SuppressWarnings({ "unchecked", "rawtypes" })
public class ReflectionUtils {

    public static Boolean obf;
    public static Map<String, CachedField> cachedFields = new LinkedHashMap<String, CachedField>();

    private static final HashMap<String, String> obfFieldNames = new HashMap<String, String>();

    static {
        obfFieldNames.put("registryObjects", "field_82596_a");
        obfFieldNames.put("underlyingIntegerMap", "field_148759_a");
        obfFieldNames.put("block", "field_150939_a");
        obfFieldNames.put("lastDamage", "field_110153_bc");
        obfFieldNames.put("equipmentDropChances", "field_82174_bp");
        obfFieldNames.put("fire", "field_70151_c");
        obfFieldNames.put("targetedEntity", "field_70792_g");
        obfFieldNames.put("tagList", "field_74747_a");
        obfFieldNames.put("floatingTickCount", "field_147365_f");
        obfFieldNames.put("lastPosX", "field_147373_o");
        obfFieldNames.put("lastPosY", "field_147382_p");
        obfFieldNames.put("lastPosZ", "field_147381_q");
        obfFieldNames.put("endRNG", "field_73204_i");
        obfFieldNames.put("sky", "field_76779_k");
        obfFieldNames.put("chunkProvider", "field_73020_y");
        obfFieldNames.put("mcMusicTicker", "field_147126_aw");
        obfFieldNames.put("xSize", "field_146999_f");
        obfFieldNames.put("ySize", "field_147000_g");
        obfFieldNames.put("mapSoundPositions", "field_147593_P");
        obfFieldNames.put("knockbackStrength", "field_70256_ap");
    }

    public static boolean checkObfuscated() {
        if (obf != null) {
            return obf;
        }
        boolean obfuscated;
        try {
            obfuscated = !(boolean) ReflectionHelper.findField(CoreModManager.class, "deobfuscatedEnvironment")
                    .get(null);
        } catch (IllegalArgumentException | IllegalAccessException e) {
            e.printStackTrace();
            byte[] bs;
            try {
                bs = Launch.classLoader.getClassBytes("net.minecraft.world.World");
                if (bs != null) {
                    obfuscated = false;
                } else {
                    obfuscated = true;
                }
            } catch (IOException e1) {
                e1.printStackTrace();
                obfuscated = false;
            }
        }
        return obfuscated;
    }

    public static String getCorrectFieldName(String fieldName) {
        if (!obfFieldNames.containsKey(fieldName)) {
            return fieldName;
        }
        if (checkObfuscated()) {
            fieldName = obfFieldNames.get(fieldName);
        }
        return fieldName;
    }

    private static class CachedField {

        private final Fields.ClassFields.Field FIELD;

        public CachedField(Fields.ClassFields.Field field) {
            FIELD = field;
        }

        public Fields.ClassFields.Field get() {
            return FIELD;
        }
    }

    private static boolean cacheField(Class<?> clazz, Fields.ClassFields.Field field) {
        if (field == null) {
            return false;
        }
        CachedField y = cachedFields.get(clazz.getName() + "." + field.javaField.getName());
        if (y == null) {
            Log.debug("Caching Field: " + clazz.getName() + "." + field.javaField.getName());
            cachedFields.put(clazz.getName() + "." + field.javaField.getName(), new CachedField(field));
            return true;
        }
        return false;
    }

    /**
     * Returns a cached {@link Field} object.
     * 
     * @param clazz     - Class containing the Method.
     * @param fieldName - Field name in {@link String} form.
     * @return - Valid, non-final, {@link Field} object, or {@link null}.
     */
    public static Fields.ClassFields.Field getField(final Class<?> clazz, String fieldName) {
        if (clazz == null || fieldName == null || fieldName.length() <= 0) {
            return null;
        }
        fieldName = getCorrectFieldName(fieldName);
        Log.debug("Getting Field: " + fieldName);
        CachedField y = cachedFields.get(clazz.getName() + "." + fieldName);
        if (y == null) {
            Fields.ClassFields.Field u;
            u = findFieldInHierarchy(clazz, fieldName);
            if (u != null) {
                cacheField(clazz, u);
                return u;
            }
            return null;

        } else {
            return y.get();
        }
    }

    /**
     * Returns a cached {@link Field} object.
     * 
     * @param instance  - {@link Object} to get the field instance from.
     * @param fieldName - Field name in {@link String} form.
     * @return - Valid, non-final, {@link Field} object, or {@link null}.
     */
    public static Fields.ClassFields.Field getField(final Object instance, String fieldName) {
        return getField(instance.getClass(), fieldName);
    }

    public static <T> T getFieldValue(final Object instance, String fieldName) {
        fieldName = getCorrectFieldName(fieldName);
        Log.debug("Getting Field Value: " + fieldName);
        try {
            return (T) getField(instance, fieldName).getValue(instance);
        } catch (ClassCastException e) {
            return null;
        }
    }

    public static void setFieldValue(final Object instance, String fieldName, Object newValue) {
        setFieldValue(instance, fieldName, instance instanceof Class, newValue);
    }

    public static void setFieldValue(final Object instance, String fieldName, boolean isStatic, Object newValue) {
        Fields.ClassFields.Field f;
        fieldName = getCorrectFieldName(fieldName);
        Log.debug("Setting Field: " + fieldName);
        try {
            if (instance instanceof Class && isStatic) {
                f = getField((Class) instance, fieldName);
                f.setValue(null, newValue);
            } else {
                f = getField(instance, fieldName);
                f.setValue(instance, newValue);

            }
        } catch (ClassCastException e) {
            e.printStackTrace();
        }
    }

    private static Fields.ClassFields.Field findFieldInHierarchy(final Class<?> clazz, final String fieldName) {
        return Fields.ofClass(clazz).getUntypedField(Fields.LookupType.DECLARED_IN_HIERARCHY, fieldName);
    }

}
