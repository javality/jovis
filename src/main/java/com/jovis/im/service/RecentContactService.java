package com.jovis.im.service;

import com.jovis.im.model.vo.RecentContactVo;

import java.util.List;

public interface RecentContactService {

    List<RecentContactVo> getRecentContactList(String userId);

    void deleteRecentContact(String userId, String contactId, Integer contactType);

    void updateRecentContact(String userId, String contactId, Integer contactType, String lastMsgContent);
}
