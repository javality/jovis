package com.jovis.im.service;

import com.jovis.im.model.dto.AccountImportDto;
import com.jovis.im.model.dto.BatchAccountImportDto;
import com.jovis.im.model.vo.AccountVo;
import com.jovis.im.model.vo.OnlineStatusVo;

import java.util.List;

public interface AccountService {

    void importAccount(AccountImportDto dto);

    void batchImportAccount(BatchAccountImportDto dto);

    AccountVo getAccount(String userId);

    void deleteAccount(String userId);

    OnlineStatusVo getOnlineStatus(String userId);

    List<AccountVo> searchByNickname(String nickname);
}
