package com.inspirecamp7.myspringboot4lab.runner;


import com.inspirecamp7.myspringboot4lab.config.MyEnvironment;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import com.inspirecamp7.myspringboot4lab.properties.MyPropProperties;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MyPropRunner implements ApplicationRunner {

    @Value("${myprop.username}")
    private String username;

    @Value("${myprop.port}")
    private int port;

    //Logger
    Logger logger = LoggerFactory.getLogger(MyPropRunner.class);

    // 생성자 주입으로 변경
    private final MyPropProperties myPropProperties;

    // 생성자 주입으로 변경
    private final MyEnvironment myEnvironment;

    @Override
    public void run(ApplicationArguments args){
        logger.debug("username = {}", username);
        logger.debug("port = {}", port);

        logger.info("myPropProperties username = {}", myPropProperties.getUsername());
        logger.info("myPropProperties port = {}", myPropProperties.getPort());

        logger.info("MyEnvironment = {}", myEnvironment);
    }

}
