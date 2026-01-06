package br.com.marceloguimaraes.todolist.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/tasks")
public class TaskController {
    
    @Autowired
    private ITaskRepository taskRepository;
    
    @PostMapping("/")    
    public  ResponseEntity<Object>  create(@RequestBody TaskModel taskModel) {
        var tasks = this.taskRepository.save(taskModel);

        return ResponseEntity.status(HttpStatus.CREATED).body(tasks);
    }
}
