package com.contractrisk.agent.module.user.service;

import com.contractrisk.agent.module.user.dto.LoginRequest;
import com.contractrisk.agent.module.user.dto.LoginResponse;

public interface UserService {

    LoginResponse login(LoginRequest request);

    LoginResponse register(LoginRequest request);
}
