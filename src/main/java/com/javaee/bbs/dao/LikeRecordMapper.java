package com.javaee.bbs.dao;

import com.javaee.bbs.entity.LikeRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LikeRecordMapper {
    int insertLikeRecord(LikeRecord likeRecord);

    int updateLikeRecord(LikeRecord likeRecord);

    LikeRecord selectLikeRecord(int userId, int entityType, int entityId);

    int selectLikeCount(int entityType, int entityId);

    int deleteLikeRecord(int userId, int entityType, int entityId);
}