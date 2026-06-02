package com.jovis.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jovis.im.mapper.AccountMapper;
import com.jovis.im.mapper.GroupMapper;
import com.jovis.im.mapper.ProfileMapper;
import com.jovis.im.mapper.RecentContactMapper;
import com.jovis.im.model.entity.Account;
import com.jovis.im.model.entity.Group;
import com.jovis.im.model.entity.Profile;
import com.jovis.im.model.entity.RecentContact;
import com.jovis.im.model.enums.ContactType;
import com.jovis.im.model.vo.RecentContactVo;
import com.jovis.im.service.RecentContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RecentContactServiceImpl implements RecentContactService {

    @Autowired
    private RecentContactMapper recentContactMapper;

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private GroupMapper groupMapper;

    @Autowired
    private ProfileMapper profileMapper;

    @Override
    public List<RecentContactVo> getRecentContactList(String userId) {
        LambdaQueryWrapper<RecentContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecentContact::getUserId, userId)
                .orderByDesc(RecentContact::getLastMsgTime);
        List<RecentContact> contacts = recentContactMapper.selectList(wrapper);

        List<RecentContactVo> result = new ArrayList<>();
        for (RecentContact c : contacts) {
            RecentContactVo vo = new RecentContactVo();
            vo.setContactId(c.getContactId());
            vo.setContactType(c.getContactType());
            vo.setLastMsgTime(c.getLastMsgTime());
            vo.setLastMsgContent(c.getLastMsgContent());

            // 关联查询nickname：contactType=1(私聊)查Account表nickname，contactType=2(群聊)查Group表name
            if (ContactType.PRIVATE.getValue().equals(c.getContactType())) {
                Account account = accountMapper.selectById(c.getContactId());
                if (account != null) {
                    vo.setNickname(account.getNickname());
                }
                // 查询对方用户头像
                Profile profile = profileMapper.selectOne(
                    new LambdaQueryWrapper<Profile>().eq(Profile::getUserId, c.getContactId())
                );
                if (profile != null && profile.getAvatar() != null) {
                    vo.setAvatar(profile.getAvatar());
                }
            } else if (ContactType.GROUP.getValue().equals(c.getContactType())) {
                Group group = groupMapper.selectById(c.getContactId());
                if (group != null) {
                    vo.setNickname(group.getName());
                }
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    public void deleteRecentContact(String userId, String contactId, Integer contactType) {
        LambdaQueryWrapper<RecentContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecentContact::getUserId, userId)
                .eq(RecentContact::getContactId, contactId)
                .eq(RecentContact::getContactType, contactType);
        recentContactMapper.delete(wrapper);
    }

    @Override
    public void updateRecentContact(String userId, String contactId, Integer contactType, String lastMsgContent) {
        LambdaQueryWrapper<RecentContact> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecentContact::getUserId, userId)
                .eq(RecentContact::getContactId, contactId)
                .eq(RecentContact::getContactType, contactType);
        RecentContact existing = recentContactMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setLastMsgTime(LocalDateTime.now());
            existing.setLastMsgContent(lastMsgContent);
            recentContactMapper.updateById(existing);
        } else {
            RecentContact newContact = new RecentContact();
            newContact.setUserId(userId);
            newContact.setContactId(contactId);
            newContact.setContactType(contactType);
            newContact.setLastMsgTime(LocalDateTime.now());
            newContact.setLastMsgContent(lastMsgContent);
            recentContactMapper.insert(newContact);
        }
    }
}
