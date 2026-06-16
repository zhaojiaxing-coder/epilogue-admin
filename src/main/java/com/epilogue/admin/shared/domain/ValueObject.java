package com.epilogue.admin.shared.domain;

import java.io.Serializable;

/**
 * 值对象基类 — 无标识，通过属性值判断相等性
 *
 * @author epilogue
 */
public abstract class ValueObject implements Serializable {

    @Override
    public abstract boolean equals(Object o);

    @Override
    public abstract int hashCode();
}
