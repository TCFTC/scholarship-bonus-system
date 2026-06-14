package com.yb.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yb.entity.ChatMemoryEntity;
import com.yb.entity.ObjectionChatEntity;
import com.yb.entity.ObjectionInfoEntity;
import com.yb.entity.ReviewDiscussionEntity;
import com.yb.entity.StoreupEntity;
import com.yb.entity.StudentEntity;
import com.yb.entity.SystemnoticeEntity;
import com.yb.entity.TokenEntity;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 删除学生时级联清理其业务数据
 */
@Service
public class StudentRelatedDataCleaner {

    @Autowired
    private ExamScoreService examScoreService;
    @Autowired
    private ComprehensiveRankingService comprehensiveRankingService;
    @Autowired
    private ApplicationInfoService applicationInfoService;
    @Autowired
    private ObjectionInfoService objectionInfoService;
    @Autowired
    private ObjectionProcessService objectionProcessService;
    @Autowired
    private ObjectionChatService objectionChatService;
    @Autowired
    private VoteInfoService voteInfoService;
    @Autowired
    private ReviewVoteService reviewVoteService;
    @Autowired
    private EvaluationResultService evaluationResultService;
    @Autowired
    private BonusDistributionService bonusDistributionService;
    @Autowired
    private CertificateMaterialService certificateMaterialService;
    @Autowired
    private DisciplinaryRecordService disciplinaryRecordService;
    @Autowired
    private SmartScreeningService smartScreeningService;
    @Autowired
    private StoreupService storeupService;
    @Autowired
    private ReviewDiscussionService reviewDiscussionService;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private ChatMemoryService chatMemoryService;
    @Autowired
    private SystemnoticeService systemnoticeService;

    public void deleteRelatedData(Collection<StudentEntity> students) {
        if (students == null || students.isEmpty()) {
            return;
        }

        List<String> studentNos = students.stream()
                .map(StudentEntity::getStudentNo)
                .filter(StringUtils::isNotBlank)
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList());

        List<Long> studentIds = students.stream()
                .map(StudentEntity::getId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (!studentNos.isEmpty()) {
            deleteObjectionChats(studentNos);

            removeByStudentNo(examScoreService, studentNos);
            removeByStudentNo(comprehensiveRankingService, studentNos);
            removeByStudentNo(applicationInfoService, studentNos);
            removeByStudentNo(objectionInfoService, studentNos);
            removeByStudentNo(objectionProcessService, studentNos);
            removeByStudentNo(voteInfoService, studentNos);
            removeByStudentNo(reviewVoteService, studentNos);
            removeByStudentNo(evaluationResultService, studentNos);
            removeByStudentNo(bonusDistributionService, studentNos);
            removeByStudentNo(certificateMaterialService, studentNos);
            removeByStudentNo(disciplinaryRecordService, studentNos);
            removeByStudentNo(smartScreeningService, studentNos);

            systemnoticeService.remove(new QueryWrapper<SystemnoticeEntity>()
                    .in("target_user_id", studentNos)
                    .eq("target_role", "student"));

            reviewDiscussionService.remove(new QueryWrapper<ReviewDiscussionEntity>()
                    .in("nickname", studentNos));
        }

        if (!studentIds.isEmpty()) {
            storeupService.remove(new QueryWrapper<StoreupEntity>()
                    .in("user_id", studentIds)
                    .eq("table_name", "student"));

            reviewDiscussionService.remove(new QueryWrapper<ReviewDiscussionEntity>()
                    .in("user_id", studentIds));

            tokenService.remove(new QueryWrapper<TokenEntity>()
                    .in("user_id", studentIds)
                    .eq("table_name", "student"));

            chatMemoryService.remove(new QueryWrapper<ChatMemoryEntity>()
                    .in("user_id", studentIds)
                    .eq("user_role", "student"));
        }
    }

    private void deleteObjectionChats(List<String> studentNos) {
        List<ObjectionInfoEntity> objections = objectionInfoService.list(
                new QueryWrapper<ObjectionInfoEntity>().in("student_no", studentNos));
        if (objections.isEmpty()) {
            return;
        }
        List<Long> objectionIds = objections.stream()
                .map(ObjectionInfoEntity::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!objectionIds.isEmpty()) {
            objectionChatService.remove(new QueryWrapper<ObjectionChatEntity>().in("objection_id", objectionIds));
        }
    }

    private <T> void removeByStudentNo(com.baomidou.mybatisplus.extension.service.IService<T> service, List<String> studentNos) {
        service.remove(new QueryWrapper<T>().in("student_no", studentNos));
    }
}
