package com.seahigh.tutorheroes.common.utils;

import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @author wangyonggang
 * @date 2023/4/7
 * @description
 */
@Component
@Deprecated
public class Snowflake implements Serializable {
    private static final long serialVersionUID = 1L;
    private final long epoch = 1288834974657L; // 2010-11-04 09:42:54.657 GMT
    private final long workerId = 1L;
    private final long dataCenterId = 1L;
    private final long timeOffset = 2000L;
    private long sequence;
    private long lastTimestamp;

    public long getWorkerId(long id) {
        return id >> 12 & 31L;
    }

    public long getDataCenterId(long id) {
        return id >> 17 & 31L;
    }

    public long getGenerateDateTime(long id) {
        return (id >> 22) + this.epoch;
    }

    public synchronized long nextId() {
        long timestamp = this.genTime();
        if (timestamp < this.lastTimestamp) {
            if (this.lastTimestamp - timestamp >= this.timeOffset) {
                throw new IllegalStateException("Clock moved backwards. Refusing to generate id for {" + (this.lastTimestamp - timestamp) + "}ms");
            }
            timestamp = this.lastTimestamp;
        }

        if (timestamp == this.lastTimestamp) {
            long sequence = this.sequence + 1L & 4095L;
            if (sequence == 0L) {
                timestamp = this.tilNextMillis(this.lastTimestamp);
            }

            this.sequence = sequence;
        } else {
            this.sequence = 0L;
        }

        this.lastTimestamp = timestamp;
        return timestamp - this.epoch << 22 | this.dataCenterId << 17 | this.workerId << 12 | this.sequence;
    }

    public String nextIdStr() {
        return Long.toString(this.nextId());
    }

    private long tilNextMillis(long lastTimestamp) {
        long timestamp;
        for(timestamp = this.genTime(); timestamp == lastTimestamp; timestamp = this.genTime()) {
        }

        if (timestamp < lastTimestamp) {
            throw new IllegalStateException("Clock moved backwards. Refusing to generate id for {" + (this.lastTimestamp - timestamp) + "}ms");
        } else {
            return timestamp;
        }
    }

    private long genTime() {
        return System.currentTimeMillis();
    }
}
