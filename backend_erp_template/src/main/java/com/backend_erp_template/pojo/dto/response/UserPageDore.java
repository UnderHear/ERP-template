package com.backend_erp_template.pojo.dto.response;

import java.util.List;

import lombok.Data;

@Data
public class UserPageDore {
    private int page;
    private int size;
    private long total;
    private List<UserListItemDore> items;
}
