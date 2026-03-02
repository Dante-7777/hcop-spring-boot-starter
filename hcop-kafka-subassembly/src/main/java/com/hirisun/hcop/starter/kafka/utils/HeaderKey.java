package com.hirisun.hcop.starter.kafka.utils;

/**
 * @author: baiMl
 * @title: HeaderKey
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/18 15:27
 */
public interface HeaderKey {

    String HEADER_DATA_PACKET_TYPE = "X-Data-Packet-Type";
    /**
     * byteArray数据类型值为0x01
     */
    byte BYTE_ARRAY_VALUE = 0x01;
    /**
     * String数据类型值为0x02
     */
    byte STRING_VALUE = 0X02;
}
