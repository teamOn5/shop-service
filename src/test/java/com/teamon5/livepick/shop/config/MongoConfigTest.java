package com.teamon5.livepick.shop.config;

import com.teamon5.livepick.shop.document.ShopListRead;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

// shop_reads에 직접 넣은 문서(_id가 ObjectId)도 목록 조회에서 읽혀야 함
class MongoConfigTest {

    private final MappingMongoConverter converter = converter(new MongoConfig().mongoCustomConversions());

    @Test
    void readsDocumentWithObjectIdAsId() {
        ShopListRead read = converter.read(ShopListRead.class, shop(new ObjectId()));

        assertThat(read.getShopId()).isNull();
        assertThat(read.getShopUuid()).isEqualTo("uuid-1");
        assertThat(read.getShopName()).isEqualTo("모던 플러스");
    }

    @Test
    void keepsNumericId() {
        assertThat(converter.read(ShopListRead.class, shop(7L)).getShopId()).isEqualTo(7L);
    }

    private static org.bson.Document shop(Object id) {
        return new org.bson.Document("_id", id)
                .append("shop_uuid", "uuid-1")
                .append("shop_name", "모던 플러스")
                .append("shop_status", "ACTIVE")
                .append("updated_at", new Date());
    }

    private static MappingMongoConverter converter(MongoCustomConversions conversions) {
        MongoMappingContext context = new MongoMappingContext();
        context.setSimpleTypeHolder(conversions.getSimpleTypeHolder());
        context.afterPropertiesSet();

        MappingMongoConverter converter = new MappingMongoConverter(NoOpDbRefResolver.INSTANCE, context);
        converter.setCustomConversions(conversions);
        converter.afterPropertiesSet();
        return converter;
    }
}
