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
    public Result addRegion(@RequestBody RegionAddRequest request) throws IOException {
        return regionService.addRegion(request);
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

    @PostMapping("/putIntelScore")
    public Result putIntelScore(@RequestPart("entity") RegionIntelScoreRequest request,
                                @RequestPart("images") MultipartFile images) {
        return regionService.putIntelScore(request, images);
    }
}
