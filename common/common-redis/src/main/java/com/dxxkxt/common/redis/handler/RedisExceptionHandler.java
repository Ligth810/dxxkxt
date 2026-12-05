package com.dxxkxt.common.redis.handler;

import cn.hutool.http.HttpStatus;
import com.dxxkxt.common.core.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.redisson.client.RedisException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Redis异常处理器
 */
@Slf4j
@RestControllerAdvice
public class RedisExceptionHandler {

    /**
     * 处理 Redisson 分布式锁/Redis 操作异常。
     */
    @ExceptionHandler(RedisException.class)
    public R<Void> handleRedisException(RedisException e) {
        log.error("Redis 操作异常.", e);
        return R.fail(HttpStatus.HTTP_UNAVAILABLE, "系统繁忙，请稍后再试...");
    }

}
