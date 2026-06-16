package com.guofan.common;


import lombok.Data;

@Data
public class Result {
    public static final int SUCCESS = 200;
    public static final int PARAMETER_ERROR = 400;  //参数错误
    public static final int NOT_LOGIN = 401;        //未登录或 token 失效
    public static final int NO_PERMISSION= 403;        //无权限
    public static final int SERVER_ERROR = 500;     //服务器错误

    private int code;
    private Object data;
    private String msg;


    public static Result success() {
        Result result = new Result();
        result.setCode(SUCCESS);
        return result;
    }

    public static Result success(Object data) {
        Result result = new Result();
        result.setCode(SUCCESS);
        result.setData(data);
        return result;
    }
    public static Result fail(Integer code, String msg) {
        Result result = new Result();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }

}
