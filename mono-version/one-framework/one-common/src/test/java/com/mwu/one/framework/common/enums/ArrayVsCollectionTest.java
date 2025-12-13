package com.mwu.one.framework.common.enums;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ArrayVsCollectionTest {



    @Test
    public void testArrayVsCollection() {
        // 1) 原始类型数组（支持原始类型、长度固定）
        int[] prim = {1, 2, 3};
        System.out.println("primitive array length: " + prim.length);

        // 2) 对象数组 -> Arrays.asList 返回固定大小的 List（对 add/remove 抛 UnsupportedOperationException）
        Integer[] wrapper = {1, 2, 3};
        List<Integer> view = Arrays.asList(wrapper);
        System.out.println("view size: " + view.size());
        try {
            view.add(4);
        } catch (UnsupportedOperationException e) {
            System.out.println("Arrays.asList 返回的 List 大小固定，add 会抛异常");
        }

        // 3) 使用 ArrayList 创建可变集合（动态增删）
        List<Integer> modifiable = new ArrayList<>(Arrays.asList(wrapper));
        modifiable.add(4);
        System.out.println("modifiable after add: " + modifiable);

        // 4) Collection -> array 与 array -> Collection 转换
        Integer[] arrFromList = modifiable.toArray(new Integer[0]);
        System.out.println("arrFromList length: " + arrFromList.length);

        // 5) 空判断差异：数组用 (arr == null || arr.length == 0)，集合用 isEmpty()
        String[] sarr = {};
        List<String> sList = Collections.emptyList();
        System.out.println("array empty check: " + (sarr == null || sarr.length == 0));
        System.out.println("collection empty check: " + sList.isEmpty());

        // 6) Arrays.asList 返回的视图修改会反映到原数组
        String[] names = {"a", "b"};
        List<String> namesView = Arrays.asList(names);
        namesView.set(0, "A");
        System.out.println("names[0] after set via view: " + names[0]);

        // 7) 小结输出
        System.out.println("结论示例：数组支持原始类型且长度固定；集合类型更灵活但只能存对象（需装箱），并提供丰富 API。");
    }
}
