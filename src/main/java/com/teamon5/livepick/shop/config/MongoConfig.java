package com.teamon5.livepick.shop.config;

import org.bson.types.ObjectId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.List;

@Configuration
public class MongoConfig {

    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        return new MongoCustomConversions(List.of(new ObjectIdToShopId()));
    }

    // shop_reads에는 동기화가 만든 문서(_id = 숫자 shop_id)와 직접 넣은 문서(_id = ObjectId)가 섞여 있음
    // ObjectId는 쇼핑몰 ID가 아니므로 shopId를 비워서 읽음 (변환기가 없으면 목록·검색·상세 전체가 500)
    @ReadingConverter
    static class ObjectIdToShopId implements Converter<ObjectId, Long> {

        @Override
        public Long convert(ObjectId source) {
            return null;
        }
    }
}
