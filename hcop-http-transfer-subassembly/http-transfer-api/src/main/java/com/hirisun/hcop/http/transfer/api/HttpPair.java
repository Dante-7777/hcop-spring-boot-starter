package com.hirisun.hcop.http.transfer.api;

import javafx.beans.NamedArg;

import java.util.Objects;

/**
 * @author: baiMl
 * @title: HttpPair
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/9 16:25
 */
public class HttpPair<K,V> {
    private final K key;

    /**
     * Gets the key for this pair.
     *
     * @return key for this pair
     */
    public K getKey() {
        return key;
    }

    /**
     * Value of this this <code>Pair</code>.
     */
    private final V value;

    /**
     * Gets the value for this pair.
     *
     * @return value for this pair
     */
    public V getValue() {
        return value;
    }

    /**
     * Creates a new pair
     *
     * @param key   The key for this pair
     * @param value The value to use for this pair
     */
    public HttpPair(@NamedArg("key") K key, @NamedArg("value") V value) {
        this.key = key;
        this.value = value;
    }

    public HttpPair(@NamedArg("key") K key) {
        this.key = key;
        this.value = null;
    }

    /**
     * <p><code>String</code> representation of this
     * <code>Pair</code>.</p>
     *
     * <p>The default name/value delimiter '=' is always used.</p>
     *
     * @return <code>String</code> representation of this <code>Pair</code>
     */
    @Override
    public String toString() {
        return key + "=" + value;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        HttpPair<?, ?> httpPair = (HttpPair<?, ?>) o;
        return Objects.equals(key, httpPair.key);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key);
    }
}
