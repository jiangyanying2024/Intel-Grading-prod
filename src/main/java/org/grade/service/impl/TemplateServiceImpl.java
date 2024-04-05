package org.grade.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.grade.common.Result;
import org.grade.mapper.TemplateMapper;
import org.grade.model.dto.Region.TemplateAddRequest;
import org.grade.model.dto.Region.TemplateGetRequest;
import org.grade.model.entity.Template;
import org.grade.service.ITemplateService;
import org.grade.utils.OSSUtil;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;

import static org.grade.constant.OSSConstants.FILE_SEPARATOR;
import static org.grade.constant.OSSConstants.URL_STORAGE_TEMPLATE;

@Service
public class TemplateServiceImpl extends ServiceImpl<TemplateMapper, Template> implements ITemplateService {
    @Resource
    private OSSUtil ossUtil;
    @Override
    public Result addTemplate(TemplateAddRequest request, MultipartFile[] files) {
        String paperId = request.getPaperId();
        Template one = lambdaQuery().eq(Template::getPaperId, paperId).one();
        if (!ObjectUtil.isEmpty(one)) {
            return Result.fail("请勿重复分割");
        }

        for (MultipartFile file : files) {
            try {
                String filename = file.getOriginalFilename();
                InputStream inputStream = file.getInputStream();
                String storageUrl = URL_STORAGE_TEMPLATE + paperId + FILE_SEPARATOR;
                // 获取存储路径
                String imageUrl = ossUtil.upload(filename, inputStream, storageUrl);
                Template build = Template.builder()
                        .paperId(paperId)
                        .tmpImage(imageUrl).build();
                save(build);
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }

        return Result.ok("上传完毕");
    }

    @Override
    public Result getTemplate(TemplateGetRequest request) {
        String paperId = request.getPaperId();
        Template template = lambdaQuery()
                .eq(Template::getPaperId, paperId).one();
        if (ObjectUtil.isEmpty(template)) {
            return Result.fail("请先划分阅卷区域！");
        }
        String tmpImage = template.getTmpImage();
        return Result.ok(tmpImage);
    }
}
