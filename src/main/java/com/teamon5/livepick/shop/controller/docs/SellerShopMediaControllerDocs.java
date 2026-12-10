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

@Tag(name = "판매자 파일 업로드", description = "쇼핑몰 로고·배너와 사업자 서류를 올리는 API. "
        + "순서: 업로드 주소 받기 → 그 주소로 파일 올리기 → 업로드 완료 알리기 → 받은 파일 ID를 쇼핑몰 정보에 넣기")
public interface SellerShopMediaControllerDocs {

    @Operation(summary = "파일 업로드 주소 받기",
            description = "파일 용도(purpose)에 맞는 형식·크기인지 확인한 뒤, 잠시 동안 쓸 수 있는 업로드 주소를 줍니다. "
                    + "쇼핑몰을 만들기 전에도 사용할 수 있습니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "발급 성공 (업로드 ID와 업로드 주소)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "허용하지 않는 형식, 크기 초과"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "502", description = "파일 저장소 오류")
    })
    ResponseEntity<ApiResponse<MediaUploadUrlResponse>> issueUploadUrl(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(examples = @ExampleObject(value = """
                    {"originalFileName":"logo.png","contentType":"image/png","fileSize":204800,"purpose":"SHOP_LOGO"}""")))
            MediaUploadUrlRequest request);

    @Operation(summary = "파일 업로드 완료 알리기",
            description = "파일을 다 올린 뒤 호출합니다. 올라간 파일을 확인하고 쇼핑몰 정보에 넣을 파일 ID(mediaId)를 돌려줍니다. "
                    + "업로드 주소를 받은 본인만 완료할 수 있습니다." + LOGIN_AUTH)
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "완료 (파일 ID)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "파일이 올라가지 않음, 크기·형식이 다름, 시간 초과"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "업로드 기록 없음"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "502", description = "파일 저장소 오류")
    })
    ResponseEntity<ApiResponse<MediaCompleteResponse>> completeUpload(
            @Parameter(name = ACCOUNT_ID_HEADER, in = ParameterIn.HEADER, required = true, description = ACCOUNT_ID_DESC) String userUuid,
            @Parameter(description = "업로드 주소를 받을 때 함께 받은 업로드 ID") String uploadId);
}
