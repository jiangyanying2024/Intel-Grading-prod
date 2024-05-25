package org.grade.model.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScoreVO {
    private Integer score;
    private String content;
}
