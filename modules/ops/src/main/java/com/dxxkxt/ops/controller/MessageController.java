package com.dxxkxt.ops.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dxxkxt.common.core.domain.R;
import com.dxxkxt.common.log.annotation.Log;
import com.dxxkxt.common.log.enums.BusinessType;
import com.dxxkxt.ops.bo.message.SelectMessageBo;
import com.dxxkxt.ops.service.MessageService;
import com.dxxkxt.ops.vo.message.MessageVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 站内消息（全部只操作当前登录人的消息）
 */
@Validated
@RestController
@RequestMapping("/message")
@Tag(name = "站内消息")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping("/page")
    @Operation(summary = "分页查询本人消息（按创建时间倒序，可筛选已读/未读）")
    @Log(title = "消息分页查询", businessType = BusinessType.SELECT)
    public R<Page<MessageVo>> page(@Valid @RequestBody SelectMessageBo bo) {
        return messageService.page(bo);
    }

    @PostMapping("/read")
    @Operation(summary = "标记单条消息已读")
    @Parameters({
            @Parameter(name = "id", description = "消息id", required = true)
    })
    @Log(title = "标记消息已读", businessType = BusinessType.UPDATE)
    public R<String> read(@Valid @NotNull(message = "消息id不能为空") @RequestParam("id") Long id) {
        return messageService.read(id);
    }

    @PostMapping("/readAll")
    @Operation(summary = "全部消息标记已读")
    @Log(title = "全部消息已读", businessType = BusinessType.UPDATE)
    public R<String> readAll() {
        return messageService.readAll();
    }

    @PostMapping("/unreadCount")
    @Operation(summary = "查询未读消息数（前端角标轮询）")
    @Log(title = "未读消息数查询", businessType = BusinessType.SELECT)
    public R<Long> unreadCount() {
        return messageService.unreadCount();
    }
}
