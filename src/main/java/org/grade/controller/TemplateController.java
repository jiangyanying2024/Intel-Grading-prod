package org.grade.controller;

import org.grade.common.Result;
import org.grade.model.dto.Region.TemplateAddRequest;
import org.grade.model.dto.Region.TemplateGetRequest;
import org.grade.service.ITemplateService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

@RestController
@RequestMapping("/template")
public class TemplateController {
    @Resource
    private ITemplateService templateService;

    @PostMapping("/add")
    public Result templateAdd(@RequestPart("entity") TemplateAddRequest request,
                              @RequestPart("template") MultipartFile[] files){
        return templateService.addTemplate(request, files);
    }

    @PostMapping("/get")
    public Result template(@RequestBody TemplateGetRequest request) {
        return templateService.getTemplate(request);
    }
}
