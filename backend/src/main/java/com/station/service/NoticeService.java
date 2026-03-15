package com.station.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.station.entity.Notice;
import com.station.mapper.NoticeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeService {

    @Autowired
    private NoticeMapper noticeMapper;

    public Page<Notice> getNoticeList(Integer pageNum, Integer pageSize, Integer noticeType, Integer publishStatus) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        if (noticeType != null) {
            wrapper.eq(Notice::getNoticeType, noticeType);
        }
        if (publishStatus != null) {
            wrapper.eq(Notice::getPublishStatus, publishStatus);
        }
        wrapper.orderByDesc(Notice::getPriority).orderByDesc(Notice::getCreateTime);
        return noticeMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    public List<Notice> getPublishedNotices() {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notice::getPublishStatus, 1)
               .orderByDesc(Notice::getPriority)
               .orderByDesc(Notice::getPublishTime);
        return noticeMapper.selectList(wrapper);
    }

    public Notice getNoticeById(Long id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice != null) {
            notice.setViewCount(notice.getViewCount() != null ? notice.getViewCount() + 1 : 1);
            noticeMapper.updateById(notice);
        }
        return notice;
    }

    public boolean addNotice(Notice notice) {
        if (notice.getPublishStatus() == 1 && notice.getPublishTime() == null) {
            notice.setPublishTime(LocalDateTime.now());
        }
        return noticeMapper.insert(notice) > 0;
    }

    public boolean updateNotice(Notice notice) {
        return noticeMapper.updateById(notice) > 0;
    }

    public boolean deleteNotice(Long id) {
        return noticeMapper.deleteById(id) > 0;
    }
}
