package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.CheckinCreateDto;
import com.ycl.timetrack.service.entity.CheckinRecord;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface CheckinService {
    CheckinRecord publish(Long userId, CheckinCreateDto dto);
    List<CheckinRecord> getMonthly(Long userId, Integer year, Integer month);
    String uploadMedia(Long userId, MultipartFile file);
}
