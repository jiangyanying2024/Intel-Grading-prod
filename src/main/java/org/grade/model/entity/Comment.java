package org.grade.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "grd_comment")
public class Comment {
    @TableId
    private String commentId;
    private String userId;
    private String commentContent;
    private String commentTab;
}
