package com.mwu.one.framework.common.util.collection;


import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Set 工具类
 *
 * @author mwu
 */
/*
asSet 方法通过泛型和可变参数的结合，提供了一种灵活且高效的方式来创建集合，
同时利用 LinkedHashSet 保证了元素的插入顺序。@SafeVarargs 注解确保了方法的类型安全性，避免了不必要的警告。
 */
public class SetUtils {

    /*
    @SafeVarargs：这是一个注解，用于抑制编译器对泛型可变参数方法的警告。因为泛型数组操作可能导致类型安全问题，
    但在这里方法是 static 且没有对数组进行不安全操作，所以使用该注解是安全的。
<T>：定义了方法的泛型类型参数，表示该方法可以接受任意类型的对象。
T... objs：使用可变参数，允许调用者传入零个或多个对象
     */
    @SafeVarargs
    public static <T> Set<T> asSet(T... objs) {
        LinkedHashSet<T> set = new LinkedHashSet<>();
        if (objs != null) {
            for (T obj : objs) {
                set.add(obj);
            }
        }
        return set;
    }


    /*

    other ways to create Set in Java:

    // Java 9+：简单不可变 set（抛出 NullPointerException 或 IllegalArgumentException）
    public static Set<String> ofImmutable(String... items) {
        return Set.of(items); // Java 9+
    }

    // Java 10+：拷贝并返回不可变 Set（更安全，接受集合）
    public static Set<String> copyOf(Collection<String> items) {
        return Set.copyOf(items); // Java 10+
    }

    // Java 8 compatible：使用 Arrays.asList 然后构造 HashSet（可变、无序）
    public static Set<String> hashSetFromVarargs(String... items) {
        return new HashSet<>(Arrays.asList(items));
    }

    // 保留插入顺序：LinkedHashSet
    public static Set<String> linkedHashSetFromVarargs(String... items) {
        return new LinkedHashSet<>(Arrays.asList(items));
    }

    // 使用 Stream API 收集（可自定义集合实现）
    public static Set<String> streamToSet(String... items) {
        return Stream.of(items).collect(Collectors.toSet()); // 结果未指定实现（通常是 HashSet）
    }

    // 指定收集到 LinkedHashSet（保序）
    public static Set<String> streamToLinkedHashSet(String... items) {
        return Stream.of(items).collect(Collectors.toCollection(LinkedHashSet::new));
    }

    // 单元素与空集合快捷方式
    public static Set<String> singleton(String item) {
        return Collections.singleton(item); // 不可变且只含一个元素
    }
    public static <T> Set<T> emptySet() {
        return Collections.emptySet();
    }

    // 枚举集合（效率高，专用）
    public enum Role { ADMIN, USER, GUEST }
    public static Set<Role> enumSetExample() {
        return EnumSet.of(Role.ADMIN, Role.USER);
    }

    // 不可变包装（基于已有可变集合）
    public static Set<String> unmodifiableSetExample(Collection<String> items) {
        return Collections.unmodifiableSet(new HashSet<>(items));
    }

    // 线程安全：同步包装
    public static Set<String> synchronizedSetExample() {
        return Collections.synchronizedSet(new HashSet<>());
    }

    // 线程安全：CopyOnWriteArraySet（读多写少场景）
    public static Set<String> copyOnWriteSetExample() {
        return new CopyOnWriteArraySet<>();
    }

    // 线程安全且高并发：基于 ConcurrentHashMap 的 Set
    public static <T> Set<T> concurrentSetExample() {
        return Collections.newSetFromMap(new ConcurrentHashMap<T, Boolean>());
    }

    // 从数组流或集合创建并去重（示例）
    public static Set<Integer> dedupFromArray(Integer[] arr) {
        return Arrays.stream(arr).collect(Collectors.toSet());
    }
     */

}
