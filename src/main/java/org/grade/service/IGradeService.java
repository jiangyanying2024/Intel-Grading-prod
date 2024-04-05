package org.grade.service;

import org.apache.commons.compress.compressors.CompressorException;
import org.grade.common.Result;
import org.grade.model.dto.TestPaper.TestPaperDeleteRequest;
import org.grade.model.dto.TestPaper.TestPaperPageRequest;
import org.grade.model.dto.TestPaper.TestPaperUpdateRequest;
import org.grade.model.entity.TestPaper;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface IGradeService {
    Result pushTask(TestPaper testPaper, MultipartFile[] papers, MultipartFile[] sheets) throws IOException, CompressorException;
    Result inquire(TestPaperPageRequest testPaperPageRequest);
    Result delete(TestPaperDeleteRequest testPaperDeleteRequest);
    Result update(TestPaperUpdateRequest testPaperUpdateRequest);
}
