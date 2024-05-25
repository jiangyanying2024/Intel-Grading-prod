package org.grade.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.grade.common.Result;
import org.grade.mapper.TemplateMapper;
import org.grade.model.dto.Region.TemplateGetRequest;
import org.grade.model.entity.Template;
import org.grade.model.entity.TestPaper;
import org.grade.model.vo.TemplateVO;
import org.grade.service.ITemplateService;
import org.grade.service.ITestPaperService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class TemplateServiceImpl extends ServiceImpl<TemplateMapper, Template> implements ITemplateService {
    @Resource
    private ITestPaperService testPaperService;
    @Override
    public Result getTemplate(TemplateGetRequest request) {
        String paperId = request.getPaperId();

        Template template = lambdaQuery()
                .eq(Template::getPaperId, paperId).one();
        if (ObjectUtil.isEmpty(template)) {
            return Result.fail("请先划分阅卷区域！");
        }
        TestPaper testPaper = testPaperService.lambdaQuery()
                .eq(TestPaper::getPaperId, paperId)
                .one();

        TemplateVO build = TemplateVO.builder()
                .tmpImage(template.getTmpImage())
                .paperPoint(testPaper.getPaperPoint()).build();
        return Result.ok(build);
    }
}
