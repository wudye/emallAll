package com.mwu.one.framework.common.extraUtil;

import org.apache.commons.lang3.ArrayUtils;

import java.util.Arrays;

public class ArrayUtil {
    public static boolean isArray(Object obj) {
        return null != obj && obj.getClass().isArray();
    }


    public static String toString(Object obj) {
        if (obj == null) {
            return "null";
        }
        return ArrayUtils.toString(obj);

        /*

           if (null == obj) {
            return null;
        } else if (obj instanceof long[]) {
            return Arrays.toString((long[])obj);
        } else if (obj instanceof int[]) {
            return Arrays.toString((int[])obj);
        } else if (obj instanceof short[]) {
            return Arrays.toString((short[])obj);
        } else if (obj instanceof char[]) {
            return Arrays.toString((char[])obj);
        } else if (obj instanceof byte[]) {
            return Arrays.toString((byte[])obj);
        } else if (obj instanceof boolean[]) {
            return Arrays.toString((boolean[])obj);
        } else if (obj instanceof float[]) {
            return Arrays.toString((float[])obj);
        } else if (obj instanceof double[]) {
            return Arrays.toString((double[])obj);
        } else {
            if (isArray(obj)) {
                try {
                    return Arrays.deepToString(obj);
                } catch (Exception var2) {
                }
            }

            return obj.toString();
        }
         */
    }

    public static boolean isEmpty(long[] array) {
        return array == null || array.length == 0;
    }

    public static boolean isEmpty(int[] array) {
        return array == null || array.length == 0;
    }

    public static boolean isEmpty(short[] array) {
        return array == null || array.length == 0;
    }

    public static boolean isEmpty(char[] array) {
        return array == null || array.length == 0;
    }

    public static boolean isEmpty(byte[] array) {
        return array == null || array.length == 0;
    }

    public static boolean isEmpty(double[] array) {
        return array == null || array.length == 0;
    }

    public static boolean isEmpty(float[] array) {
        return array == null || array.length == 0;
    }

    public static boolean isEmpty(boolean[] array) {
        return array == null || array.length == 0;
    }
    public static boolean isNotEmpty(long[] array) {
        return !isEmpty(array);
    }

    public static boolean isNotEmpty(int[] array) {
        return !isEmpty(array);
    }

    public static boolean isNotEmpty(short[] array) {
        return !isEmpty(array);
    }

    public static boolean isNotEmpty(char[] array) {
        return !isEmpty(array);
    }

    public static boolean isNotEmpty(byte[] array) {
        return !isEmpty(array);
    }

    public static boolean isNotEmpty(double[] array) {
        return !isEmpty(array);
    }

    public static boolean isNotEmpty(float[] array) {
        return !isEmpty(array);
    }

    public static boolean isNotEmpty(boolean[] array) {
        return !isEmpty(array);
    }



    public static int indexOf(char[] array, char value) {
        if (isNotEmpty(array)) {
            for(int i = 0; i < array.length; ++i) {
                if (value == array[i]) {
                    return i;
                }
            }
        }

        return -1;
    }
    public static boolean contains(char[] array, char value) {
        return indexOf(array, value) > -1;
    }

    public static boolean isEmpty(CharSequence[] testStrs) {
        return testStrs == null || testStrs.length == 0;
    }
}
