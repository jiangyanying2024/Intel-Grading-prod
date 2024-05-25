package org.grade.model.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ScoreAndContent {
    private Integer score;
    private String content;
}
