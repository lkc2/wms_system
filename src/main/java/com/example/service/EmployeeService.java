package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.common.Result;
import com.example.entity.Account;
import com.example.entity.Employee;
import com.example.exception.CustomException;
import com.example.mapper.EmployeeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeService {

    @Resource
    private EmployeeMapper employeeMapper;

    public void add(Employee employee) {
        String username = employee.getUsername();  // 賬號
        Employee dbEmployee = employeeMapper.selectByUsername(username);
        if (dbEmployee != null) { //註冊的賬號已存在
            throw new CustomException("500", "賬號已存在，請更換別的賬號");
        }
        Employee dbEmployee1 = employeeMapper.selectByNo(employee.getNo());
        if (dbEmployee1 != null) { // 工號是唯一值
            throw new CustomException("500", "工號已存在，請再次確認是否正確");
        }
        if (StrUtil.isBlank(employee.getPassword())) {  // 密碼沒填
            employee.setPassword("123"); // 默認密碼123
        }
        if (StrUtil.isBlank(employee.getName())) {  // 名字沒填
            employee.setName(employee.getUsername()); // 默認名稱
        }
        employee.setRole("EMP");
        employeeMapper.insert(employee);
    }

    public void update(Employee employee) {
        employeeMapper.updateById(employee);
    }

    public void deleteById(Integer id) {
        employeeMapper.deleteById(id);
    }

    public Employee selectById(Integer id) {
        return employeeMapper.selectById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            this.deleteById(id);
        }
    }

    public List<Employee> selectAll() {
        return employeeMapper.selectAll();
    }

    public PageInfo<Employee> selectPage(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Employee> list = employeeMapper.selectAll();
        return PageInfo.of(list);
    }

    public Employee login(Account account) {
        String username = account.getUsername();
        Employee dbEmployee = employeeMapper.selectByUsername(username);
        if (dbEmployee == null) { // 沒查詢到任何用戶，說明沒有此賬號
            throw new CustomException("500", "賬號不存在");
        }
        // 賬號存在此用戶
        String password = account.getPassword();
        if (!dbEmployee.getPassword().equals(password)) {  //用戶輸入的密碼跟數據庫賬號的密碼不匹配
            throw new CustomException("500", "賬號或密碼錯誤");
        }
        return dbEmployee;
    }

    public void register(Employee employee) {
        this.add(employee);
    }

    public void updatePassword(Account account) {
        Integer id = account.getId();
        Employee employee = this.selectById(id);
        if (!employee.getPassword().equals(account.getPassword())) { // 頁面傳來的原密碼跟數據庫密碼對比，不匹配就報錯
            throw new CustomException("500", "原密碼錯誤");
        }
        employee.setPassword(account.getNewPassword()); // 設置新密碼
        this.update(employee);
    }
}
