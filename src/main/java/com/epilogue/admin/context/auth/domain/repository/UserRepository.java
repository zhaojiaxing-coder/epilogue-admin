package com.epilogue.admin.context.auth.domain.repository;

import com.epilogue.admin.context.auth.domain.model.User;

import java.util.Optional;

/**
 * 用户仓储接口
 *
 * @author epilogue
 */
public interface UserRepository {

    Optional<User> findById(Long id);

    Optional<User> findByUsername(String username);

    void save(User user);

    boolean existsByUsername(String username);
}
