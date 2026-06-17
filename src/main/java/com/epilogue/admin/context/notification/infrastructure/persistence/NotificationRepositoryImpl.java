package com.epilogue.admin.context.notification.infrastructure.persistence;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.epilogue.admin.context.notification.domain.model.Notification;
import com.epilogue.admin.context.notification.domain.repository.NotificationRepository;
import com.epilogue.admin.context.notification.infrastructure.persistence.mapper.NotificationPOMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class NotificationRepositoryImpl implements NotificationRepository {

    private final NotificationPOMapper mapper;

    public NotificationRepositoryImpl(NotificationPOMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void save(Notification notification) {
        mapper.insert(toPO(notification));
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        LambdaQueryWrapper<NotificationPO> w = new LambdaQueryWrapper<>();
        w.eq(NotificationPO::getTargetUser, userId)
            .or().isNull(NotificationPO::getTargetUser)
            .orderByDesc(NotificationPO::getCreateTime);
        return mapper.selectList(w).stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public int countUnread(Long userId) {
        LambdaQueryWrapper<NotificationPO> w = new LambdaQueryWrapper<>();
        w.eq(NotificationPO::getIsRead, 0)
            .and(wr -> wr.eq(NotificationPO::getTargetUser, userId).or().isNull(NotificationPO::getTargetUser));
        return Math.toIntExact(mapper.selectCount(w));
    }

    @Override
    public void markAsRead(Long id) {
        NotificationPO po = new NotificationPO();
        po.setId(id);
        po.setIsRead(1);
        mapper.updateById(po);
    }

    @Override
    public void markAllAsRead(Long userId) {
        LambdaQueryWrapper<NotificationPO> w = new LambdaQueryWrapper<>();
        w.eq(NotificationPO::getIsRead, 0)
            .and(wr -> wr.eq(NotificationPO::getTargetUser, userId).or().isNull(NotificationPO::getTargetUser));
        NotificationPO po = new NotificationPO();
        po.setIsRead(1);
        mapper.update(po, w);
    }

    private Notification toDomain(NotificationPO po) {
        Notification n = new Notification();
        n.setId(po.getId());
        n.setTitle(po.getTitle());
        n.setContent(po.getContent());
        n.setType(po.getType());
        n.setTargetRole(po.getTargetRole());
        n.setTargetUser(po.getTargetUser());
        n.setIsRead(po.getIsRead() != null && po.getIsRead() == 1);
        n.setReadTime(po.getReadTime());
        n.setCreateTime(po.getCreateTime());
        return n;
    }

    private NotificationPO toPO(Notification n) {
        NotificationPO po = new NotificationPO();
        po.setId(n.getId());
        po.setTitle(n.getTitle());
        po.setContent(n.getContent());
        po.setType(n.getType());
        po.setTargetRole(n.getTargetRole());
        po.setTargetUser(n.getTargetUser());
        po.setIsRead(n.getIsRead() != null && n.getIsRead() ? 1 : 0);
        po.setReadTime(n.getReadTime());
        po.setCreateTime(n.getCreateTime());
        return po;
    }
}
