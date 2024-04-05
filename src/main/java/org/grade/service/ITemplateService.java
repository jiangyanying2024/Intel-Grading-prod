package org.grade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.grade.common.Result;
import org.grade.model.dto.Region.TemplateAddRequest;
import org.grade.model.dto.Region.TemplateGetRequest;
import org.grade.model.entity.Template;
import org.springframework.web.multipart.MultipartFile;


public interface ITemplateService extends IService<Template> {

    Result addTemplate(TemplateAddRequest request, MultipartFile[] files);

    Result getTemplate(TemplateGetRequest request);
}
