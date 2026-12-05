package com.dxxkxt.teaching.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.teaching.bo.evaluation.EvaluationAdminPageBo;
import com.dxxkxt.teaching.bo.evaluation.EvaluationSaveBo;
import com.dxxkxt.teaching.bo.evaluation.EvaluationUpdateBo;
import com.dxxkxt.teaching.bo.evaluation.MyEvaluationPageBo;
import com.dxxkxt.teaching.bo.evaluation.TeacherEvaluationPageBo;
import com.dxxkxt.teaching.vo.evaluation.EvaluationSummaryVo;
import com.dxxkxt.teaching.vo.evaluation.EvaluationVo;

import java.util.List;

/**
 * 评教服务
 */
public interface EvaluationService {

    /** 学生提交评教 */
    R<String> save(EvaluationSaveBo bo);

    /** 学生修改自己的评教 */
    R<String> update(EvaluationUpdateBo bo);

    /** 学生本人已评列表 */
    R<Page<EvaluationVo>> my(MyEvaluationPageBo bo);

    /** 教师课程评教列表 */
    R<Page<EvaluationVo>> teacherPage(TeacherEvaluationPageBo bo);

    /** 教师各教学班评教汇总 */
    R<List<EvaluationSummaryVo>> teacherSummary();

    /** 管理端全量评教分页 */
    R<Page<EvaluationVo>> adminPage(EvaluationAdminPageBo bo);
}
