package org.example.backend.config;

import org.junit.jupiter.api.Test;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URI;
import java.net.URL;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class S3ConfigTest {

    private static final String ACCESS_KEY = "test-access-key";
    private static final String SECRET_KEY = "test-secret-key";
    private static final String BUCKET = "callog-demo";
    private static final String KEY = "profile/1/image.png";

    @Test
    void presignerWithoutEndpointKeepsAwsVirtualHostedAddress() throws Exception {
        try (S3Presigner presigner = S3Config.buildPresigner("ap-northeast-2", ACCESS_KEY, SECRET_KEY, "")) {
            URL url = presignGet(presigner);

            assertThat(url.getHost()).isEqualTo("callog-demo.s3.ap-northeast-2.amazonaws.com");
            assertThat(url.getPath()).isEqualTo("/" + KEY);
            assertThat(url.getQuery()).contains("%2Fap-northeast-2%2Fs3%2Faws4_request");
        }
    }

    @Test
    void presignerWithEndpointUsesPathStyleOnThatEndpoint() throws Exception {
        try (S3Presigner presigner = S3Config.buildPresigner("auto", ACCESS_KEY, SECRET_KEY, "https://storage.example.test")) {
            URL get = presignGet(presigner);
            URL put = presigner.presignPutObject(PutObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(5))
                    .putObjectRequest(PutObjectRequest.builder().bucket(BUCKET).key(KEY).contentType("image/png").build())
                    .build()).url();

            assertThat(get.getHost()).isEqualTo("storage.example.test");
            assertThat(get.getPath()).isEqualTo("/" + BUCKET + "/" + KEY);
            assertThat(get.getQuery()).contains("%2Fauto%2Fs3%2Faws4_request");
            assertThat(put.getHost()).isEqualTo("storage.example.test");
            assertThat(put.getPath()).isEqualTo("/" + BUCKET + "/" + KEY);
        }
    }

    @Test
    void blankEndpointIsTreatedAsNoEndpoint() throws Exception {
        try (S3Presigner presigner = S3Config.buildPresigner("ap-northeast-2", ACCESS_KEY, SECRET_KEY, "   ")) {
            assertThat(presignGet(presigner).getHost()).isEqualTo("callog-demo.s3.ap-northeast-2.amazonaws.com");
        }
    }

    @Test
    void clientUsesEndpointOnlyWhenConfigured() {
        try (S3Client aws = S3Config.buildClient("ap-northeast-2", ACCESS_KEY, SECRET_KEY, null);
             S3Client compatible = S3Config.buildClient("auto", ACCESS_KEY, SECRET_KEY, " https://storage.example.test ")) {
            assertThat(aws.serviceClientConfiguration().endpointOverride()).isEmpty();
            assertThat(compatible.serviceClientConfiguration().endpointOverride())
                    .contains(URI.create("https://storage.example.test"));
        }
    }

    private static URL presignGet(S3Presigner presigner) {
        return presigner.presignGetObject(GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(5))
                .getObjectRequest(GetObjectRequest.builder().bucket(BUCKET).key(KEY).build())
                .build()).url();
    }
}
