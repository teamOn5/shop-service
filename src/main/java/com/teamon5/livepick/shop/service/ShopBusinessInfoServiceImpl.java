package com.teamon5.livepick.shop.service;

import com.teamon5.livepick.shop.dto.request.InternalVerificationResultRequest;
import com.msa.common.core.error.BusinessException;
import com.teamon5.livepick.shop.dto.request.ShopBusinessInfoUpdateRequest;
import com.teamon5.livepick.shop.dto.response.ShopBusinessInfoResponse;
import com.teamon5.livepick.shop.dto.response.ShopPublicBusinessInfoResponse;
import com.teamon5.livepick.shop.exception.ShopErrorCode;
import com.teamon5.livepick.shop.model.MediaPurpose;
import com.teamon5.livepick.shop.model.ShopBusinessInfoModel;
import com.teamon5.livepick.shop.model.ShopModel;
import com.teamon5.livepick.shop.model.VerificationStatus;
import com.teamon5.livepick.shop.repository.ShopBusinessInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ShopBusinessInfoServiceImpl implements ShopBusinessInfoService {

    private final ShopFinder shopFinder;
    private final ShopBusinessInfoRepository shopBusinessInfoRepository;
    private final ShopMediaService shopMediaService;

    // 사업자 정보 조회
    @Override
    public ShopBusinessInfoResponse getBusinessInfo(String shopUuid) {
        ShopModel shopModel = shopFinder.getShop(shopUuid);
        ShopBusinessInfoModel businessInfoModel = findBusinessInfo(shopModel.getShopId());

        return toBusinessInfoResponse(shopUuid, businessInfoModel);
    }

    // 사업자 정보 수정 (등록된 정보가 없으면 새로 등록, 수정 시 검증 대기 상태로 변경)
    // 수정: 사업자등록증·통신판매업 신고증 파일도 함께 수정 (요청한 사람이 올린, 업로드가 완료된 파일만 연결 가능)
    @Override
    @Transactional
    public ShopBusinessInfoResponse updateBusinessInfo(
            String shopUuid,
            String userUuid,
            ShopBusinessInfoUpdateRequest request
    ) {
        // 수정: 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);
        Long shopId = shopModel.getShopId();

        // 수정: 다른 쇼핑몰이 같은 번호를 동시에 저장해도 중복되지 않도록 같은 번호의 행을 잠그고 확인
        if (shopBusinessInfoRepository.existsByBusinessNumberAndShopIdNotForUpdate(request.businessNumber(), shopId)) {
            throw new BusinessException(ShopErrorCode.DUPLICATE_BUSINESS_NUMBER);
        }

        Optional<ShopBusinessInfoModel> existingBusinessInfo = shopBusinessInfoRepository.findByShopId(shopId);

        // 추가: 서류 파일 - null이면 기존 파일 유지, 빈 문자열이면 삭제, 값이 있으면 확인 후 연결
        Long businessCertificateMediaId = resolveMediaId(
                request.businessCertificateMediaId(),
                existingBusinessInfo.map(ShopBusinessInfoModel::getBusinessCertificateMediaId).orElse(null),
                userUuid,
                MediaPurpose.BUSINESS_CERTIFICATE
        );
        Long salesLicenseMediaId = resolveMediaId(
                request.salesLicenseMediaId(),
                existingBusinessInfo.map(ShopBusinessInfoModel::getSalesLicenseMediaId).orElse(null),
                userUuid,
                MediaPurpose.SALES_LICENSE
        );

        ShopBusinessInfoModel businessInfoModel;

        if (existingBusinessInfo.isPresent()) {
            businessInfoModel = existingBusinessInfo.get();
            businessInfoModel.update(
                    request.businessNumber(),
                    request.businessName(),
                    request.representativeName(),
                    request.businessAddress(),
                    request.ecommerceLicenseNumber(),
                    businessCertificateMediaId,
                    salesLicenseMediaId
            );
        } else {
            businessInfoModel = ShopBusinessInfoModel.create(
                    shopId,
                    request.businessNumber(),
                    request.businessName(),
                    request.representativeName(),
                    request.businessAddress(),
                    request.ecommerceLicenseNumber(),
                    businessCertificateMediaId,
                    salesLicenseMediaId
            );
        }

        ShopBusinessInfoModel savedBusinessInfo;

        try {
            savedBusinessInfo = shopBusinessInfoRepository.save(businessInfoModel);
        } catch (DataIntegrityViolationException exception) {
            // 추가: 같은 번호를 동시에 등록한 경우 DB UNIQUE에서 막힘
            if (UniqueKeyViolation.matches(exception, UniqueKeyViolation.BUSINESS_NUMBER)) {
                throw new BusinessException(ShopErrorCode.DUPLICATE_BUSINESS_NUMBER);
            }

            throw exception;
        }

        return toBusinessInfoResponse(shopUuid, savedBusinessInfo);
    }

    // 사업자 정보 인증 요청
    @Override
    @Transactional
    public ShopBusinessInfoResponse requestVerification(String shopUuid) {
        // 수정: 동시 수정 시 변경 내용이 덮어써지지 않도록 쇼핑몰 행을 잠그고 조회
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);
        ShopBusinessInfoModel businessInfoModel = findBusinessInfo(shopModel.getShopId());

        businessInfoModel.requestVerification();

        ShopBusinessInfoModel savedBusinessInfo = shopBusinessInfoRepository.save(businessInfoModel);

        return toBusinessInfoResponse(shopUuid, savedBusinessInfo);
    }

    // 추가: [내부] 관리자 사업자 인증 결과 반영 (인증 요청과 같이 쇼핑몰 행을 잠가 동시 처리 방지)
    @Override
    @Transactional
    public ShopBusinessInfoResponse applyVerificationResult(String shopUuid, InternalVerificationResultRequest request) {
        ShopModel shopModel = shopFinder.getShopForUpdate(shopUuid);
        ShopBusinessInfoModel businessInfoModel = findBusinessInfo(shopModel.getShopId());

        businessInfoModel.applyVerificationResult(request.verificationStatus(), request.rejectionReason());

        ShopBusinessInfoModel savedBusinessInfo = shopBusinessInfoRepository.save(businessInfoModel);

        return toBusinessInfoResponse(shopUuid, savedBusinessInfo);
    }

    // 추가: 사용자 화면용 사업자 정보 조회
    // 영업·휴업 쇼핑몰만 조회하고, 인증 완료(VERIFIED)된 정보만 공개 (미등록·인증 대기·반려는 null)
    @Override
    public ShopPublicBusinessInfoResponse getPublicBusinessInfo(String shopUuid) {
        ShopModel shopModel = shopFinder.getVisibleShop(shopUuid);

        return shopBusinessInfoRepository.findByShopId(shopModel.getShopId())
                .filter(businessInfoModel -> businessInfoModel.getVerificationStatus() == VerificationStatus.VERIFIED)
                .map(businessInfoModel -> ShopPublicBusinessInfoResponse.from(shopUuid, businessInfoModel))
                .orElse(null);
    }

    private ShopBusinessInfoModel findBusinessInfo(Long shopId) {
        return shopBusinessInfoRepository.findByShopId(shopId)
                .orElseThrow(() -> new BusinessException(ShopErrorCode.BUSINESS_INFO_NOT_FOUND));
    }

    // 추가: 사업자 정보 응답 변환 (서류는 비공개라 판매자 API에서만 조회용 임시 URL을 발급해서 담음)
    private ShopBusinessInfoResponse toBusinessInfoResponse(String shopUuid, ShopBusinessInfoModel businessInfoModel) {
        return ShopBusinessInfoResponse.from(
                shopUuid,
                businessInfoModel,
                shopMediaService.getViewUrl(businessInfoModel.getBusinessCertificateMediaId()),
                shopMediaService.getViewUrl(businessInfoModel.getSalesLicenseMediaId())
        );
    }

    // 추가: null이면 기존 파일 유지, 빈 문자열이면 삭제(null), 값이 있으면 연결 가능한 파일인지 확인
    private Long resolveMediaId(String mediaUuid, Long currentMediaId, String userUuid, MediaPurpose purpose) {
        if (mediaUuid == null) {
            return currentMediaId;
        }

        if (mediaUuid.isBlank()) {
            return null;
        }

        return shopMediaService.getAttachableMediaId(mediaUuid, userUuid, purpose);
    }
}
