package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * 登录
     *
     * @param employeeLoginDTO
     * @return
     */
    @PostMapping("/login")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("员工登录：{}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }

    /**
     * 退出
     *
     * @return
     */
    @PostMapping("/logout")
    public Result<String> logout() {
        return Result.success();
    }
    @PostMapping
    public Result save(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
        log.info("新增员工为：{}", employeeLoginDTO);
        employeeService.save(employeeLoginDTO);
        return Result.success();
    }
    @GetMapping
    public Result<PageResult> pageQuery(EmployeePageQueryDTO employeePageQueryDTO) {
        log.info("分页查询的传参：{}", employeePageQueryDTO);
        PageResult PageResult = employeeService.pageQuery(employeePageQueryDTO);
        return Result.success(PageResult);
    }
    @PostMapping("/status/{status}")
    public Result starOrStop(@PathVariable("status") Integer status,Long id) {
        log.info("这里是启动和禁用操作{},{}", status,id);
        employeeService.starOrStop(status,id);
        return  Result.success();
    }

    @GetMapping("/{id}")
    public Result<Employee> getById(@PathVariable("id") Long id) {
        Employee employee=employeeService.getById(id);
        return Result.success(employee);
    }
    @GetMapping
    public Result update(EmployeeDTO employeeDTO) {
        log.info("更新操作{}", employeeDTO);
        employeeService.update(employeeDTO);
        return Result.success();
    }
}
