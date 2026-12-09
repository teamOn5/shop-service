package com.teamon5.livepick.shop.controller.docs;

import com.msa.common.web.response.ApiResponse;
import com.teamon5.livepick.shop.dto.request.MediaUploadUrlRequest;
import com.teamon5.livepick.shop.dto.response.MediaCompleteResponse;
import com.teamon5.livepick.shop.dto.response.MediaUploadUrlResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_DESC;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.ACCOUNT_ID_HEADER;
import static com.teamon5.livepick.shop.controller.docs.ShopApiDocs.LOGIN_AUTH;

@Tag(name = "Seller - Media", description = "쇼핑몰 로고·배너, 사업자 서류 업로드 (S3 presigned URL). "
        + "흐름: 업로드 URL 발급 → 프론트가 S3에 직접 PUT → 완료 요청 → mediaId를 쇼핑몰·사업자 정보 요청에 사용")
public interface SellerShopMediaControllerDocs {

    @Operation(summary = "파일 업로드 URL 발급",
            description = "용도(purpose)별 허용 형식·최대 크기를 검사한 뒤 일정 시간 유효한 S3 업로드 URL을 발급합니다. "
                    + "쇼핑몰 개설 전에도 호출할 수 있습니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "발급 성공 (uploadId, 업로드 URL)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "허용하지 않는 형식 (SHOP4005), 크기 초과 (SHOP4006)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "502", description = "파일 저장소 오류 (SHOP5020)")
    })
    ResponseEntity<ApiResponse<MediaUploadUrlResponse>> issueUploadUrl(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = """
                    {"originalFileName":"logo.png","contentType":"image/png","fileSize":204800,"purpose":"SHOP_LOGO"}""")))
            MediaUploadUrlRequest request);

    @Operation(summary = "파일 업로드 완료",
            description = "S3 업로드가 끝난 뒤 호출합니다. 실제 업로드된 파일의 크기·형식을 확인하고 mediaId를 돌려줍니다. "
                    + "업로드 URL을 발급받은 계정만 완료할 수 있습니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "완료 (mediaId)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "업로드 안 됨 (SHOP40011), 크기·형식 불일치 (SHOP4008, SHOP4009), 만료 (SHOP40012)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "업로드 없음 (SHOP4044)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "502", description = "파일 저장소 오류 (SHOP5020)")
    })
    ResponseEntity<ApiResponse<MediaCompleteResponse>> completeUpload(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @Parameter(description = "업로드 URL 발급 때 받은 uploadId") String uploadId);
}
