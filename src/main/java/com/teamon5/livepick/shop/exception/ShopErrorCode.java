package com.teamon5.livepick.shop.exception;

import com.msa.common.core.error.ErrorCode;
import org.springframework.http.HttpStatus;

// 쇼핑몰 서비스 에러 코드 (공통 모듈 규칙: SHOP + HTTP 상태 3자리 + 순번 0~2자리)
// 사용자에게 보여주는 message는 기존 예외 문구를 그대로 사용
public enum ShopErrorCode implements ErrorCode {

    // 400 잘못된 요청
    SHOP_NAME_BLANK(HttpStatus.BAD_REQUEST, "SHOP4000", "쇼핑몰 이름은 비워둘 수 없습니다."),
    INVALID_OPERATING_STATUS(HttpStatus.BAD_REQUEST, "SHOP4001", "영업 상태는 영업(ACTIVE) 또는 휴업(INACTIVE)으로만 변경할 수 있습니다."),
    NOTICE_TITLE_REQUIRED(HttpStatus.BAD_REQUEST, "SHOP4002", "공지 제목은 필수입니다."),
    NOTICE_CONTENT_REQUIRED(HttpStatus.BAD_REQUEST, "SHOP4003", "공지 내용은 필수입니다."),
    BUSINESS_INFO_REQUIRED(HttpStatus.BAD_REQUEST, "SHOP4004", "사업자 정보의 필수 항목을 입력해 주세요."),
    MEDIA_TYPE_NOT_ALLOWED(HttpStatus.BAD_REQUEST, "SHOP4005", "허용하지 않는 파일 형식입니다."),
    MEDIA_SIZE_EXCEEDED(HttpStatus.BAD_REQUEST, "SHOP4006", "파일 크기가 허용된 크기를 초과했습니다."),
    MEDIA_PURPOSE_MISMATCH(HttpStatus.BAD_REQUEST, "SHOP4007", "이 항목에 사용할 수 없는 파일입니다."),
    UPLOAD_SIZE_MISMATCH(HttpStatus.BAD_REQUEST, "SHOP4008", "업로드된 파일 크기가 요청한 크기와 다릅니다. 다시 업로드해 주세요."),
    UPLOAD_TYPE_MISMATCH(HttpStatus.BAD_REQUEST, "SHOP4009", "업로드된 파일 형식이 요청한 형식과 다릅니다. 다시 업로드해 주세요."),
    UPLOAD_NOT_COMPLETED(HttpStatus.BAD_REQUEST, "SHOP40010", "업로드가 완료되지 않은 파일입니다."),
    UPLOAD_FILE_MISSING(HttpStatus.BAD_REQUEST, "SHOP40011", "파일이 아직 업로드되지 않았습니다. 업로드 후 다시 완료 요청해 주세요."),
    UPLOAD_EXPIRED(HttpStatus.BAD_REQUEST, "SHOP40012", "업로드 시간이 만료되었습니다. 업로드 URL을 다시 발급받아 주세요."),
    INVALID_PAGE_NUMBER(HttpStatus.BAD_REQUEST, "SHOP40013", "페이지 번호는 0 이상이어야 합니다."),
    INVALID_PAGE_SIZE(HttpStatus.BAD_REQUEST, "SHOP40014", "페이지 크기는 1 이상 100 이하여야 합니다."),
    INVALID_ADMIN_SHOP_STATUS(HttpStatus.BAD_REQUEST, "SHOP40015", "관리자는 쇼핑몰을 승인(ACTIVE) 또는 정지(SUSPENDED)로만 변경할 수 있습니다."),
    INVALID_VERIFICATION_RESULT(HttpStatus.BAD_REQUEST, "SHOP40016", "인증 결과는 승인(VERIFIED) 또는 반려(REJECTED)만 가능합니다."),
    REJECTION_REASON_REQUIRED(HttpStatus.BAD_REQUEST, "SHOP40017", "반려 사유는 필수입니다."),

    // 403 권한 없음
    NOT_SHOP_ADMIN(HttpStatus.FORBIDDEN, "SHOP4030", "쇼핑몰 관리자 정보를 찾을 수 없습니다."),
    OWNER_ONLY(HttpStatus.FORBIDDEN, "SHOP4031", "쇼핑몰 오너만 사용할 수 있는 기능입니다."),

    // 404 찾을 수 없음
    SHOP_NOT_FOUND(HttpStatus.NOT_FOUND, "SHOP4040", "존재하지 않는 쇼핑몰입니다."),
    NOTICE_NOT_FOUND(HttpStatus.NOT_FOUND, "SHOP4041", "존재하지 않는 공지입니다."),
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "SHOP4042", "존재하지 않는 직원입니다."),
    MEDIA_NOT_FOUND(HttpStatus.NOT_FOUND, "SHOP4043", "존재하지 않는 파일입니다."),
    UPLOAD_NOT_FOUND(HttpStatus.NOT_FOUND, "SHOP4044", "존재하지 않는 업로드입니다."),
    BUSINESS_INFO_NOT_FOUND(HttpStatus.NOT_FOUND, "SHOP4045", "등록된 사업자 정보가 없습니다."),
    INVALID_INVITATION_CODE(HttpStatus.NOT_FOUND, "SHOP4046", "유효하지 않은 초대코드입니다."),

    // 409 현재 상태와 충돌 (중복, 상태, 인원 제한)
    SHOP_DELETED(HttpStatus.CONFLICT, "SHOP4090", "삭제된 쇼핑몰입니다."),
    NOTICE_DELETED(HttpStatus.CONFLICT, "SHOP4091", "삭제된 공지입니다."),
    OPERATING_STATUS_NOT_CHANGEABLE(HttpStatus.CONFLICT, "SHOP4092", "승인 대기 또는 정지 상태에서는 영업 상태를 변경할 수 없습니다."),
    OWNER_NOT_REMOVABLE(HttpStatus.CONFLICT, "SHOP4093", "오너는 삭제할 수 없습니다."),
    BUSINESS_INFO_ALREADY_VERIFIED(HttpStatus.CONFLICT, "SHOP4094", "이미 인증이 완료된 사업자 정보입니다."),
    ALREADY_SUBSCRIBED(HttpStatus.CONFLICT, "SHOP4095", "이미 구독 중인 쇼핑몰입니다."),
    NOT_SUBSCRIBED(HttpStatus.CONFLICT, "SHOP4096", "구독 중인 쇼핑몰이 아닙니다."),
    DUPLICATE_SHOP_URL(HttpStatus.CONFLICT, "SHOP4097", "이미 사용 중인 쇼핑몰 URL입니다."),
    DUPLICATE_BUSINESS_NUMBER(HttpStatus.CONFLICT, "SHOP4098", "이미 등록된 사업자 등록 번호입니다."),
    ALREADY_SHOP_MEMBER(HttpStatus.CONFLICT, "SHOP4099", "이미 참여 중인 쇼핑몰입니다."),
    SHOP_MEMBER_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "SHOP40910", "쇼핑몰 구성원이 가득 찼습니다. (최대 5명)"),
    OWNED_SHOP_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "SHOP40911", "오너로 운영할 수 있는 쇼핑몰은 최대 3개입니다."),
    STAFF_SHOP_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "SHOP40912", "직원으로 참여할 수 있는 쇼핑몰은 최대 3개입니다."),
    SUBSCRIPTION_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "SHOP40913", "쇼핑몰 구독은 최대 100개까지 가능합니다."),
    SUSPENDED_SHOP_JOIN(HttpStatus.CONFLICT, "SHOP40914", "운영 정지된 쇼핑몰에는 참여할 수 없습니다."),
    SUSPENDED_SHOP_INVITATION_RESET(HttpStatus.CONFLICT, "SHOP40915", "운영 정지된 쇼핑몰은 초대코드를 재설정할 수 없습니다."),
    SHOP_NOT_SUBSCRIBABLE(HttpStatus.CONFLICT, "SHOP40916", "휴업 중인 쇼핑몰은 구독할 수 없습니다."),
    SHOP_APPROVAL_NOT_ALLOWED(HttpStatus.CONFLICT, "SHOP40917", "승인 대기 또는 정지 상태의 쇼핑몰만 승인할 수 있습니다."),
    VERIFICATION_NOT_REQUESTED(HttpStatus.CONFLICT, "SHOP40918", "인증 요청(PENDING) 상태의 사업자 정보만 결과를 반영할 수 있습니다."),

    // 500 서버 오류
    INVITATION_CODE_ISSUE_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "SHOP5000", "초대코드 발급에 실패했습니다. 잠시 후 다시 시도해 주세요."),

    // 502 외부 서비스(S3) 오류
    MEDIA_STORAGE_ERROR(HttpStatus.BAD_GATEWAY, "SHOP5020", "파일 저장소 확인 중 오류가 발생했습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus status;
    private final String code;
    private final String message;

    ShopErrorCode(HttpStatus status, String code, String message) {
        this.status = status;
        this.code = code;
        this.message = message;
    }

    @Override
    public HttpStatus status() {
        return status;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }
}
