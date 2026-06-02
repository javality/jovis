package com.jovis.im.controller;

import com.jovis.im.common.Result;
import com.jovis.im.model.vo.RecentContactVo;
import com.jovis.im.service.RecentContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recent-contact")
public class RecentContactController {

    @Autowired
    private RecentContactService recentContactService;

    @GetMapping("/list/{userId}")
    public Result<List<RecentContactVo>> getRecentContactList(@PathVariable String userId) {
        return Result.ok(recentContactService.getRecentContactList(userId));
    }

    @DeleteMapping("/delete")
    public Result<Void> deleteRecentContact(@RequestParam String userId,
                                            @RequestParam String contactId,
                                            @RequestParam Integer contactType) {
        recentContactService.deleteRecentContact(userId, contactId, contactType);
        return Result.ok();
    }
}
