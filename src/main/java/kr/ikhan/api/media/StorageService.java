package kr.ikhan.api.media;

import java.util.UUID;
import kr.ikhan.api.config.AppProperties;
import kr.ikhan.api.media.MediaDtos.UploadUrlResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 사진 저장소 연동 자리. Cloudflare R2(S3 호환) 서명 URL 발급은 AWS SDK S3Presigner 로 구현할 예정.
 * 지금은 저장 경로만 정해서 돌려준다.
 */
@Service
@RequiredArgsConstructor
public class StorageService {
    private final AppProperties props;

    public UploadUrlResponse createUploadUrl(String fileName, String contentType) {
        String ext = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.')) : "";
        String key = "uploads/" + UUID.randomUUID() + ext;
        String publicUrl = props.storage().publicBaseUrl() + "/" + key;
        // TODO: R2 S3Presigner 로 PUT 서명 URL 생성
        return new UploadUrlResponse(null, publicUrl);
    }
}
