package com.hirisun.hcop.starter.mongo.utils;

import com.hirisun.hcop.tools.utils.DateUtil;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.bson.json.JsonMode;
import org.bson.json.JsonWriterSettings;
import org.bson.json.StrictJsonWriter;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;
import org.springframework.data.mongodb.core.convert.DbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultDbRefResolver;
import org.springframework.data.mongodb.core.convert.DefaultMongoTypeMapper;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import java.util.LinkedHashMap;
import java.util.Map;


/**
 * MongoDB工具类
 * @Author fanxianping
 * @Date 2022/2/10 10:16
 */
public class MongoDBUtils {
    /**
     * 连接缓存
     */
    private final static Map<String,MongoTemplate> chacheMongoTemplates= new LinkedHashMap<>();

    public final static JsonWriterSettings settings =
            JsonWriterSettings.builder()
                    .outputMode(JsonMode.EXTENDED)
                    .int64Converter((Long value, StrictJsonWriter writer) ->writer.writeString(Long.toString(value)))
                    .int32Converter((Integer value, StrictJsonWriter writer) ->writer.writeNumber(Integer.toString(value)))
                    .doubleConverter((Double value,StrictJsonWriter writer)->writer.writeNumber(Double.toString(value)))
                    .objectIdConverter((ObjectId value, StrictJsonWriter writer)->writer.writeString(value.toHexString()))
                    .dateTimeConverter((Long value, StrictJsonWriter writer)->writer.writeString(DateUtil.longToStrDate(value,DateUtil.DATE_FMT_4)))
                    .build();

    public static MongoClient getMongoClient(String collectionString){
        return MongoClients.create(collectionString);
    }

    /**
     * 获取MongoTemplate
     * @param collectionString
     * @return
     */
    public static MongoTemplate getMongoTemplate(String collectionString){
        if(chacheMongoTemplates.containsKey(collectionString)){{
            return chacheMongoTemplates.get(collectionString);
        }}
        SimpleMongoClientDatabaseFactory simpleMongoClientDatabaseFactory = new SimpleMongoClientDatabaseFactory(collectionString);

        MongoTemplate mongoTemplate = new MongoTemplate(simpleMongoClientDatabaseFactory,getMappingConverter(simpleMongoClientDatabaseFactory));
        chacheMongoTemplates.put(collectionString,mongoTemplate);
        return mongoTemplate;
    }
    /**
     * 获取MongoTemplate
     * @param collectionString
     * @return
     */
    public static MongoTemplate getMongoTemplate(String collectionString,String databaseName){
        if(chacheMongoTemplates.containsKey(collectionString+":target:"+databaseName)){{
            return chacheMongoTemplates.get(collectionString+":target:"+databaseName);
        }}
        SimpleMongoClientDatabaseFactory simpleMongoClientDatabaseFactory = new SimpleMongoClientDatabaseFactory(getMongoClient(collectionString),databaseName);

        MongoTemplate mongoTemplate = new MongoTemplate(simpleMongoClientDatabaseFactory,getMappingConverter(simpleMongoClientDatabaseFactory));
        chacheMongoTemplates.put(collectionString,mongoTemplate);
        return mongoTemplate;
    }

    /**
     * 获取转换器
     * @param simpleMongoClientDatabaseFactory
     * @return
     */
    private static MappingMongoConverter getMappingConverter(SimpleMongoClientDatabaseFactory simpleMongoClientDatabaseFactory){
        DbRefResolver dbRefResolver = new DefaultDbRefResolver(simpleMongoClientDatabaseFactory);
        MappingMongoConverter mappingConverter = new MappingMongoConverter(dbRefResolver, new MongoMappingContext());
        //去除_class字段
        mappingConverter.setTypeMapper(new DefaultMongoTypeMapper(null));
        return mappingConverter;
    }
}
