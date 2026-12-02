package com.resolveai.backend.common.response;

import java.time.Instant;

public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Instant timeStamp
){
    public static <T> ApiResponse<T> sucess(
            String message, T data){
                return new ApiResponse<>(
                        true,
                        message,
                        data,
                        Instant.now()
                );
    }
    public static <T> ApiResponse<T> sucess(
            String message){
                return sucess(message,null);
    }

    public static <T> ApiResponse<T> error(
            String message){
                return  new ApiResponse<>(
                        false,
                        message,
                        null,
                        Instant.now()
                );
    }


}
