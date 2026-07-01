package com.tool;

import cn.hutool.core.io.resource.ClassPathResource;
import jakarta.annotation.PostConstruct;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 启动程序
 * 
 * @author ruoyi
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class }, scanBasePackages = {"com.tool"})
@EnableScheduling   // 启用定时任务
public class ToolApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(ToolApplication.class, args);
        // 启动成功打印 ASCII 图案
        System.out.println("\n" +
                " TTTTT  OOO   OOO   L    \n" +
                "   T   O   O O   O  L    \n" +
                "   T   O   O O   O  L    \n" +
                "   T   O   O O   O  L    \n" +
                "   T    OOO   OOO   LLLLL\n" +
                "\n:: Tool 项目启动成功 ::\n");
    }

//    @PostConstruct
//    public void testCert() {
//        ClassPathResource classPathResource = new ClassPathResource("cert/apiclient_key.pem");
//        System.out.println("证书存在: " + classPathResource.getFile().exists());
//    }
}
