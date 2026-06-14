package com.yb.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yb.entity.ComprehensiveRankingEntity;
import com.yb.entity.ExamScoreEntity;
import com.yb.service.ComprehensiveRankingService;
import com.yb.service.CounselorService;
import com.yb.service.ExamScoreService;
import com.yb.utils.PageUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 验证学生端学业数据仅按本人学号（及辅导员按账号）过滤。
 */
@WebMvcTest(controllers = {ExamScoreController.class, ComprehensiveRankingController.class})
@AutoConfigureMockMvc(addFilters = false)
class StudentDataScopeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExamScoreService examScoreService;
    @MockBean
    private CounselorService counselorService;
    @MockBean
    private ComprehensiveRankingService comprehensiveRankingService;

    private static PageUtils emptyPage() {
        return new PageUtils(new Page<>());
    }

    @Test
    void examScorePage_studentOnlyOwnRecords() throws Exception {
        when(examScoreService.queryPage(any(), any())).thenReturn(emptyPage());

        mockMvc.perform(get("/examScore/page")
                        .sessionAttr("tableName", "student")
                        .sessionAttr("username", "004")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk());

        var wrapperCaptor = org.mockito.ArgumentCaptor.forClass(QueryWrapper.class);
        verify(examScoreService).queryPage(any(), wrapperCaptor.capture());
        @SuppressWarnings("unchecked")
        QueryWrapper<ExamScoreEntity> wrapper = wrapperCaptor.getValue();
        assertTrue(wrapper.getParamNameValuePairs().containsKey("MPGENVAL1"));
        assertEquals("004", wrapper.getParamNameValuePairs().get("MPGENVAL1"));
    }

    @Test
    void examScoreList_studentOnlyOwnRecords() throws Exception {
        when(examScoreService.queryPage(any(), any())).thenReturn(emptyPage());

        mockMvc.perform(get("/examScore/list")
                        .sessionAttr("tableName", "student")
                        .sessionAttr("username", "004")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk());

        var wrapperCaptor = org.mockito.ArgumentCaptor.forClass(QueryWrapper.class);
        verify(examScoreService).queryPage(any(), wrapperCaptor.capture());
        assertEquals("004", wrapperCaptor.getValue().getParamNameValuePairs().get("MPGENVAL1"));
    }

    @Test
    void comprehensiveRankingPage_studentOnlyOwnRecords() throws Exception {
        when(comprehensiveRankingService.queryPage(any(), any())).thenReturn(emptyPage());

        mockMvc.perform(get("/comprehensiveRanking/page")
                        .sessionAttr("tableName", "student")
                        .sessionAttr("username", "004")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk());

        var wrapperCaptor = org.mockito.ArgumentCaptor.forClass(QueryWrapper.class);
        verify(comprehensiveRankingService).queryPage(any(), wrapperCaptor.capture());
        @SuppressWarnings("unchecked")
        QueryWrapper<ComprehensiveRankingEntity> wrapper = wrapperCaptor.getValue();
        assertEquals("004", wrapper.getParamNameValuePairs().get("MPGENVAL1"));
    }

    @Test
    void comprehensiveRankingList_studentByStudentNoNotWholeClass() throws Exception {
        when(comprehensiveRankingService.queryPage(any(), any())).thenReturn(emptyPage());

        mockMvc.perform(get("/comprehensiveRanking/list")
                        .sessionAttr("tableName", "student")
                        .sessionAttr("username", "004")
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk());

        var wrapperCaptor = org.mockito.ArgumentCaptor.forClass(QueryWrapper.class);
        verify(comprehensiveRankingService).queryPage(any(), wrapperCaptor.capture());
        QueryWrapper<ComprehensiveRankingEntity> wrapper = wrapperCaptor.getValue();
        assertEquals("004", wrapper.getParamNameValuePairs().get("MPGENVAL1"));
        // 不应再按班级 class_name 过滤全班
        assertTrue(wrapper.getSqlSegment() == null || !wrapper.getSqlSegment().contains("class_name"));
    }
}
