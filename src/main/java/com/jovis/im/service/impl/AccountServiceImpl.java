package com.jovis.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jovis.im.common.ErrorCode;
import com.jovis.im.common.exception.BusinessException;
import com.jovis.im.mapper.AccountMapper;
import com.jovis.im.mapper.ProfileMapper;
import com.jovis.im.model.dto.AccountImportDto;
import com.jovis.im.model.dto.BatchAccountImportDto;
import com.jovis.im.model.entity.Account;
import com.jovis.im.model.entity.Profile;
import com.jovis.im.model.vo.AccountVo;
import com.jovis.im.model.vo.OnlineStatusVo;
import com.jovis.im.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountMapper accountMapper;
    private final ProfileMapper profileMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Override
    @Transactional
    public void importAccount(AccountImportDto dto) {
        // 检查userId是否已存在
        Account existing = accountMapper.selectById(dto.getUserId());
        if (existing != null) {
            throw new BusinessException(ErrorCode.ACCOUNT_ALREADY_EXIST);
        }

        // 插入im_account表
        Account account = new Account();
        account.setUserId(dto.getUserId());
        account.setNickname(dto.getNickname());
        account.setStatus(0);
        account.setCreateTime(LocalDateTime.now());
        account.setUpdateTime(LocalDateTime.now());
        accountMapper.insert(account);

        // 创建空的Profile记录
        Profile profile = new Profile();
        profile.setUserId(dto.getUserId());
        profile.setNickname(dto.getNickname());
        profile.setUpdateTime(LocalDateTime.now());
        profileMapper.insert(profile);
    }

    @Override
    public void batchImportAccount(BatchAccountImportDto dto) {
        List<AccountImportDto> accounts = dto.getAccounts();
        if (accounts == null || accounts.isEmpty()) {
            return;
        }
        for (AccountImportDto item : accounts) {
            try {
                importAccount(item);
            } catch (BusinessException e) {
                // 跳过已存在的账号
                if (e.getErrorCode() == ErrorCode.ACCOUNT_ALREADY_EXIST) {
                    log.warn("批量导入跳过已存在的账号: {}", item.getUserId());
                } else {
                    throw e;
                }
            }
        }
    }

    @Override
    public AccountVo getAccount(String userId) {
        Account account = accountMapper.selectById(userId);
        if (account == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_EXIST);
        }
        AccountVo vo = new AccountVo();
        BeanUtils.copyProperties(account, vo);
        return vo;
    }

    @Override
    @Transactional
    public void deleteAccount(String userId) {
        Account account = accountMapper.selectById(userId);
        if (account == null) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_EXIST);
        }
        // 物理删除账号
        accountMapper.deleteById(userId);
        // 物理删除profile
        profileMapper.deleteById(userId);
    }

    @Override
    public OnlineStatusVo getOnlineStatus(String userId) {
        OnlineStatusVo vo = new OnlineStatusVo();
        vo.setUserId(userId);
        String key = "im:online:" + userId;
        Boolean online = stringRedisTemplate.hasKey(key);
        vo.setOnline(Boolean.TRUE.equals(online));
        return vo;
    }

    @Override
    public List<AccountVo> searchByNickname(String nickname) {
        LambdaQueryWrapper<Account> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Account::getNickname, nickname)
               .last("LIMIT 20");
        List<Account> accounts = accountMapper.selectList(wrapper);
        return accounts.stream().map(a -> {
            AccountVo vo = new AccountVo();
            BeanUtils.copyProperties(a, vo);
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }
}
