package com.jovis.im.controller;

import com.jovis.im.common.Result;
import com.jovis.im.model.dto.AccountImportDto;
import com.jovis.im.model.dto.BatchAccountImportDto;
import com.jovis.im.model.vo.AccountVo;
import com.jovis.im.model.vo.OnlineStatusVo;
import com.jovis.im.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/import")
    public Result<Void> importAccount(@RequestBody AccountImportDto dto) {
        accountService.importAccount(dto);
        return Result.ok();
    }

    @PostMapping("/batch-import")
    public Result<Void> batchImportAccount(@RequestBody BatchAccountImportDto dto) {
        accountService.batchImportAccount(dto);
        return Result.ok();
    }

    @GetMapping("/{userId}")
    public Result<AccountVo> getAccount(@PathVariable String userId) {
        AccountVo vo = accountService.getAccount(userId);
        return Result.ok(vo);
    }

    @DeleteMapping("/{userId}")
    public Result<Void> deleteAccount(@PathVariable String userId) {
        accountService.deleteAccount(userId);
        return Result.ok();
    }

    @GetMapping("/{userId}/online-status")
    public Result<OnlineStatusVo> getOnlineStatus(@PathVariable String userId) {
        OnlineStatusVo vo = accountService.getOnlineStatus(userId);
        return Result.ok(vo);
    }

    @GetMapping("/search")
    public Result<List<AccountVo>> searchByNickname(@RequestParam String nickname) {
        return Result.ok(accountService.searchByNickname(nickname));
    }
}
