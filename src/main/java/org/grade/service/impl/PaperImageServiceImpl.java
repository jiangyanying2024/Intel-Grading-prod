package org.grade.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.grade.model.entity.PaperImage;
import org.grade.mapper.PaperImageMapper;
import org.grade.service.IPaperImageService;
import org.springframework.stereotype.Service;

@Service
public class PaperImageServiceImpl extends ServiceImpl<PaperImageMapper, PaperImage> implements IPaperImageService {
}
