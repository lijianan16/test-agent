package com.yupi.yuaiagent.app;

import cn.hutool.core.lang.UUID;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TestAppTest {
    @Resource
    private TestApp testApp;

    @Test
    void doChat() {
        String chatId = UUID.randomUUID().toString();
        //第一轮
        String message = "帮我写一个性能测试方案中的测试目的";
        String answer = testApp.doChat(message, chatId);
//        //第二轮
//        message = "1、需要性能测试的接口或者页面:(接口提供接口url+入参)\n" +
//                "(1)首页访问：\n" +
//                "http://219.232.220.140/mlds2#/home\n" +
//                "(2)登录；\n" +
//                "(3)数据角：数据上传；\n" +
//                "(4)任务执行：包括“金属材料机理分析”一个任务类型的4个步骤；\n" +
//                "\n" +
//                "2、需要压的并发用户数；(如果不确定，可提供业务量描述信息)\n" +
//                "40用户\n" +
//                "\n" +
//                "3、页面或者接口平均响应时间指标；（接口类默认小于3s）;\n" +
//                "这是需求内容、";
//        answer = testApp.doChat(message, chatId);
//        Assertions.assertNotNull(answer);
//
//        //第三轮
//         message = "帮我把测试场景设计的更详细一点";
//         answer = testApp.doChat(message, chatId);
        System.out.println(answer);



    }

    @Test
    void doChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        //第一轮
        String message = "帮我写一个性能测试方案中的测试目的，项目名称为：材料性能机理分析系统（MLDS02），需求具体内容为：1、需要性能测试的接口或者页面:(接口提供接口url+入参)\n" +
                "(1)首页访问：\n" +
                "http://219.232.220.140/mlds2#/home\n" +
                "(2)登录；\n" +
                "(3)数据角：数据上传；\n" +
                "(4)任务执行：包括“金属材料机理分析”一个任务类型的4个步骤；\n" +
                "\n" +
                "2、需要压的并发用户数；(如果不确定，可提供业务量描述信息)\n" +
                "40用户\n" +
                "\n" +
                "3、页面或者接口平均响应时间指标；（接口类默认小于3s）;\n"+
                "注意不要显示think标签思考过程，直接给结果即可";

        TestApp .TestReport testReport = testApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(testReport);

    }
}