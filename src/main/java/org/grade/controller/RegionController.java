package org.grade.controller;

import org.grade.common.Result;
import org.grade.model.dto.Region.*;
import org.grade.service.IRegionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;

@RestController
@RequestMapping("/region")
public class RegionController {
    @Resource
    private IRegionService regionService;

    @PostMapping("/add")
    public Result addRegion(@RequestPart("entity") RegionAddRequest request,
                            @RequestPart("template") MultipartFile[] files) throws IOException {
        return regionService.addRegion(request, files);
    }

    @PostMapping("/imageList")
    public Result imageList(@RequestBody RegionListRequest request) {
        return regionService.imageList(request);
    }

    @PostMapping("/getScore")
    public Result getScore(@RequestBody RegionGetScoreRequest request) {
        return regionService.getScore(request);
    }

    @PostMapping("/putScore")
    public Result putScore(@RequestBody RegionPutScoreRequest request) {
        return regionService.putScore(request);
    }

    @PostMapping("/getNumber")
    public Result getNumber(@RequestBody RegionGetNumberRequest request) {
        return regionService.getNumber(request);
    }
    @PostMapping("/getContent")
    public Result getContent(@RequestBody RegionGetContentRequest request) {
        return regionService.getContent(request);
    }
    @PostMapping("/putIntelScore")
    public Result putIntelScore(@RequestPart("entity") RegionIntelScoreRequest request,
                                @RequestPart("images") MultipartFile images) {
        return regionService.putIntelScore(request, images);
    }

    @PostMapping("/regionList")
    public Result regionList(@RequestBody RegionImageRequest request) {
        return regionService.regionList(request);
    }

    @PostMapping("/getContentAndScore")
    public Result getContentAndScore(@RequestBody RegionContentRequest request) {
        return regionService.getContentAndScore(request);
    }
}
