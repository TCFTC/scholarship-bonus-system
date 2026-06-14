-- ============================================
-- Migration: Rename tables and columns from pinyin to English
-- ============================================

-- 1. banji → school_class
ALTER TABLE `banji` RENAME TO `school_class`;
ALTER TABLE `school_class` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `school_class` RENAME COLUMN `addtime` TO `add_time`;

-- 2. banjigonggao → class_announcement
ALTER TABLE `banjigonggao` RENAME TO `class_announcement`;
ALTER TABLE `class_announcement` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `class_announcement` RENAME COLUMN `biaoti` TO `title`;
ALTER TABLE `class_announcement` RENAME COLUMN `neirong` TO `content`;
ALTER TABLE `class_announcement` RENAME COLUMN `fabushijian` TO `publish_time`;
ALTER TABLE `class_announcement` RENAME COLUMN `tupian` TO `picture`;
ALTER TABLE `class_announcement` RENAME COLUMN `fudaozhanghao` TO `counselor_account`;
ALTER TABLE `class_announcement` RENAME COLUMN `fudaoxingming` TO `counselor_name`;
ALTER TABLE `class_announcement` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `class_announcement` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `class_announcement` RENAME COLUMN `reversetime` TO `reverse_time`;

-- 3. discusspingyitoupiao → review_discussion
ALTER TABLE `discusspingyitoupiao` RENAME TO `review_discussion`;
ALTER TABLE `review_discussion` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `review_discussion` RENAME COLUMN `refid` TO `ref_id`;
ALTER TABLE `review_discussion` RENAME COLUMN `userid` TO `user_id`;
ALTER TABLE `review_discussion` RENAME COLUMN `avatarurl` TO `avatar_url`;
ALTER TABLE `review_discussion` RENAME COLUMN `nickname` TO `nickname`;
ALTER TABLE `review_discussion` RENAME COLUMN `content` TO `content`;
ALTER TABLE `review_discussion` RENAME COLUMN `reply` TO `reply`;
ALTER TABLE `review_discussion` RENAME COLUMN `thumbsupnum` TO `thumbs_up_count`;
ALTER TABLE `review_discussion` RENAME COLUMN `crazilynum` TO `crazy_count`;
ALTER TABLE `review_discussion` RENAME COLUMN `istop` TO `is_top`;
ALTER TABLE `review_discussion` RENAME COLUMN `tuserids` TO `tuser_ids`;
ALTER TABLE `review_discussion` RENAME COLUMN `cuserids` TO `cuser_ids`;

-- 4. fudaoyuan → counselor
ALTER TABLE `fudaoyuan` RENAME TO `counselor`;
ALTER TABLE `counselor` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `counselor` RENAME COLUMN `fudaozhanghao` TO `counselor_account`;
ALTER TABLE `counselor` RENAME COLUMN `mima` TO `password`;
ALTER TABLE `counselor` RENAME COLUMN `fudaoxingming` TO `counselor_name`;
ALTER TABLE `counselor` RENAME COLUMN `xingbie` TO `gender`;
ALTER TABLE `counselor` RENAME COLUMN `nianling` TO `age`;
ALTER TABLE `counselor` RENAME COLUMN `dianhua` TO `phone`;
ALTER TABLE `counselor` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `counselor` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `counselor` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `counselor` RENAME COLUMN `bangongdidian` TO `office_location`;

-- 5. jiaowu → academic_affairs
ALTER TABLE `jiaowu` RENAME TO `academic_affairs`;
ALTER TABLE `academic_affairs` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `academic_affairs` RENAME COLUMN `jiaowuzhanghao` TO `academic_account`;
ALTER TABLE `academic_affairs` RENAME COLUMN `mima` TO `password`;
ALTER TABLE `academic_affairs` RENAME COLUMN `jiaowuxingming` TO `academic_name`;
ALTER TABLE `academic_affairs` RENAME COLUMN `xingbie` TO `gender`;
ALTER TABLE `academic_affairs` RENAME COLUMN `nianling` TO `age`;
ALTER TABLE `academic_affairs` RENAME COLUMN `dianhua` TO `phone`;
ALTER TABLE `academic_affairs` RENAME COLUMN `bangongdidian` TO `office_location`;
ALTER TABLE `academic_affairs` RENAME COLUMN `touxiang` TO `avatar`;

-- 6. kaoshichengji → exam_score
ALTER TABLE `kaoshichengji` RENAME TO `exam_score`;
ALTER TABLE `exam_score` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `exam_score` RENAME COLUMN `xuehao` TO `student_no`;
ALTER TABLE `exam_score` RENAME COLUMN `xueshengxingming` TO `student_name`;
ALTER TABLE `exam_score` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `exam_score` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `exam_score` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `exam_score` RENAME COLUMN `chengji` TO `score`;
ALTER TABLE `exam_score` RENAME COLUMN `kaoshishijian` TO `exam_time`;
ALTER TABLE `exam_score` RENAME COLUMN `fudaozhanghao` TO `counselor_account`;
ALTER TABLE `exam_score` RENAME COLUMN `fudaoxingming` TO `counselor_name`;

-- 7. pingdingjieguo → evaluation_result
ALTER TABLE `pingdingjieguo` RENAME TO `evaluation_result`;
ALTER TABLE `evaluation_result` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `evaluation_result` RENAME COLUMN `biaoti` TO `title`;
ALTER TABLE `evaluation_result` RENAME COLUMN `xuehao` TO `student_no`;
ALTER TABLE `evaluation_result` RENAME COLUMN `xueshengxingming` TO `student_name`;
ALTER TABLE `evaluation_result` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `evaluation_result` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `evaluation_result` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `evaluation_result` RENAME COLUMN `piaoshu` TO `vote_count`;
ALTER TABLE `evaluation_result` RENAME COLUMN `tijiaoshijian` TO `submit_time`;
ALTER TABLE `evaluation_result` RENAME COLUMN `fudaozhanghao` TO `counselor_account`;
ALTER TABLE `evaluation_result` RENAME COLUMN `fudaoxingming` TO `counselor_name`;
ALTER TABLE `evaluation_result` RENAME COLUMN `crossuserid` TO `cross_user_id`;
ALTER TABLE `evaluation_result` RENAME COLUMN `crossrefid` TO `cross_ref_id`;
ALTER TABLE `evaluation_result` RENAME COLUMN `sfsh` TO `audit_status`;
ALTER TABLE `evaluation_result` RENAME COLUMN `shhf` TO `audit_reply`;

-- 8. pingyitoupiao → review_vote
ALTER TABLE `pingyitoupiao` RENAME TO `review_vote`;
ALTER TABLE `review_vote` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `review_vote` RENAME COLUMN `biaoti` TO `title`;
ALTER TABLE `review_vote` RENAME COLUMN `xuehao` TO `student_no`;
ALTER TABLE `review_vote` RENAME COLUMN `xueshengxingming` TO `student_name`;
ALTER TABLE `review_vote` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `review_vote` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `review_vote` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `review_vote` RENAME COLUMN `piaoshu` TO `vote_count`;
ALTER TABLE `review_vote` RENAME COLUMN `fabushijian` TO `publish_time`;
ALTER TABLE `review_vote` RENAME COLUMN `fudaozhanghao` TO `counselor_account`;
ALTER TABLE `review_vote` RENAME COLUMN `fudaoxingming` TO `counselor_name`;
ALTER TABLE `review_vote` RENAME COLUMN `discussnum` TO `discuss_count`;

-- 9. shenqingxinxi → application_info
ALTER TABLE `shenqingxinxi` RENAME TO `application_info`;
ALTER TABLE `application_info` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `application_info` RENAME COLUMN `yewumingcheng` TO `business_name`;
ALTER TABLE `application_info` RENAME COLUMN `alljine` TO `total_amount`;
ALTER TABLE `application_info` RENAME COLUMN `wenjianleixing` TO `file_type`;
ALTER TABLE `application_info` RENAME COLUMN `xuehao` TO `student_no`;
ALTER TABLE `application_info` RENAME COLUMN `xueshengxingming` TO `student_name`;
ALTER TABLE `application_info` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `application_info` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `application_info` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `application_info` RENAME COLUMN `shangchuanwenjian` TO `uploaded_file`;
ALTER TABLE `application_info` RENAME COLUMN `shenqingshijian` TO `application_time`;
ALTER TABLE `application_info` RENAME COLUMN `sfsh` TO `audit_status`;
ALTER TABLE `application_info` RENAME COLUMN `shhf` TO `audit_reply`;

-- 10. smsregistercode → sms_verification_code
ALTER TABLE `smsregistercode` RENAME TO `sms_verification_code`;
ALTER TABLE `sms_verification_code` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `sms_verification_code` RENAME COLUMN `mobile` TO `phone`;
ALTER TABLE `sms_verification_code` RENAME COLUMN `role` TO `role`;
ALTER TABLE `sms_verification_code` RENAME COLUMN `code` TO `code`;

-- 11. toupiaoxinxi → vote_info
ALTER TABLE `toupiaoxinxi` RENAME TO `vote_info`;
ALTER TABLE `vote_info` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `vote_info` RENAME COLUMN `biaoti` TO `title`;
ALTER TABLE `vote_info` RENAME COLUMN `xuehao` TO `student_no`;
ALTER TABLE `vote_info` RENAME COLUMN `xueshengxingming` TO `student_name`;
ALTER TABLE `vote_info` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `vote_info` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `vote_info` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `vote_info` RENAME COLUMN `piaoshu` TO `vote_count`;
ALTER TABLE `vote_info` RENAME COLUMN `toupiaoshijian` TO `vote_time`;
ALTER TABLE `vote_info` RENAME COLUMN `fudaozhanghao` TO `counselor_account`;
ALTER TABLE `vote_info` RENAME COLUMN `fudaoxingming` TO `counselor_name`;
ALTER TABLE `vote_info` RENAME COLUMN `crossuserid` TO `cross_user_id`;
ALTER TABLE `vote_info` RENAME COLUMN `crossrefid` TO `cross_ref_id`;

-- 12. xuesheng → student
ALTER TABLE `xuesheng` RENAME TO `student`;
ALTER TABLE `student` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `student` RENAME COLUMN `xuehao` TO `student_no`;
ALTER TABLE `student` RENAME COLUMN `mima` TO `password`;
ALTER TABLE `student` RENAME COLUMN `xueshengxingming` TO `student_name`;
ALTER TABLE `student` RENAME COLUMN `xingbie` TO `gender`;
ALTER TABLE `student` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `student` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `student` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `student` RENAME COLUMN `xuefen` TO `credit`;
ALTER TABLE `student` RENAME COLUMN `mobile` TO `phone`;
ALTER TABLE `student` RENAME COLUMN `pquestion` TO `password_question`;
ALTER TABLE `student` RENAME COLUMN `panswer` TO `password_answer`;

-- 13. yewuxinxi → business_info
ALTER TABLE `yewuxinxi` RENAME TO `business_info`;
ALTER TABLE `business_info` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `business_info` RENAME COLUMN `yewumingcheng` TO `business_name`;
ALTER TABLE `business_info` RENAME COLUMN `jine` TO `amount`;
ALTER TABLE `business_info` RENAME COLUMN `suoxuwenjian` TO `required_file`;
ALTER TABLE `business_info` RENAME COLUMN `tupian` TO `picture`;
ALTER TABLE `business_info` RENAME COLUMN `clicktime` TO `click_time`;
ALTER TABLE `business_info` RENAME COLUMN `storeupnum` TO `storeup_count`;

-- 14. yiyichuli → objection_process
ALTER TABLE `yiyichuli` RENAME TO `objection_process`;
ALTER TABLE `objection_process` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `objection_process` RENAME COLUMN `biaoti` TO `title`;
ALTER TABLE `objection_process` RENAME COLUMN `xuehao` TO `student_no`;
ALTER TABLE `objection_process` RENAME COLUMN `xueshengxingming` TO `student_name`;
ALTER TABLE `objection_process` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `objection_process` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `objection_process` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `objection_process` RENAME COLUMN `fudaozhanghao` TO `counselor_account`;
ALTER TABLE `objection_process` RENAME COLUMN `fudaoxingming` TO `counselor_name`;
ALTER TABLE `objection_process` RENAME COLUMN `shensucailiao` TO `appeal_material`;
ALTER TABLE `objection_process` RENAME COLUMN `shensushijian` TO `appeal_time`;
ALTER TABLE `objection_process` RENAME COLUMN `sfsh` TO `audit_status`;
ALTER TABLE `objection_process` RENAME COLUMN `shhf` TO `audit_reply`;

-- 15. yiyixinxi → objection_info
ALTER TABLE `yiyixinxi` RENAME TO `objection_info`;
ALTER TABLE `objection_info` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `objection_info` RENAME COLUMN `biaoti` TO `title`;
ALTER TABLE `objection_info` RENAME COLUMN `xuehao` TO `student_no`;
ALTER TABLE `objection_info` RENAME COLUMN `xueshengxingming` TO `student_name`;
ALTER TABLE `objection_info` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `objection_info` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `objection_info` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `objection_info` RENAME COLUMN `fudaozhanghao` TO `counselor_account`;
ALTER TABLE `objection_info` RENAME COLUMN `fudaoxingming` TO `counselor_name`;
ALTER TABLE `objection_info` RENAME COLUMN `shensucailiao` TO `appeal_material`;
ALTER TABLE `objection_info` RENAME COLUMN `shensushijian` TO `appeal_time`;
ALTER TABLE `objection_info` RENAME COLUMN `sfsh` TO `audit_status`;
ALTER TABLE `objection_info` RENAME COLUMN `shhf` TO `audit_reply`;

-- 16. yuanxixinxi → department_info
ALTER TABLE `yuanxixinxi` RENAME TO `department_info`;
ALTER TABLE `department_info` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `department_info` RENAME COLUMN `yuanxi` TO `department`;

-- 17. zonghepaiming → comprehensive_ranking
ALTER TABLE `zonghepaiming` RENAME TO `comprehensive_ranking`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `xuehao` TO `student_no`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `xueshengxingming` TO `student_name`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `yuanxi` TO `department`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `banji` TO `class_name`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `xuefen` TO `credit`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `chengji` TO `score`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `paiming` TO `ranking`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `touxiang` TO `avatar`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `fudaozhanghao` TO `counselor_account`;
ALTER TABLE `comprehensive_ranking` RENAME COLUMN `fudaoxingming` TO `counselor_name`;

-- 18. storeup (table name stays, just rename columns)
ALTER TABLE `storeup` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `storeup` RENAME COLUMN `userid` TO `user_id`;
ALTER TABLE `storeup` RENAME COLUMN `refid` TO `ref_id`;
ALTER TABLE `storeup` RENAME COLUMN `tablename` TO `table_name`;
ALTER TABLE `storeup` RENAME COLUMN `name` TO `name`;
ALTER TABLE `storeup` RENAME COLUMN `picture` TO `picture`;
ALTER TABLE `storeup` RENAME COLUMN `type` TO `type`;
ALTER TABLE `storeup` RENAME COLUMN `inteltype` TO `intel_type`;
ALTER TABLE `storeup` RENAME COLUMN `remark` TO `remark`;

-- 19. syslog (table name stays, just rename columns)
ALTER TABLE `syslog` RENAME COLUMN `addtime` TO `add_time`;

-- 20. systemnotice (table name stays, just rename columns)
ALTER TABLE `systemnotice` RENAME COLUMN `addtime` TO `add_time`;

-- 21. token (table name stays, just rename columns)
ALTER TABLE `token` RENAME COLUMN `addtime` TO `add_time`;
ALTER TABLE `token` RENAME COLUMN `userid` TO `user_id`;
ALTER TABLE `token` RENAME COLUMN `tablename` TO `table_name`;
ALTER TABLE `token` RENAME COLUMN `expiratedtime` TO `expirated_time`;
