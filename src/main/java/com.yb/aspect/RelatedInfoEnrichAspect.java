package com.yb.aspect;

import com.yb.utils.PageUtils;
import com.yb.utils.R;
import com.yb.utils.RelatedInfoEnricher;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 接口返回前补全学生/辅导员关联信息；保存前同步写入业务表快照字段。
 */
@Aspect
@Component
public class RelatedInfoEnrichAspect {

    @Autowired
    private RelatedInfoEnricher relatedInfoEnricher;

    @Pointcut("execution(public com.yb.utils.R com.yb.controller..*Controller.*(..))")
    public void controllerReturnsR() {
    }

    @AfterReturning(pointcut = "controllerReturnsR()", returning = "result")
    public void enrichResponse(Object result) {
        if (!(result instanceof R response)) {
            return;
        }
        Object code = response.get("code");
        if (code instanceof Number number && number.intValue() != 0) {
            return;
        }
        relatedInfoEnricher.enrich(response.get("data"));
    }

    @Before("execution(* com.yb.controller..*Controller.save*(..))"
            + " || execution(* com.yb.controller..*Controller.add(..))"
            + " || execution(* com.yb.controller..*Controller.update*(..))")
    public void syncRelatedInfoBeforePersist(JoinPoint joinPoint) {
        for (Object arg : joinPoint.getArgs()) {
            if (isPersistEntity(arg)) {
                relatedInfoEnricher.applyOnSave(arg);
                return;
            }
        }
    }

    private static boolean isPersistEntity(Object arg) {
        if (arg == null) {
            return false;
        }
        if (arg instanceof HttpServletRequest
                || arg instanceof PageUtils
                || arg instanceof R) {
            return false;
        }
        if (arg instanceof String || arg instanceof Number || arg instanceof Boolean) {
            return false;
        }
        if (arg.getClass().isArray() || arg instanceof Iterable<?>) {
            return false;
        }
        return !RelatedInfoEnricher.isSourceEntity(arg);
    }
}
