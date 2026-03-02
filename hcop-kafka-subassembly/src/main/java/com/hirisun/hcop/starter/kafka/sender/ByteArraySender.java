
package com.hirisun.hcop.starter.kafka.sender;


import com.hirisun.hcop.starter.kafka.productor.KafkaProducer;
import com.hirisun.hcop.starter.kafka.productor.MessageRecord;
import com.hirisun.hcop.tools.serializable.MsgPackSerializer;

import java.io.IOException;

/**
 * @author: baiMl
 * @title: ByteArraySender
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/4/25 8:53
 */
public class ByteArraySender extends BasicSender {


    public ByteArraySender(KafkaProducer<byte[]> producer) {
        super(producer);
    }

    @Override
    protected <V> MessageRecord<Object> wrapperMsg(String key, V message, String topic, Integer partition) throws IOException {
        byte[] serialize = MsgPackSerializer.serialize(message);
        return wrapperMessageRecord(key,serialize,topic,partition);
    }
}
