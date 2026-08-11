package dev.naresh.loanservice.service;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.nio.file.Path;

@Service
public class S3Service {

    private static final String ACCESS_KEY = "YOUR_ACCESS_KEY";
    private static final String SECRET_KEY = "YOUR_SECRET_KEY";
    private static final String BUCKET_NAME = "loan-underwriting-bucket";

    private final S3Client s3Client;

    public S3Service() {

        AwsBasicCredentials credentials =
                AwsBasicCredentials.create(
                        ACCESS_KEY,
                        SECRET_KEY
                );

        this.s3Client = S3Client.builder()
                .region(Region.AP_SOUTH_1) // change if bucket is in another region
                .credentialsProvider(
                        StaticCredentialsProvider.create(credentials)
                )
                .build();
    }

    public String uploadFile(Path filePath, String keyName) {

        s3Client.putObject(
                request -> request
                        .bucket(BUCKET_NAME)
                        .key(keyName),
                filePath
        );

        return String.format(
                "https://%s.s3.amazonaws.com/%s",
                BUCKET_NAME,
                keyName
        );
    }
}
