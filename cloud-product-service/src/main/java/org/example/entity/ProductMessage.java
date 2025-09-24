package org.example.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class ProductMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String roleCode;
    private String roleName;
}
