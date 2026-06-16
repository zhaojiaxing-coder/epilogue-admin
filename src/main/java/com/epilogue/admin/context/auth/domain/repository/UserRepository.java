package com.epilogue.admin.context.auth.domain.repository;

import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.auth.domain.model.UserId;

import java.util.Optional;

/**
 * 用户仓储接口 — 定义在领域层，由基础设施层实现（依赖反转）
 *
 * @author epilogue
 */
public interface UserRepository {

    Optional<User> findById(UserId id);

    Optional<User> findByUsername(String username);

    void save(User user);

    boolean existsByUsername(String username);
}
