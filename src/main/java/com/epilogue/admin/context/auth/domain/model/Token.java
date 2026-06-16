package com.epilogue.admin.context.auth.domain.model;

import com.epilogue.admin.shared.domain.ValueObject;

import java.util.Objects;

/**
 * Token 值对象
 *
 * @author epilogue
 */
public class Token extends ValueObject {

    private final String value;

    public Token(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Token 不能为空");
        }
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Token token)) return false;
        return value.equals(token.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
