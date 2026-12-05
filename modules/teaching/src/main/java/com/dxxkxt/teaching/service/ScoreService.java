package com.dxxkxt.teaching.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.teaching.bo.score.AdminScorePageBo;
import com.dxxkxt.teaching.bo.score.MyScorePageBo;
import com.dxxkxt.teaching.bo.score.ScoreClassStudentsBo;
import com.dxxkxt.teaching.bo.score.ScoreSaveBatchBo;
import com.dxxkxt.teaching.bo.score.ScoreSubmitBatchBo;
import com.dxxkxt.teaching.vo.score.AdminScoreVo;
import com.dxxkxt.teaching.vo.score.ClassStudentScoreVo;
import com.dxxkxt.teaching.vo.score.CourseClassItemVo;
import com.dxxkxt.teaching.vo.score.GpaSummaryVo;
import com.dxxkxt.teaching.vo.score.MyScoreVo;
import com.dxxkxt.teaching.vo.score.ScoreDistributionVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 成绩服务
 */
public interface ScoreService {

    /** 教师任教教学班下拉列表 */
    R<List<CourseClassItemVo>> teacherClassList();

    /** 教学班学生名单及成绩 */
    R<List<ClassStudentScoreVo>> classStudents(ScoreClassStudentsBo bo);

    /** 批量保存成绩（草稿） */
    R<String> saveBatch(ScoreSaveBatchBo bo);

    /** 提交成绩（计算等级与绩点） */
    R<String> submitBatch(ScoreSubmitBatchBo bo);

    /** 成绩分布 */
    R<List<ScoreDistributionVo>> distribution(Long courseClassId);

    /** 学生本人成绩分页 */
    R<Page<MyScoreVo>> myScores(MyScorePageBo bo);

    /** 学生GPA汇总 */
    R<GpaSummaryVo> myGpa();

    /** 导出成绩导入模板 */
    void exportTemplate(Long courseClassId);

    /** Excel导入成绩 */
    R<String> importScores(MultipartFile file, Long courseClassId);

    /** 管理端成绩分页 */
    R<Page<AdminScoreVo>> adminPage(AdminScorePageBo bo);
}
