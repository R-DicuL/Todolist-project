package com.km.spring.springboot.todolistproject.exceptions;

import java.time.LocalDateTime;

public record ErrorResponseDto(String massage,String errorMassage, LocalDateTime errorTime) {

}
