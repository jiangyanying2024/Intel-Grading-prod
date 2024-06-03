package org.grade.bean.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScoreDTO {
    private Integer score;
    private String content;
}
