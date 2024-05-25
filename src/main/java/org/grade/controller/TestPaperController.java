package org.grade.controller;

import org.grade.common.Result;
import org.grade.model.dto.TestPaper.TestPaperPointGetRequest;
import org.grade.service.ITestPaperService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.IOException;

@RestController
@RequestMapping("/testPaper")
public class TestPaperController {
    @Resource
    private ITestPaperService testPaperService;

    @PostMapping("/point/get")
    public Result getPoint(@RequestBody TestPaperPointGetRequest request) throws IOException {
        return testPaperService.getPoint(request);
    }
}
