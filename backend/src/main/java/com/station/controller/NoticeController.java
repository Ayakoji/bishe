package com.station.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.common.Result;
import com.station.entity.Notice;
import com.station.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告控制器
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询公告（后台）
     */
    @GetMapping("/admin/list")
    public Result<Page<Notice>> getNoticeList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer noticeType,
            @RequestParam(required = false) Integer publishStatus) {
        Page<Notice> page = noticeService.getNoticeList(pageNum, pageSize, noticeType, publishStatus);
        return Result.success(page);
    }

    /**
     * 获取已发布列表（用户端）
     */
    @GetMapping("/list")
    public Result<List<Notice>> getPublishedNotices() {
        List<Notice> notices = noticeService.getPublishedNotices();
        return Result.success(notices);
    }

    /**
     * 获取公告详情
     */
    @GetMapping("/{id}")
    public Result<Notice> getNoticeDetail(@PathVariable Long id) {
        Notice notice = noticeService.getNoticeById(id);
        return Result.success(notice);
    }

    /**
     * 添加公告
     */
    @PostMapping
    public Result<Boolean> addNotice(@RequestBody Notice notice) {
        boolean success = noticeService.addNotice(notice);
        return Result.success(success);
    }

    /**
     * 更新公告
     */
    @PutMapping
    public Result<Boolean> updateNotice(@RequestBody Notice notice) {
        boolean success = noticeService.updateNotice(notice);
        return Result.success(success);
    }

    /**
     * 删除公告
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteNotice(@PathVariable Long id) {
        boolean success = noticeService.deleteNotice(id);
        return Result.success(success);
    }
}
