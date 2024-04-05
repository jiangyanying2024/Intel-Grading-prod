package org.grade.model.dto.Task;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.grade.model.entity.Task;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskAddRequest {
    private List<Task> taskList;
}
