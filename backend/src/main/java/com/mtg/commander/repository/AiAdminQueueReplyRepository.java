package com.mtg.commander.repository;

import com.mtg.commander.model.AiAdminQueueReply;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface AiAdminQueueReplyRepository extends JpaRepository<AiAdminQueueReply, Long> {
    List<AiAdminQueueReply> findByQueueItemIdInOrderByIdAsc(Collection<Long> ids);
    
    void deleteByQueueItemIdIn(Collection<Long> queueItemIds);
}
