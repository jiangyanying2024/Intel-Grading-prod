package org.grade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.grade.common.Result;
import org.grade.model.dto.Region.TemplateGetRequest;
import org.grade.model.entity.Template;


public interface ITemplateService extends IService<Template> {

    Result getTemplate(TemplateGetRequest request);
}
