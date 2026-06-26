package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.CheckinCreateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

/**
 * Description: 打卡服务接口
 * Author: ycl
 * Date: 2026-06-25
 */
public interface CheckinService {

    /**
     * 发布打卡
     * 业务逻辑：创建记录、同步广场、更新目标、更新用户连续打卡
     *
     * @param userId 用户ID
     * @param dto    打卡请求
     * @return 打卡记录
     */
    CheckinRecord publish(Long userId, CheckinCreateDto dto);

    /**
     * 获取月度打卡记录
     *
     * @param userId 用户ID
     * @param year   年份
     * @param month  月份
     * @return 打卡记录列表
     */
    List<CheckinRecord> getMonthly(Long userId, Integer year, Integer month);

    /**
     * 上传打卡媒体文件
     *
     * @param userId 用户ID
     * @param file   媒体文件
     * @return 文件URL
     */
    String uploadMedia(Long userId, MultipartFile file);
}
