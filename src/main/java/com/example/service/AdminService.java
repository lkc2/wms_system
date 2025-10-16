package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.entity.Account;
import com.example.entity.Admin;
import com.example.entity.Employee;
import com.example.exception.CustomException;
import com.example.mapper.AdminMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AdminService {

    @Resource
    private AdminMapper adminMapper;

    public void add(Admin admin) {
        String username = admin.getUsername();  // 賬號
        Admin dbAdmin = adminMapper.selectByUsername(username);
        if (dbAdmin != null) { //註冊的賬號已存在
            throw new CustomException("500", "賬號已存在，請更換別的賬號");
        }
        if (StrUtil.isBlank(admin.getPassword())) {  // 密碼沒填
            admin.setPassword("admin"); // 默認密碼 admin
        }
        if (StrUtil.isBlank(admin.getName())) {  // 名字沒填
            admin.setName(admin.getUsername()); // 默認名稱
        }
        admin.setRole("ADMIN");
        adminMapper.insert(admin);
    }

    public void update(Admin admin) {
        adminMapper.updateById(admin);
    }

    public void deleteById(Integer id) {
        adminMapper.deleteById(id);
    }

    public void deleteBatch(List<Integer> ids) {
        for (Integer id : ids) {
            this.deleteById(id);
        }
    }

    public List<Admin> selectAll(Admin admin) {
        return adminMapper.selectAll(admin);
    }

    public Admin selectById(Integer id) {
        return adminMapper.selectById(id);
    }

    public PageInfo<Admin> selectPage(Admin admin, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Admin> list = adminMapper.selectAll(admin);
        return PageInfo.of(list);
    }

    public Admin login(Account account) {
        String username = account.getUsername();
        Admin dbAdmin = adminMapper.selectByUsername(username);
        if (dbAdmin == null) { // 沒查詢到任何用戶，說明沒有此賬號
            throw new CustomException("500", "賬號不存在");
        }
        // 賬號存在此用戶
        String password = account.getPassword();
        if (!dbAdmin.getPassword().equals(password)) {  // 用戶輸入的密碼跟數據庫賬號的密碼不匹配
            throw new CustomException("500", "賬號或密碼錯誤");
        }
        return dbAdmin;
    }

    public void updatePassword(Account account) {
        Integer id = account.getId();
        Admin admin = this.selectById(id);
        if (!admin.getPassword().equals(account.getPassword())) { // 頁面傳來的原密碼跟數據庫密碼對比，不匹配就報錯
            throw new CustomException("500", "原密碼錯誤");
        }
        admin.setPassword(account.getNewPassword()); // 設置新密碼
        this.update(admin);
    }

}
