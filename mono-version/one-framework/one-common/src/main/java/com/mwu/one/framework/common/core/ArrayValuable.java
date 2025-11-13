package com.mwu.one.framework.common.core;

/**
 * generate array value interface
 * @param <T>
 * @author mwu
 *
 */
// 代码类型：这是一个泛型接口，定义了一个通用的行为规范，用于生成数组值。
public interface ArrayValuable<T> {


    /**
     * @return array
     */

    T[] array();
}
