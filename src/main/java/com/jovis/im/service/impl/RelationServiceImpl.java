package com.jovis.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jovis.im.common.ErrorCode;
import com.jovis.im.common.exception.BusinessException;
import com.jovis.im.mapper.AccountMapper;
import com.jovis.im.mapper.BlacklistMapper;
import com.jovis.im.mapper.FriendMapper;
import com.jovis.im.model.dto.FriendAddDto;
import com.jovis.im.model.entity.Account;
import com.jovis.im.model.entity.Blacklist;
import com.jovis.im.model.entity.Friend;
import com.jovis.im.model.vo.FriendVo;
import com.jovis.im.service.RelationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RelationServiceImpl implements RelationService {

    @Autowired
    private FriendMapper friendMapper;

    @Autowired
    private BlacklistMapper blacklistMapper;

    @Autowired
    private AccountMapper accountMapper;

    @Override
    @Transactional
    public void addFriend(FriendAddDto dto) {
        // 检查双方账号是否存在
        Account user = accountMapper.selectById(dto.getUserId());
        if (user == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_EXIST);
        }
        Account friend = accountMapper.selectById(dto.getFriendId());
        if (friend == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_EXIST);
        }

        // 检查是否已是好友（A加B的方向）
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Friend::getUserId, dto.getUserId())
                .eq(Friend::getFriendId, dto.getFriendId());
        if (friendMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.FRIEND_ALREADY_EXIST);
        }

        LocalDateTime now = LocalDateTime.now();

        // A加B
        Friend friendRecord = new Friend();
        friendRecord.setUserId(dto.getUserId());
        friendRecord.setFriendId(dto.getFriendId());
        friendRecord.setRemark(dto.getRemark());
        friendRecord.setAddTime(now);
        friendMapper.insert(friendRecord);

        // B加A
        Friend reverseRecord = new Friend();
        reverseRecord.setUserId(dto.getFriendId());
        reverseRecord.setFriendId(dto.getUserId());
        reverseRecord.setRemark(null);
        reverseRecord.setAddTime(now);
        friendMapper.insert(reverseRecord);
    }

    @Override
    @Transactional
    public void deleteFriend(String userId, String friendId) {
        // 检查好友关系是否存在
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Friend::getUserId, userId)
                .eq(Friend::getFriendId, friendId);
        if (friendMapper.selectCount(wrapper) == 0) {
            throw new BusinessException(ErrorCode.FRIEND_NOT_EXIST);
        }

        // 双向删除
        LambdaQueryWrapper<Friend> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.and(w -> w
                .eq(Friend::getUserId, userId).eq(Friend::getFriendId, friendId)
                .or()
                .eq(Friend::getUserId, friendId).eq(Friend::getFriendId, userId)
        );
        friendMapper.delete(deleteWrapper);
    }

    @Override
    public List<FriendVo> getFriendList(String userId) {
        LambdaQueryWrapper<Friend> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Friend::getUserId, userId);
        List<Friend> friends = friendMapper.selectList(wrapper);

        List<FriendVo> result = new ArrayList<>();
        for (Friend f : friends) {
            FriendVo vo = new FriendVo();
            vo.setUserId(f.getUserId());
            vo.setFriendId(f.getFriendId());
            vo.setRemark(f.getRemark());
            vo.setAddTime(f.getAddTime());

            // 关联查询好友的nickname
            Account account = accountMapper.selectById(f.getFriendId());
            if (account != null) {
                vo.setNickname(account.getNickname());
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional
    public void addBlacklist(String userId, String blockId) {
        // 检查是否已在黑名单
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blacklist::getUserId, userId)
                .eq(Blacklist::getBlockId, blockId);
        if (blacklistMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.BLACKLIST_ALREADY_EXIST);
        }

        // 添加黑名单记录
        Blacklist blacklist = new Blacklist();
        blacklist.setUserId(userId);
        blacklist.setBlockId(blockId);
        blacklist.setAddTime(LocalDateTime.now());
        blacklistMapper.insert(blacklist);

        // 如果对方是好友，自动删除好友关系（双向）
        LambdaQueryWrapper<Friend> friendWrapper = new LambdaQueryWrapper<>();
        friendWrapper.and(w -> w
                .eq(Friend::getUserId, userId).eq(Friend::getFriendId, blockId)
                .or()
                .eq(Friend::getUserId, blockId).eq(Friend::getFriendId, userId)
        );
        friendMapper.delete(friendWrapper);
    }

    @Override
    public void deleteBlacklist(String userId, String blockId) {
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blacklist::getUserId, userId)
                .eq(Blacklist::getBlockId, blockId);
        blacklistMapper.delete(wrapper);
    }

    @Override
    public List<String> getBlacklist(String userId) {
        LambdaQueryWrapper<Blacklist> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blacklist::getUserId, userId);
        List<Blacklist> list = blacklistMapper.selectList(wrapper);
        return list.stream().map(Blacklist::getBlockId).collect(Collectors.toList());
    }
}
