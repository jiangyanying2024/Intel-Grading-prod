package org.grade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.grade.common.Result;
import org.grade.model.dto.TestPaper.TestPaperPointGetRequest;
import org.grade.model.entity.TestPaper;

public interface ITestPaperService extends IService<TestPaper> {
    Result getPoint(TestPaperPointGetRequest request);
}
