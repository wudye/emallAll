// java
// File: `one-framework/one-common/src/main/java/com/mwu/one/framework/common/util/object/PageUtils.java`
package com.mwu.one.framework.common.util.object;

import com.mwu.one.framework.common.pojo.PageParam;
import com.mwu.one.framework.common.pojo.SortablePageParam;
import com.mwu.one.framework.common.pojo.SortingField;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.function.Function;

import static java.util.Collections.singletonList;

/**
 *
 * 作者: 芋道源码
 */
public class PageUtils {

    private static final String[] ORDER_TYPES = new String[]{SortingField.ORDER_ASC, SortingField.ORDER_DESC};

    public static int getStart(PageParam pageParam) {
        return (pageParam.getPageNo() - 1) * pageParam.getPageSize();
    }

    /**
     * 构建排序字段（默认倒序）
     *
     * @param func 排序字段的 Lambda 表达式
     * @param <T>  排序字段所属的类型
     * @return 排序字段
     */
    public static <T> SortingField buildSortingField(Function<T, ?> func) {
        return buildSortingField(func, SortingField.ORDER_DESC);
    }

    /**
     * 构建排序字段
     *
     * @param func  排序字段的 Lambda 表达式
     * @param order 排序类型 {@link SortingField#ORDER_ASC} {@link SortingField#ORDER_DESC}
     * @param <T>   排序字段所属的类型
     * @return 排序字段
     */
    public static <T> SortingField buildSortingField(Function<T, ?> func, String order) {
        Assert.isTrue(Arrays.asList(ORDER_TYPES).contains(order), String.format("字段的排序类型只能是 %s", Arrays.toString(ORDER_TYPES)));

        String fieldName = LambdaUtils.getFieldName(func);
        return new SortingField(fieldName, order);
    }

    /**
     * 构建默认的排序字段
     * 如果排序字段为空，则设置排序字段；否则忽略
     *
     * @param sortablePageParam 排序分页查询参数
     * @param func              排序字段的 Lambda 表达式
     * @param <T>               排序字段所属的类型
     */
    public static <T> void buildDefaultSortingField(SortablePageParam sortablePageParam, Function<T, ?> func) {
        if (sortablePageParam != null && CollectionUtils.isEmpty(sortablePageParam.getSortingFields())) {
            sortablePageParam.setSortingFields(singletonList(buildSortingField(func)));
        }
    }

}
