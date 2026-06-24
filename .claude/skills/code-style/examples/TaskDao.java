package com.ycl.timetrack.service.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ycl.timetrack.service.entity.Task;
import com.ycl.timetrack.service.mapper.TaskMapper;
import org.springframework.stereotype.Service;

/**
 * Description: 任务数据访问层
 * Author: ycl
 * Date: 2024-01-15
 */
@Service
public class TaskDao extends ServiceImpl<TaskMapper, Task> {
}
