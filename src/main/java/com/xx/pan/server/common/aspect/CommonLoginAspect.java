package com.xx.pan.server.common.aspect;

import com.xx.cache.core.CacheConstants;
import com.xx.core.constant.UserModuleConstants;
import com.xx.core.exception.model.ServiceException;
import com.xx.core.jwt.JwtBuilder;
import com.xx.core.jwt.JwtConfig;
import com.xx.core.jwt.JwtTokenResult;
import com.xx.core.rest.R;
import com.xx.core.rest.ResponseCode;
import com.xx.pan.server.common.annotation.LoginIgnore;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Objects;

/**
 * @Description
 * @Date 2025/8/24 22:20
 */
@Component
@Aspect
@Slf4j
public class CommonLoginAspect {

    /**
     * 切点表达式
     * annotation(com.xx.pan.server.common.annotation.LoginIgnore)
     */
    private final static String POINT_CUT = "execution (* com.xx.pan.server.modules.*.controller..*(..))";
//    private final static String POINT_CUT = " @annotation (com.xx.pan.server.common.annotation.LoginIgnore)";
    @Autowired
    private CacheManager cacheManager;

    @Pointcut(value = POINT_CUT)
    public void loginAuth() {
    }

    /**
     * 切面的环绕增强逻辑
     * 1.需要判断需不需要校验登录信息
     * 2.校验登录信息
     * a.获取token从请求头获取参数
     * b.从缓存中获取token,及逆行对比
     * c.解析token
     * d.解析userId缓存线程上下文，提供下游使用
     *
     * @param proceedingJoinPoint
     * @return
     * @throws Throwable
     */

    @Around("loginAuth()")
    public Object loginAuthAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        if (checkNeedCheckLoginInfo(proceedingJoinPoint)) {
            //登录信息校验流程
            ServletRequestAttributes servletRequestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = servletRequestAttributes.getRequest();
            String requestURI = request.getRequestURI();
            log.info("成功拦截到请求，URI:{}", requestURI);
            if (!checkAndSaveUserId(request)) {
                log.warn("成功拦截到请求,URI为:{}，检测到用户未登录，将跳转至登录页面", requestURI);
                return R.fail(ResponseCode.NEED_LOGIN);
            }
            log.info("成功拦截到请求，URI:{},请求通过", requestURI);
        }
        return proceedingJoinPoint.proceed();
    }

    /**
     * 校验token并提取userId
     *
     * @param request
     * @return
     */
    private boolean checkAndSaveUserId(HttpServletRequest request) {
        String accessToken = request.getHeader(UserModuleConstants.LOGIN_AUTH_REQUEST_HEAD_NAME);
        if (StringUtils.isBlank(accessToken)) {
            return false;
        }
//        JwtTokenResult jwtTokenResult = JwtBuilder.analyzeTokenWithRefresh(JwtConfig.builder().accessToken(accessToken).build());
        JwtTokenResult jwtTokenResult = JwtBuilder.analyzeTokenWithRefresh(JwtConfig.builder().accessToken(accessToken).build());
        if (Objects.isNull(jwtTokenResult)) {
            throw new ServiceException("accessToken解析失败");
        }
        String userId = jwtTokenResult.getValue();
        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
        Cache.ValueWrapper valueWrapper = cache.get(UserModuleConstants.USER_LOGIN_JWT_PREFIX + userId);
        Object redisAccessToken = valueWrapper.get();
        if (Objects.isNull(redisAccessToken)) {
            return false;
        }
        if (Objects.equals(redisAccessToken, accessToken)) {
            return true;
        }
        return false;
    }

    /**
     * 保存游湖ID到线程上下文中
     *
     * @param userId
     */
//    private void saveUserId(String userId) {
//        Cache cache = cacheManager.getCache(CacheConstants.CACHE_NAME);
//        UserBean userBean = new UserBean();
//        BaseController.set();
//
//    }

    /**
     * 校验是否需要校验登录信息
     *
     * @param proceedingJoinPoint
     * @return
     */
    private boolean checkNeedCheckLoginInfo(ProceedingJoinPoint proceedingJoinPoint) {
        Signature signature = proceedingJoinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        Method method = methodSignature.getMethod();
        return !method.isAnnotationPresent(LoginIgnore.class);

    }
}
