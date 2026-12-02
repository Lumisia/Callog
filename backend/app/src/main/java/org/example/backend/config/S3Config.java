package org.example.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

@Configuration
public class S3Config {
    @Value("${aws.s3.access-key}")
    private String accessKey;

    @Value("${aws.s3.secret-key}")
    private String secretKey;

    @Value("${aws.s3.region}")
    private String region;

    /**
     * S3 호환 저장소(Cloudflare R2 등)의 접속 주소. 비어 있으면 지금처럼 AWS S3 기본 주소를 쓴다.
     * SDK 2.25.70은 AWS_ENDPOINT_URL_S3 환경변수를 읽지 않으므로 코드에서 직접 지정한다.
     */
    @Value("${aws.s3.endpoint:}")
    private String endpoint;

    @Bean
    public S3Client s3Client() {
        return buildClient(region, accessKey, secretKey, endpoint);
    }

    @Bean
    public S3Presigner s3Presigner() {
        return buildPresigner(region, accessKey, secretKey, endpoint);
    }

    static S3Client buildClient(String region, String accessKey, String secretKey, String endpoint) {
        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(credentialsProvider(accessKey, secretKey));
        if (hasText(endpoint)) {
            builder.endpointOverride(URI.create(endpoint.trim()))
                    .serviceConfiguration(compatibleStorageConfiguration());
        }
        return builder.build();
    }

    static S3Presigner buildPresigner(String region, String accessKey, String secretKey, String endpoint) {
        S3Presigner.Builder builder = S3Presigner.builder()
                .region(Region.of(region))
                .credentialsProvider(credentialsProvider(accessKey, secretKey));
        if (hasText(endpoint)) {
            builder.endpointOverride(URI.create(endpoint.trim()))
                    .serviceConfiguration(compatibleStorageConfiguration());
        }
        return builder.build();
    }

    /** 버킷마다 하위 도메인을 쓰지 않도록 path-style로 요청하고, R2 안내대로 chunked 업로드를 끈다. */
    private static S3Configuration compatibleStorageConfiguration() {
        return S3Configuration.builder()
                .pathStyleAccessEnabled(true)
                .chunkedEncodingEnabled(false)
                .build();
    }

    private static StaticCredentialsProvider credentialsProvider(String accessKey, String secretKey) {
        return StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey));
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
