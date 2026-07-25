package com.chensq.common.core.domain;

import com.chensq.common.constant.HttpStatus;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 响应信息主体
 *
 * @author ChenSq
 */
@Data
@NoArgsConstructor
public class C<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 成功
     */
    public static final int SUCCESS = 200;

    /**
     * 失败
     */
    public static final int FAIL = 500;

    private int code;

    private String msg;

    private T data;

    public static <T> C<T> ok() {
        return restResult(null, SUCCESS, "操作成功");
    }

    public static <T> C<T> ok(T data) {
        return restResult(data, SUCCESS, "操作成功");
    }

    public static <T> C<T> ok(String msg) {
        return restResult(null, SUCCESS, msg);
    }

    public static <T> C<T> ok(String msg, T data) {
        return restResult(data, SUCCESS, msg);
    }

    public static <T> C<T> fail() {
        return restResult(null, FAIL, "操作失败");
    }

    public static <T> C<T> fail(String msg) {
        return restResult(null, FAIL, msg);
    }

    public static <T> C<T> fail(T data) {
        return restResult(data, FAIL, "操作失败");
    }

    public static <T> C<T> fail(String msg, T data) {
        return restResult(data, FAIL, msg);
    }

    public static <T> C<T> fail(int code, String msg) {
        return restResult(null, code, msg);
    }

    /**
     * 返回警告消息
     *
     * @param msg 返回内容
     * @return 警告消息
     */
    public static <T> C<T> warn(String msg) {
        return restResult(null, HttpStatus.WARN, msg);
    }

    /**
     * 返回警告消息
     *
     * @param msg 返回内容
     * @param data 数据对象
     * @return 警告消息
     */
    public static <T> C<T> warn(String msg, T data) {
        return restResult(data, HttpStatus.WARN, msg);
    }

    private static <T> C<T> restResult(T data, int code, String msg) {
        C<T> c = new C<>();
        c.setCode(code);
        c.setData(data);
        c.setMsg(msg);
        return c;
    }

    public static <T> Boolean isError(C<T> ret) {
        return !isSuccess(ret);
    }

    public static <T> Boolean isSuccess(C<T> ret) {
        return C.SUCCESS == ret.getCode();
    }
}
