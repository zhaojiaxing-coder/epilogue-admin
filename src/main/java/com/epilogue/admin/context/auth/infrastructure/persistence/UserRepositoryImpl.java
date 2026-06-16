package com.epilogue.admin.context.auth.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.context.auth.domain.model.User;
import com.epilogue.admin.context.auth.domain.model.UserId;
import com.epilogue.admin.context.auth.domain.model.UserStatus;
import com.epilogue.admin.context.auth.domain.repository.UserRepository;
import com.epilogue.admin.context.auth.infrastructure.persistence.mapper.UserPOMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 用户仓储实现 — 依赖反转：实现领域层定义的接口
 *
 * @author epilogue
 */
@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserPOMapper userPOMapper;

    public UserRepositoryImpl(UserPOMapper userPOMapper) {
        this.userPOMapper = userPOMapper;
    }

    @Override
    public Optional<User> findById(UserId id) {
        UserPO po = userPOMapper.selectById(id.toLong());
        return Optional.ofNullable(po).map(this::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getUsername, username);
        UserPO po = userPOMapper.selectOne(wrapper);
        return Optional.ofNullable(po).map(this::toDomain);
    }

    @Override
    public void save(User user) {
        UserPO po = toPO(user);
        if (user.getId() != null && userPOMapper.selectById(user.getId().toLong()) != null) {
            userPOMapper.updateById(po);
        } else {
            userPOMapper.insert(po);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        LambdaQueryWrapper<UserPO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPO::getUsername, username);
        return userPOMapper.selectCount(wrapper) > 0;
    }

    // ---- PO ↔ Domain 转换 ----

    private User toDomain(UserPO po) {
        User user = new User();
        user.setId(UserId.of(po.getId()));
        user.setUsername(po.getUsername());
        user.setPassword(po.getPassword());
        user.setNickname(po.getNickname());
        user.setEmail(po.getEmail());
        user.setPhone(po.getPhone());
        user.setAvatar(po.getAvatar());
        user.setStatus(UserStatus.fromCode(po.getStatus()));
        user.setRole(po.getRole());
        user.setCreateTime(po.getCreateTime());
        user.setUpdateTime(po.getUpdateTime());
        return user;
    }

    private UserPO toPO(User user) {
        UserPO po = new UserPO();
        if (user.getId() != null) {
            po.setId(user.getId().toLong());
        }
        po.setUsername(user.getUsername());
        po.setPassword(user.getPassword());
        po.setNickname(user.getNickname());
        po.setEmail(user.getEmail());
        po.setPhone(user.getPhone());
        po.setAvatar(user.getAvatar());
        po.setStatus(user.getStatus() != null ? user.getStatus().getCode() : "0");
        po.setRole(user.getRole());
        po.setCreateTime(user.getCreateTime());
        po.setUpdateTime(user.getUpdateTime());
        return po;
    }
}
