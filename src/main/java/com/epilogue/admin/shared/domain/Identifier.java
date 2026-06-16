package com.epilogue.admin.shared.domain;

import java.io.Serializable;

/**
 * 标识符值对象基类
 *
 * @author epilogue
 */
public abstract class Identifier extends ValueObject {

    private final String value;

    protected Identifier(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("标识符不能为空");
        }
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Identifier that)) return false;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
