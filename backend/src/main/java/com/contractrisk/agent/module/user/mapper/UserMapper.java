package com.contractrisk.agent.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.contractrisk.agent.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
