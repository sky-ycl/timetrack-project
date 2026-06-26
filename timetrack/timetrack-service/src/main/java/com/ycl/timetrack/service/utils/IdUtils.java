package com.ycl.timetrack.service.utils;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Description: 分布式唯一ID生成工具（雪花算法改良版）
 * 生成规则：时间戳(41bit) + 机器ID(10bit) + 序列号(13bit)
 * 每毫秒单机可生成 8192 个ID，全局唯一且趋势递增
 * Author: ycl
 * Date: 2026-06-26
 */
public final class IdUtils {

    private IdUtils() {
    }

    /** 基准时间戳 (2026-01-01 00:00:00 UTC) */
    private static final long EPOCH = 1735689600000L;

    /** 机器ID位数 */
    private static final long WORKER_ID_BITS = 10L;

    /** 序列号位数 */
    private static final long SEQUENCE_BITS = 13L;

    /** 最大机器ID: 1023 */
    private static final long MAX_WORKER_ID = ~(-1L << WORKER_ID_BITS);

    /** 最大序列号: 8191 */
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);

    /** 机器ID左移位数 */
    private static final long WORKER_ID_SHIFT = SEQUENCE_BITS;

    /** 时间戳左移位数 */
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS;

    /** 机器ID */
    private static final long WORKER_ID = getWorkerId();

    /** 序列号 */
    private static final AtomicLong SEQUENCE = new AtomicLong(0);

    /** 上一次生成ID的时间戳 */
    private static volatile long lastTimestamp = -1L;

    /**
     * 生成唯一ID
     *
     * @return Long 类型的唯一ID
     */
    public static Long nextId() {
        long timestamp = System.currentTimeMillis();

        // 时钟回拨保护
        if (timestamp < lastTimestamp) {
            timestamp = waitUntilNextMillis(lastTimestamp);
        }

        if (timestamp == lastTimestamp) {
            // 同一毫秒内，序列号递增
            long seq = (SEQUENCE.incrementAndGet()) & MAX_SEQUENCE;
            if (seq == 0) {
                // 序列号溢出，等待下一毫秒
                timestamp = waitUntilNextMillis(lastTimestamp);
            }
            return buildId(timestamp, seq);
        } else {
            // 新的毫秒，序列号重置
            SEQUENCE.set(0);
            lastTimestamp = timestamp;
            return buildId(timestamp, 0);
        }
    }

    /**
     * 生成唯一ID（字符串类型）
     *
     * @return String 类型的唯一ID
     */
    public static String nextIdStr() {
        return String.valueOf(nextId());
    }

    /**
     * 组装雪花ID
     */
    private static long buildId(long timestamp, long sequence) {
        return ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
                | (WORKER_ID << WORKER_ID_SHIFT)
                | sequence;
    }

    /**
     * 等待到下一个毫秒
     */
    private static long waitUntilNextMillis(long lastTs) {
        long ts = System.currentTimeMillis();
        while (ts <= lastTs) {
            ts = System.currentTimeMillis();
        }
        return ts;
    }

    /**
     * 根据本机IP生成机器ID（0-1023）
     */
    private static long getWorkerId() {
        try {
            InetAddress ip = InetAddress.getLocalHost();
            byte[] bytes = ip.getAddress();
            // 取IP最后两段生成 0-1023 范围的机器ID
            return ((bytes[bytes.length - 2] & 0xFF) << 2 | (bytes[bytes.length - 1] & 0xFF)) & MAX_WORKER_ID;
        } catch (UnknownHostException e) {
            // 获取失败时使用随机数
            return System.currentTimeMillis() % (MAX_WORKER_ID + 1);
        }
    }
}
