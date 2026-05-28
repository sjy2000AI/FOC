package com.ruoyi.file.config;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: AWS配置类
 * @date 2024/1/8 14:13
 */
@Configuration
public class AwsConfig {
    /**
     * 连接aws的access key
     */
    @Value("${amazon.aws.access_key}")
    private String accessKey;
    /**
     * 连接aws的access secret
     */
    @Value("${amazon.aws.secret_key}")
    private String secretKey;

    /**
     * s3地址
     */
    @Value("${amazon.s3.endpoint}")
    private String endpoint;
    /**
     * 连接aws s3的region
     */
    @Value("${amazon.s3.region}")
    private String region;

    @Bean
    public AmazonS3 awsS3Client(){
        AWSCredentials credentials = new BasicAWSCredentials(this.accessKey, this.secretKey);
        return AmazonS3ClientBuilder.standard()
                .withCredentials(new AWSStaticCredentialsProvider(credentials))
                .withEndpointConfiguration(new AwsClientBuilder.EndpointConfiguration(endpoint, region))
                .build();
    }
}
