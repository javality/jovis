package com.jovis.im.service;

import com.jovis.im.model.dto.FriendAddDto;
import com.jovis.im.model.vo.FriendVo;

import java.util.List;

public interface RelationService {

    void addFriend(FriendAddDto dto);

    void deleteFriend(String userId, String friendId);

    List<FriendVo> getFriendList(String userId);

    void addBlacklist(String userId, String blockId);

    void deleteBlacklist(String userId, String blockId);

    List<String> getBlacklist(String userId);
}
