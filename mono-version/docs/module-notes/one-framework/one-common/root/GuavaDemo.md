        <!--  提供大量常用工具类和集合扩展（如 ImmutableList、Multimap、Cache、Strings 等），简化工具/公共代码的实现与读取。 -->

// java
import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.base.Strings;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Multimap;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class GuavaExample {
public static void main(String[] args) throws Exception {
// 1) ImmutableList - 不可变集合，线程安全且防止意外修改
ImmutableList<String> colors = ImmutableList.of("red", "green", "blue");
System.out.println("ImmutableList: " + colors);

        // 2) Multimap - 一个键对应多个值（比 Map<K, List<V>> 更方便）
        Multimap<String, String> mm = ArrayListMultimap.create();
        mm.put("fruit", "apple");
        mm.put("fruit", "banana");
        mm.put("color", "red");
        System.out.println("Multimap 'fruit' values: " + mm.get("fruit"));

        // 3) LoadingCache - 简单本地缓存，带加载逻辑和过期策略
        LoadingCache<String, String> cache = CacheBuilder.newBuilder()
                .maximumSize(100)
                .expireAfterWrite(10, TimeUnit.SECONDS)
                .build(new CacheLoader<>() {
                    @Override
                    public String load(String key) {
                        // 模拟耗时加载（如 DB / 网络）
                        return "value-for-" + key;
                    }
                });
        System.out.println("Cache get(a): " + cache.get("a"));
        // 再次读取走缓存
        System.out.println("Cache get(a) again: " + cache.get("a"));

        // 4) Strings 工具、Joiner、Splitter
        String maybeEmpty = "";
        System.out.println("isNullOrEmpty: " + Strings.isNullOrEmpty(maybeEmpty));

        List<String> parts = ImmutableList.of("one", "two", "three");
        String joined = Joiner.on(", ").join(parts);
        System.out.println("Joined: " + joined);

        Iterable<String> split = Splitter.on(",")
                .trimResults()
                .omitEmptyStrings()
                .split(" a, b,, c ");
        System.out.println("Split result: ");
        for (String s : split) {
            System.out.println(" -'" + s + "'");
        }
    }
}
