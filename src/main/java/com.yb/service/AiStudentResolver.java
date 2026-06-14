package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.StudentEntity;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AiStudentResolver {

    @Autowired
    private StudentService studentService;

    public ResolvedStudent resolve(String studentNo, String studentName) {
        String no = studentNo != null ? studentNo.trim() : "";
        String name = studentName != null ? studentName.trim() : "";
        if (no.isEmpty() && name.isEmpty()) {
            throw new IllegalArgumentException("请提供学号或姓名");
        }

        if (!no.isEmpty()) {
            StudentEntity s = studentService.getOne(
                    new QueryWrapper<StudentEntity>().eq("student_no", no).last("LIMIT 1"));
            if (s == null) {
                throw new IllegalArgumentException("未找到学号为 " + no + " 的学生");
            }
            return new ResolvedStudent(s.getStudentNo(), s.getStudentName(), s.getDepartment(), s.getClassName());
        }

        List<StudentEntity> list = studentService.list(new QueryWrapper<StudentEntity>().eq("student_name", name));
        if (list.isEmpty()) {
            throw new IllegalArgumentException("未找到姓名为「" + name + "」的学生");
        }
        if (list.size() > 1) {
            String nos = list.stream().map(StudentEntity::getStudentNo).collect(Collectors.joining("、"));
            throw new IllegalArgumentException("姓名「" + name + "」匹配多名学生：" + nos + "，请提供学号");
        }
        StudentEntity s = list.get(0);
        return new ResolvedStudent(s.getStudentNo(), s.getStudentName(), s.getDepartment(), s.getClassName());
    }

    public record ResolvedStudent(String studentNo, String studentName, String department, String className) {}
}
