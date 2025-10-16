package com.example.controller;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.example.common.Result;
import com.example.entity.Employee;
import com.example.service.EmployeeService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Resource
    private EmployeeService employeeService;

    @PostMapping("/add")
    public Result add(@RequestBody Employee employee) {
        employeeService.add(employee);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody Employee employee) {
        employeeService.update(employee);
        return Result.success();
    }

    @DeleteMapping("/deleteById/{id}")
    public Result deleteById(@PathVariable Integer id) {
        employeeService.deleteById(id);
        return Result.success();
    }

    /*
    批量刪除數據
     */
    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids) { //必須用@RequestBody接受數組
        employeeService.deleteBatch(ids);
        return Result.success();
    }


    @GetMapping("/selectAll")
    public Result selectAll(Employee employee) {
        List<Employee> list = employeeService.selectAll();
        return Result.success(list);
    }

    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        Employee employee = employeeService.selectById(id);
        return Result.success(employee);
    }

    /**
     * 分頁查詢的數據
     * pageNum: 當前頁碼
     * pageSize: 每頁的個數
     */

    @GetMapping("/selectPage")
    public Result selectPage(Employee employee,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Employee> pageInfo = employeeService.selectPage(pageNum, pageSize);
        return Result.success(pageInfo);
    }

    /*
    導出excel，1 拿到所有員工數據
    2 構建 Excelwriter在內存操作，寫出到瀏覽器
    3 設置中文表頭
    4 寫出數據到writer
    5 設置輸出的文件名稱以及輸出流的頭信息 設置瀏覽器響應格式
    6 寫出到輸出流 並關閉writer
     */
    @GetMapping("/export")
    public void export(HttpServletResponse response) throws Exception {
        List<Employee> employeeList = employeeService.selectAll();
        ExcelWriter writer = ExcelUtil.getWriter(true);
        writer.addHeaderAlias("username", "賬號");
        writer.addHeaderAlias("name", "名稱");
        writer.addHeaderAlias("sex", "性別");
        writer.addHeaderAlias("no", "工號");
        writer.addHeaderAlias("age", "年齡");
        writer.addHeaderAlias("description", "個人介紹");
        writer.addHeaderAlias("departmentName", "部門");
        writer.setOnlyAlias(true); // 只設置加了別名的字段
        writer.write(employeeList, true);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        String fileName = URLEncoder.encode("員工信息", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment; filename=employee.xlsx" + fileName + ".xlsx");
        ServletOutputStream os = response.getOutputStream();
        writer.flush(os);
        writer.close();
    }

    /*
    excel導入
    1 拿到輸入流 構建reader
    2 讀取excel裡的數據
    3 寫入list數據到數據庫
     */
    @PostMapping("/import")
    public Result importData(MultipartFile file) throws Exception {
        InputStream inputStream = file.getInputStream();
        ExcelReader reader = ExcelUtil.getReader(inputStream);
        reader.addHeaderAlias("賬號", "username");
        reader.addHeaderAlias("名稱", "name");
        reader.addHeaderAlias("性別", "sex");
        reader.addHeaderAlias("工號", "no");
        reader.addHeaderAlias("年齡", "age");
        reader.addHeaderAlias("個人介紹", "description");
        reader.addHeaderAlias("部門", "departmentName");
        List<Employee> employees = reader.readAll(Employee.class);
        for (Employee employee : employees) {
            employeeService.add(employee);
        }
        return Result.success();
    }
}
