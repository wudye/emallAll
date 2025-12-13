package com.mwu.one.framework.common.util.collection;


import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.mwu.one.framework.common.util.collection.CollectionUtils.convertList;


/**
 * Array 工具类
 *
 * @author 芋道源码
 */
public class ArrayUtils {

    /**
     * 将 object 和 newElements 合并成一个数组
     *
     * @param object 对象
     * @param newElements 数组
     * @param <T> 泛型
     * @return 结果数组
     */
    @SafeVarargs
    public static <T> Consumer<T>[] append(Consumer<T> object, Consumer<T>... newElements) {
        if (object == null) {
            return newElements;
        }
        /*

        这两行代码的作用是通过反射创建一个运行时类型为 Consumer 的数组（长度为 1 + newElements.length），并把传入的 object 放到数组的第一个位置。之所以用 Array.newInstance 并强制转换为 Consumer<T>[]，是因为 Java 泛型的类型擦除不能直接用 new Consumer<T>[n] 创建泛型数组，因此用运行时类型 Consumer.class 创建数组并做一次不受检查的转换。
要点：
Array.newInstance(Consumer.class, n) 在运行时创建一个 Consumer[]。
(Consumer<T>[]) 是不受检查的强转（会有警告），在类里通常用 @SuppressWarnings("unchecked") 或 @SafeVarargs 一起使用以表明安全。
接着把 object 放到索引 0：result[0] = object;。
整体目的是把单个 object 与一个 Consumer<T>... newElements 合并成一个新数组。
         */
        @SuppressWarnings("unchecked")
        Consumer<T>[] result = (Consumer<T>[]) Array.newInstance(Consumer.class, 1 + newElements.length);
        result[0] = object;
        System.arraycopy(newElements, 0, result, 1, newElements.length);

/*
        List<Consumer<T>> list = new ArrayList<>(1 + newElements.length);
        list.add(object);
        Collections.addAll(list, newElements);
        @SuppressWarnings("unchecked")
        Consumer<T>[] arr = (Consumer<T>[]) list.toArray(new Consumer[0]); // toArray with prototype

 */
        return result;
    }

    public static <T, V> V[] toArray(Collection<T> from, Function<T, V> mapper) {
        return toArray(convertList(from, mapper));
    }

    @SuppressWarnings("unchecked")
    public static <T> T[] toArray(Collection<T> from) {
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(from)) {
            return (T[]) (new Object[0]);
        }
        int size = from.size();
        // 尝试从集合中找到第一个非 null 元素来确定数组类型
        Class<?> elementType = null;
        for (T e : from) {
            if (e != null) {
                elementType = e.getClass();
                break;
            }
        }

        if (elementType == null) {
            // 如果所有元素都为 null，则返回 Object[]，调用处应当能接受该情况
            return (T[]) new Object[size];
        }

        T[] result = (T[]) Array.newInstance(elementType, size);
        int i = 0;
        for (T e : from) {
            result[i++] = e;
        }
        return result;
    }

    public static <T> T get(T[] array, int index) {
        if (null == array || index >= array.length) {
            return null;
        }
        return array[index];
    }

}
