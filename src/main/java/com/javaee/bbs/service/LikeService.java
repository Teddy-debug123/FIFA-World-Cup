package com.javaee.bbs.service;

import com.javaee.bbs.dao.LikeRecordMapper;
import com.javaee.bbs.entity.LikeRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class LikeService {

    @Autowired
    private LikeRecordMapper likeRecordMapper;

    @Autowired
    private DiscussPostService discussPostService;

    @Autowired
    private CommentService commentService;

    public int like(int userId, int entityType, int entityId) {
        LikeRecord record = likeRecordMapper.selectLikeRecord(userId, entityType, entityId);

        if (record == null) {
            LikeRecord newRecord = new LikeRecord();
            newRecord.setUserId(userId);
            newRecord.setEntityType(entityType);
            newRecord.setEntityId(entityId);
            newRecord.setStatus(1);
            newRecord.setCreateTime(new Date());
            likeRecordMapper.insertLikeRecord(newRecord);
            updateEntityScore(entityType, entityId, 1);
        } else {
            if (record.getStatus() == 0) {
                record.setStatus(1);
                likeRecordMapper.updateLikeRecord(record);
                updateEntityScore(entityType, entityId, 1);
            }
        }

        return likeRecordMapper.selectLikeCount(entityType, entityId);
    }

    public int unlike(int userId, int entityType, int entityId) {
        LikeRecord record = likeRecordMapper.selectLikeRecord(userId, entityType, entityId);

        if (record != null && record.getStatus() == 1) {
            record.setStatus(0);
            likeRecordMapper.updateLikeRecord(record);
            updateEntityScore(entityType, entityId, -1);
        }

        return likeRecordMapper.selectLikeCount(entityType, entityId);
    }

    private void updateEntityScore(int entityType, int entityId, int delta) {
        if (entityType == 1) {
            discussPostService.updatePostScore(entityId, delta);
        }
    }

    public int getLikeCount(int entityType, int entityId) {
        return likeRecordMapper.selectLikeCount(entityType, entityId);
    }

    public boolean isLiked(int userId, int entityType, int entityId) {
        LikeRecord record = likeRecordMapper.selectLikeRecord(userId, entityType, entityId);
        return record != null && record.getStatus() == 1;
    }

    public int toggleLike(int userId, int entityType, int entityId, boolean like) {
        if (like) {
            return like(userId, entityType, entityId);
        } else {
            return unlike(userId, entityType, entityId);
        }
    }
}
