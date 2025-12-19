package com.lostfound.domain.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TagVO {
    private String text;
    private String theme;
}

