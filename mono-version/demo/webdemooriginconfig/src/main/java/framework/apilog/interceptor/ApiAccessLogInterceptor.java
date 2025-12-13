package framework.apilog.interceptor;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.resource.ResourceUtil;
import cn.hutool.core.util.StrUtil;


import com.mwu.one.framework.hutoolcommon.util.servlet.ServletUtils;
import com.mwu.one.framework.hutoolcommon.util.spring.SpringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * API 访问日志 Interceptor
 *
 * 目的：在非 prod 环境时，打印 request 和 response 两条日志到日志文件（控制台）中。
 *
 * @author 芋道源码
 */

/*

使用场景与价值
1. 开发调试场景
[preHandle][开始请求 URL(/api/users) 参数({"name":"张三"})]
	Controller 方法路径：com.example.controller.UserController(UserController.java:45)
[afterCompletion][完成请求 URL(/api/users) 耗时(156 ms)]
2. 性能分析场景
请求耗时统计：精确到毫秒的执行时间
瓶颈识别：快速定位耗时较长的接口
优化指导：为性能优化提供数据支持
3. 问题排查场景
方法定位：直接点击跳转到 Controller 方法
参数追踪：完整的请求参数记录
异常分析：结合异常信息进行问题定位
设计哲学总结
这个 Interceptor 体现了 开发者友好 的设计理念：

智能环境感知：根据环境自动调整功能
非侵入式设计：不影响业务逻辑，纯粹的辅助功能
IDE 集成友好：输出格式支持 IDE 点击跳转
性能优先：生产环境零开销，开发环境高效率
容错健壮：异常情况下不影响核心功能
 */
@Slf4j
public class ApiAccessLogInterceptor implements HandlerInterceptor {

    public static final String ATTRIBUTE_HANDLER_METHOD = "HANDLER_METHOD";

    private static final String ATTRIBUTE_STOP_WATCH = "ApiAccessLogInterceptor.StopWatch";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 记录 HandlerMethod，提供给 ApiAccessLogFilter 使用
        HandlerMethod handlerMethod = handler instanceof HandlerMethod ? (HandlerMethod) handler : null;
        if (handlerMethod != null) {
            request.setAttribute(ATTRIBUTE_HANDLER_METHOD, handlerMethod);
        }

        /*
        // 2. 开发环境调试日志
    if (!SpringUtils.isProd()) {
        // 请求参数收集和日志输出
        // 性能计时器启动
        // Controller 方法路径定位
    }
         */
        // 打印 request 日志
        if (!SpringUtils.isProd()) {
            Map<String, String> queryString = ServletUtils.getParamMap(request);
            String requestBody = ServletUtils.isJsonRequest(request) ? ServletUtils.getBody(request) : null;
            if (CollUtil.isEmpty(queryString) && StrUtil.isEmpty(requestBody)) {
                log.info("[preHandle][开始请求 URL({}) 无参数]", request.getRequestURI());
            } else {
                log.info("[preHandle][开始请求 URL({}) 参数({})]", request.getRequestURI(),
                        StrUtil.blankToDefault(requestBody, queryString.toString()));
            }
            // 计时
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            request.setAttribute(ATTRIBUTE_STOP_WATCH, stopWatch);
            // 打印 Controller 路径
            printHandlerMethodPosition(handlerMethod);
        }
        return true;
    }

    /*

    性能监控设计：

精确计时：使用 Spring 的 StopWatch 进行毫秒级精度计时
生命周期管理：在 preHandle 中启动，在 afterCompletion 中停止
异常兼容：即使发生异常也能正确记录耗时
     */

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 打印 response 日志
        if (!SpringUtils.isProd()) {
            StopWatch stopWatch = (StopWatch) request.getAttribute(ATTRIBUTE_STOP_WATCH);
            stopWatch.stop();
            log.info("[afterCompletion][完成请求 URL({}) 耗时({} ms)]",
                    request.getRequestURI(), stopWatch.getTotalTimeMillis());
        }
    }

    /**
     * 打印 Controller 方法路径
     */

    /*

    定位策略分析：

步骤	操作	目的
1. 源码路径转换	/target/classes/ → /src/main/java/	访问开发环境源码
2. 方法名匹配	contains(" " + method.getName() + "(")	简单但有效的方法定位
3. 行号计算	i + 1	从 0 开始的索引转换为行号
4. 格式化输出	ClassName.java:123	IDE 可点击跳转的格式
     */
    private void printHandlerMethodPosition(HandlerMethod handlerMethod) {
        if (handlerMethod == null) {
            return;
        }
        Method method = handlerMethod.getMethod();
        Class<?> clazz = method.getDeclaringClass();
        try {
            // 获取 method 的 lineNumber
            List<String> clazzContents = FileUtil.readUtf8Lines(
                    ResourceUtil.getResource(null, clazz).getPath().replace("/target/classes/", "/src/main/java/")
                            + clazz.getSimpleName() + ".java");
            Optional<Integer> lineNumber = IntStream.range(0, clazzContents.size())
                    .filter(i -> clazzContents.get(i).contains(" " + method.getName() + "(")) // 简单匹配，不考虑方法重名
                    .mapToObj(i -> i + 1) // 行号从 1 开始
                    .findFirst();
            if (!lineNumber.isPresent()) {
                return;
            }
            // 打印结果
            System.out.printf("\tController 方法路径：%s(%s.java:%d)\n", clazz.getName(), clazz.getSimpleName(), lineNumber.get());
        } catch (Exception ignore) {
            // 忽略异常。原因：仅仅打印，非重要逻辑
        }
    }

}
