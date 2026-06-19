package com.epilogue.admin.modules.auth.model;

import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Token 值对象
 *
 * @author epilogue
 */
@Getter
public class Token implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String value;

    public Token(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Token 不能为空");
        }
        this.value = value;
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
