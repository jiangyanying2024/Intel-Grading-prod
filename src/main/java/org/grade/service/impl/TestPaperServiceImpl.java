package org.grade.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.grade.common.Result;
import org.grade.mapper.TestPaperMapper;
import org.grade.model.dto.TestPaper.TestPaperPointGetRequest;
import org.grade.model.entity.TestPaper;
import org.grade.service.ITestPaperService;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class TestPaperServiceImpl extends ServiceImpl<TestPaperMapper, TestPaper> implements ITestPaperService {
    @Override
    public Result getPoint(TestPaperPointGetRequest request) {
        TestPaper one = lambdaQuery()
                .eq(TestPaper::getPaperId, request.getPaperId())
                .one();
        if (Objects.isNull(one)) {
            return Result.fail("不存在对应题组");
        }
        return Result.ok(one.getPaperPoint());
    }
}
