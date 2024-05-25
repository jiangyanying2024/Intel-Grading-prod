package org.grade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.grade.common.Result;
import org.grade.model.dto.Region.*;
import org.grade.model.entity.Region;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IRegionService extends IService<Region> {

    Result addRegion(RegionAddRequest request, MultipartFile[] files) throws IOException;

    Result imageList(RegionListRequest request);

    Result getScore(RegionGetScoreRequest request);

    Result putScore(RegionPutScoreRequest request);

    Result getNumber(RegionGetNumberRequest request);

    Result putIntelScore(RegionIntelScoreRequest request, MultipartFile images);

    Result getContent(RegionGetContentRequest request);

    Result regionList(RegionImageRequest request);

    Result getContentAndScore(RegionContentRequest request);
}
