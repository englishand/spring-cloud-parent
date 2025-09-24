package org.example.entity;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CacheProductMessage<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private String operation;//add、update、del
    private T data;
    private LocalDateTime timestamp;
}
