package com.sky.service.impl;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.UserNotLoginException;
import com.sky.mapper.UserMapper;
import com.sky.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User login(UserLoginDTO userLoginDTO) throws UserNotLoginException {
        if(userLoginDTO.getUsername()==null||userLoginDTO.getUsername().trim().isEmpty()
                ||userLoginDTO.getPassword()==null||userLoginDTO.getPassword().isEmpty()){
            throw new UserNotLoginException();
        }
        User user=userMapper.getByUsername(userLoginDTO.getUsername().trim());
        if(user==null||user.getPassword()==null
                ||!passwordEncoder.matches(userLoginDTO.getPassword(),user.getPassword())){
            throw new UserNotLoginException();
        }
        return user;
    }
}
