package com.dxxkxt.selection.vo.selection;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "我的选课数据聚合")
public class MySelectionVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "当前学期ID")
    private Long semesterId;
    @Schema(description = "当前学期名称")
    private String semesterName;
    @Schema(description = "已选课程记录")
    private List<MyRecordVo> records;
    @Schema(description = "预选志愿列表")
    private List<MyWishVo> wishlist;
    @Schema(description = "候补队列列表")
    private List<MyWaitVo> waitlist;
}
