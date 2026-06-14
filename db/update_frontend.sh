#!/bin/bash
# Update frontend files from pinyin to English names
set -e

BASE="$(pwd)"
ADMIN="$BASE/src/main/resources/admin"
FRONT="$BASE/src/main/resources/front"

echo "Working from: $BASE"

echo "=== Phase 1: Rename config directories ==="

# admin config dirs
for dir in "$ADMIN/src/config"; do
    cd "$dir"
    mv banji schoolClass 2>/dev/null || true
    mv banjigonggao classAnnouncement 2>/dev/null || true
    mv discusspingyitoupiao reviewDiscussion 2>/dev/null || true
    mv fudaoyuan counselor 2>/dev/null || true
    mv jiaowu academicAffairs 2>/dev/null || true
    mv kaoshichengji examScore 2>/dev/null || true
    mv pingdingjieguo evaluationResult 2>/dev/null || true
    mv pingyitoupiao reviewVote 2>/dev/null || true
    mv shenqingxinxi applicationInfo 2>/dev/null || true
    mv smsregistercode smsVerificationCode 2>/dev/null || true
    mv toupiaoxinxi voteInfo 2>/dev/null || true
    mv xuesheng student 2>/dev/null || true
    mv yewuxinxi businessInfo 2>/dev/null || true
    mv yiyichuli objectionProcess 2>/dev/null || true
    mv yiyixinxi objectionInfo 2>/dev/null || true
    mv yuanxixinxi departmentInfo 2>/dev/null || true
    mv zonghepaiming comprehensiveRanking 2>/dev/null || true
done

# front config dirs
for dir in "$FRONT/src/config"; do
    cd "$dir"
    mv banji schoolClass 2>/dev/null || true
    mv banjigonggao classAnnouncement 2>/dev/null || true
    mv discusspingyitoupiao reviewDiscussion 2>/dev/null || true
    mv fudaoyuan counselor 2>/dev/null || true
    mv jiaowu academicAffairs 2>/dev/null || true
    mv kaoshichengji examScore 2>/dev/null || true
    mv pingdingjieguo evaluationResult 2>/dev/null || true
    mv pingyitoupiao reviewVote 2>/dev/null || true
    mv shenqingxinxi applicationInfo 2>/dev/null || true
    mv smsregistercode smsVerificationCode 2>/dev/null || true
    mv toupiaoxinxi voteInfo 2>/dev/null || true
    mv xuesheng student 2>/dev/null || true
    mv yewuxinxi businessInfo 2>/dev/null || true
    mv yiyichuli objectionProcess 2>/dev/null || true
    mv yiyixinxi objectionInfo 2>/dev/null || true
    mv yuanxixinxi departmentInfo 2>/dev/null || true
    mv zonghepaiming comprehensiveRanking 2>/dev/null || true
done

cd "$BASE"
echo "Directories renamed."

echo "=== Phase 2: Update file contents ==="

# Helper: run sed on all .js and .vue files in admin and front
run_sed() {
    local pattern="$1"
    find "$ADMIN" "$FRONT" -type f \( -name "*.js" -o -name "*.vue" \) -exec sed -i "$pattern" {} + 2>/dev/null || true
}

echo "Step 1: Unambiguous field name replacements..."

run_sed 's/xueshengxingming/studentName/g'
run_sed 's/jiaowuzhanghao/academicAccount/g'
run_sed 's/jiaowuxingming/academicName/g'
run_sed 's/fudaozhanghao/counselorAccount/g'
run_sed 's/fudaoxingming/counselorName/g'
run_sed 's/xuehao/studentNo/g'
run_sed 's/alljine/totalAmount/g'
run_sed 's/yewumingcheng/businessName/g'
run_sed 's/tijiaoshijian/submitTime/g'
run_sed 's/kaoshishijian/examTime/g'
run_sed 's/toupiaoshijian/voteTime/g'
run_sed 's/shenqingshijian/applicationTime/g'
run_sed 's/fabushijian/publishTime/g'
run_sed 's/bangongdidian/officeLocation/g'
run_sed 's/shangchuanwenjian/uploadedFile/g'
run_sed 's/wenjianleixing/fileType/g'
run_sed 's/shensucailiao/appealMaterial/g'
run_sed 's/shensushijian/appealTime/g'
run_sed 's/neirong/content/g'
run_sed 's/tupian/picture/g'
run_sed 's/suoxuwenjian/requiredFile/g'
run_sed 's/dianhua/phone/g'
run_sed 's/shouji/phone/g'
run_sed 's/mima/password/g'
run_sed 's/youxiang/email/g'
run_sed 's/nianling/age/g'
run_sed 's/xingbie/gender/g'
run_sed 's/zhuangtai/status/g'
run_sed 's/clicktime/clickTime/g'
run_sed 's/clicknum/clickCount/g'
run_sed 's/storeupnum/storeupCount/g'
run_sed 's/thumbsupnum/thumbsUpCount/g'
run_sed 's/crazilynum/crazyCount/g'
run_sed 's/istop/isTop/g'
run_sed 's/discussnum/discussCount/g'
run_sed 's/sfsh/auditStatus/g'
run_sed 's/shhf/auditReply/g'
run_sed 's/touxiang/avatar/g'
run_sed 's/piaoshu/voteCount/g'
run_sed 's/chengji/score/g'
run_sed 's/xuefen/credit/g'
run_sed 's/paiming/ranking/g'
run_sed 's/biaoti/title/g'
run_sed 's/jine/amount/g'
run_sed 's/reversetime/reverseTime/g'

echo "Step 2: Field-context banji → className (before table rename)..."

run_sed "s/columnName: 'banji'/columnName: 'className'/g"
run_sed 's/columnName: "banji"/columnName: "className"/g'
run_sed "s/refColumn: 'banji'/refColumn: 'className'/g"
run_sed 's/refColumn: "banji"/refColumn: "className"/g'
run_sed "s/titleName: 'banji'/titleName: 'className'/g"
run_sed 's/titleName: "banji"/titleName: "className"/g'

echo "Step 3: Field-context yuanxi → department..."

run_sed "s/columnName: 'yuanxi'/columnName: 'department'/g"
run_sed 's/columnName: "yuanxi"/columnName: "department"/g'
run_sed "s/refColumn: 'yuanxi'/refColumn: 'department'/g"
run_sed 's/refColumn: "yuanxi"/refColumn: "department"/g'
run_sed "s/titleName: 'yuanxi'/titleName: 'department'/g"
run_sed 's/titleName: "yuanxi"/titleName: "department"/g'

echo "Step 4: Table name replacements (longest first)..."

run_sed 's/discusspingyitoupiao/reviewDiscussion/g'
run_sed 's/pingdingjieguo/evaluationResult/g'
run_sed 's/pingyitoupiao/reviewVote/g'
run_sed 's/shenqingxinxi/applicationInfo/g'
run_sed 's/zonghepaiming/comprehensiveRanking/g'
run_sed 's/banjigonggao/classAnnouncement/g'
run_sed 's/kaoshichengji/examScore/g'
run_sed 's/toupiaoxinxi/voteInfo/g'
run_sed 's/yuanxixinxi/departmentInfo/g'
run_sed 's/yiyichuli/objectionProcess/g'
run_sed 's/yiyixinxi/objectionInfo/g'
run_sed 's/yewuxinxi/businessInfo/g'
run_sed 's/smsregistercode/smsVerificationCode/g'

# xuesheng → student (xueshengxingming already handled in step 1)
run_sed 's/xuesheng/student/g'

# fudaoyuan → counselor (fudaozhanghao/fudaoxingming already handled)
run_sed 's/fudaoyuan/counselor/g'

# jiaowu → academicAffairs (jiaowuzhanghao/jiaowuxingming already handled)
run_sed 's/jiaowu/academicAffairs/g'

# banji → schoolClass (field contexts [columnName, refColumn, titleName] already handled in step 2)
# Remaining banji occurrences are table references
run_sed "s/'banji'/'schoolClass'/g"
run_sed 's/"banji"/"schoolClass"/g'
run_sed 's/\/banji/\/schoolClass/g'

echo "Step 5: Fix titleNames/subTitleNames/searchNames with schoolClass → className..."

run_sed "s/'schoolClass'/'className'/g"  # in field-name array contexts, schoolClass means className
# But then fix table contexts back:
run_sed "s/tableName: 'className'/tableName: 'schoolClass'/g"
run_sed 's/tableName: "className"/tableName: "schoolClass"/g'
run_sed "s/authTable: 'className'/authTable: 'schoolClass'/g"
run_sed 's/authTable: "className"/authTable: "schoolClass"/g'
run_sed "s/refTable: 'className'/refTable: 'schoolClass'/g"
run_sed 's/refTable: "className"/refTable: "schoolClass"/g'

echo "=== All done ==="
