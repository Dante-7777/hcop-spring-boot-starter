package com.hirisun.hcop.httpclient.call;

public class CallInvokeException extends Exception {

    private String exceptionMessage;

    public CallInvokeException(String exceptionMessage){
        super(exceptionMessage);
        this.exceptionMessage = exceptionMessage;

    }

    public String getExceptionMessage() {
        return exceptionMessage;
    }
}