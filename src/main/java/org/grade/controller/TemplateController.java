package org.grade.controller;

import org.grade.common.Result;
import org.grade.model.dto.Region.TemplateGetRequest;
import org.grade.service.ITemplateService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/template")
public class TemplateController {
    @Resource
    private ITemplateService templateService;

    @PostMapping("/get")
    public Result template(@RequestBody TemplateGetRequest request) {
        return templateService.getTemplate(request);
    }
}
