package com.teamon5.livepick.shop.storage;

import java.time.Duration;
import java.util.Optional;

// 파일 저장소(S3) 작업 모음
// 서비스 코드는 이 인터페이스만 사용 (테스트에서는 가짜 저장소로 바꿔 끼움)
public interface MediaStorage {

    // 프론트가 파일을 직접 올릴 수 있는 업로드용 임시 URL(PUT) 발급
    String createUploadUrl(String objectKey, String contentType, Duration expiration);

    // 파일을 볼 수 있는 조회용 임시 URL(GET) 발급
    String createViewUrl(String objectKey, Duration expiration);

    // 실제로 저장된 파일 정보 조회 (파일 전체를 내려받지 않음, 없으면 빈 값)
    Optional<StoredObject> findObject(String objectKey);

    // S3에 실제로 저장된 파일 정보
    record StoredObject(long contentLength, String contentType) {
    }
}
