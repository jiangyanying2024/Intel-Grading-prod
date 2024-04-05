package org.grade.controller;

import org.apache.commons.compress.compressors.CompressorException;
import org.grade.common.Result;
import org.grade.model.dto.TestPaper.TestPaperDeleteRequest;
import org.grade.model.dto.TestPaper.TestPaperPageRequest;
import org.grade.model.dto.TestPaper.TestPaperUpdateRequest;
import org.grade.model.entity.TestPaper;
import org.grade.service.IGradeService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;

@RestController
@RequestMapping("/grade")
public class GradeController {
    @Resource
    private IGradeService gradeService;

    @PostMapping("/upload")
    public Result uploadImage(@RequestPart("entity") TestPaper testPaper,
                              @RequestPart("paper") MultipartFile[] papers,
                              @RequestPart("sheet") MultipartFile[] sheets) throws CompressorException, IOException {
        return gradeService.pushTask(testPaper, papers, sheets);
    }


    @PostMapping("/list")
    public Result inquire(@RequestBody TestPaperPageRequest testPaperPageRequest){
        return gradeService.inquire(testPaperPageRequest);
    }

    @PostMapping("/delete")
    public Result delete(@RequestBody TestPaperDeleteRequest testPaperDeleteRequest){
        return gradeService.delete(testPaperDeleteRequest);
    }

    @PostMapping("/update")
    public Result update(@RequestBody TestPaperUpdateRequest testPaperUpdateRequest){
        return gradeService.update(testPaperUpdateRequest);
    }
}
