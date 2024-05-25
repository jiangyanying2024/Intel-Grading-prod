package org.grade.model.dto.Comment;

import cn.hutool.json.JSONArray;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.grade.model.entity.Question;
import org.grade.model.entity.TestPaper;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QusetionComment {
    private String schoolName;
    private String paperId;
    private String paperSubject;
    private List<TestPaper> testPaperPage;
    private Question question;
    private JSONArray paperContent;
}
