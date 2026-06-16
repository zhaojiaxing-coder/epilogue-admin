package com.epilogue.admin.context.auth.domain.model;

import com.epilogue.admin.shared.domain.Identifier;

/**
 * 用户 ID 值对象
 *
 * @author epilogue
 */
public class UserId extends Identifier {

    public UserId(String value) {
        super(value);
    }

    public static UserId of(Long id) {
        return new UserId(String.valueOf(id));
    }

    public Long toLong() {
        return Long.valueOf(getValue());
    }
}
