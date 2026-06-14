package com.yb.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.AcademicAffairsEntity;
import com.yb.entity.CounselorEntity;
import com.yb.entity.StudentEntity;
import com.yb.service.AcademicAffairsService;
import com.yb.service.CounselorService;
import com.yb.service.StudentService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 业务表展示/保存时，学生相关字段从 student 表同步，辅导员/教务相关字段从对应主表同步。
 */
@Component
public class RelatedInfoEnricher {

    private static final Set<Class<?>> SOURCE_ENTITIES = Set.of(
            StudentEntity.class,
            CounselorEntity.class,
            AcademicAffairsEntity.class
    );

    @Autowired
    private StudentService studentService;

    @Autowired
    private CounselorService counselorService;

    @Autowired
    private AcademicAffairsService academicAffairsService;

    public static boolean isSourceEntity(Object entity) {
        return entity != null && SOURCE_ENTITIES.contains(entity.getClass());
    }

    public void enrich(Object data) {
        if (data == null) {
            return;
        }
        if (data instanceof PageUtils page) {
            enrichCollection(page.getList());
            return;
        }
        if (data instanceof Collection<?> collection) {
            enrichCollection(collection);
            return;
        }
        enrichOne(data, new HashMap<>(), new HashMap<>(), new HashMap<>());
    }

    public void applyOnSave(Object entity) {
        if (entity == null || isSourceEntity(entity)) {
            return;
        }
        enrichOne(entity, new HashMap<>(), new HashMap<>(), new HashMap<>());
    }

    private void enrichCollection(Collection<?> items) {
        if (items == null || items.isEmpty()) {
            return;
        }
        Map<String, StudentEntity> studentCache = new HashMap<>();
        Map<String, CounselorEntity> counselorCache = new HashMap<>();
        Map<String, AcademicAffairsEntity> academicCache = new HashMap<>();
        for (Object item : items) {
            enrichOne(item, studentCache, counselorCache, academicCache);
        }
    }

    private void enrichOne(Object target,
            Map<String, StudentEntity> studentCache,
            Map<String, CounselorEntity> counselorCache,
            Map<String, AcademicAffairsEntity> academicCache) {
        if (target == null || isSourceEntity(target)) {
            return;
        }

        String studentNo = readString(target, "studentNo");
        if (StringUtils.isNotBlank(studentNo)) {
            StudentEntity student = studentCache.computeIfAbsent(studentNo.trim(), this::loadStudent);
            if (student != null) {
                writeIfWritable(target, "studentName", student.getStudentName());
                writeIfWritable(target, "department", student.getDepartment());
                writeIfWritable(target, "className", student.getClassName());
                writeIfWritable(target, "avatar", normalizeAvatar(student.getAvatar()));
            } else if (hasWritableProperty(target, "avatar")) {
                writeIfWritable(target, "avatar", null);
            }
        }

        String counselorAccount = readString(target, "counselorAccount");
        if (StringUtils.isNotBlank(counselorAccount)) {
            CounselorEntity counselor = counselorCache.computeIfAbsent(counselorAccount.trim(), this::loadCounselor);
            if (counselor != null) {
                writeIfWritable(target, "counselorName", counselor.getCounselorName());
            }
        }

        String academicAccount = readString(target, "academicAccount");
        if (StringUtils.isNotBlank(academicAccount)) {
            AcademicAffairsEntity academic = academicCache.computeIfAbsent(academicAccount.trim(), this::loadAcademic);
            if (academic != null) {
                writeIfWritable(target, "academicName", academic.getAcademicName());
            }
        }
    }

    private StudentEntity loadStudent(String studentNo) {
        return studentService.getOne(new QueryWrapper<StudentEntity>()
                .eq("student_no", studentNo)
                .last("LIMIT 1"));
    }

    private CounselorEntity loadCounselor(String counselorAccount) {
        return counselorService.getOne(new QueryWrapper<CounselorEntity>()
                .eq("counselor_account", counselorAccount)
                .last("LIMIT 1"));
    }

    private AcademicAffairsEntity loadAcademic(String academicAccount) {
        return academicAffairsService.getOne(new QueryWrapper<AcademicAffairsEntity>()
                .eq("academic_account", academicAccount)
                .last("LIMIT 1"));
    }

    static String normalizeAvatar(String avatar) {
        return StringUtils.isBlank(avatar) ? null : avatar.trim();
    }

    private static String readString(Object target, String property) {
        BeanWrapper wrapper = new BeanWrapperImpl(target);
        if (!wrapper.isReadableProperty(property)) {
            return null;
        }
        Object value = wrapper.getPropertyValue(property);
        return value == null ? null : value.toString();
    }

    private static boolean hasWritableProperty(Object target, String property) {
        return new BeanWrapperImpl(target).isWritableProperty(property);
    }

    private static void writeIfWritable(Object target, String property, Object value) {
        BeanWrapper wrapper = new BeanWrapperImpl(target);
        if (wrapper.isWritableProperty(property)) {
            wrapper.setPropertyValue(property, value);
        }
    }
}
