package runner;


import org.springframework.beans.factory.annotation.Value;

public class MyPropRunner {

    @Value("${myprop.username}")
    private String username;

    @Value("${myprop.port}")
    private String port;

}
