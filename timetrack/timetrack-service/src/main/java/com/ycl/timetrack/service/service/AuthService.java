package com.ycl.timetrack.service.service;

import com.ycl.timetrack.service.dto.LoginDto;
import com.ycl.timetrack.service.dto.SendCodeDto;
import java.util.Map;

public interface AuthService {
    void sendCode(SendCodeDto dto);
    Map<String, Object> login(LoginDto dto);
}
