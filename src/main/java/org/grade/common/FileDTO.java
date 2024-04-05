package org.grade.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileDTO {
    private String storageUrl;
    private String paperId;
    private Map<String, byte[]> map;
}
