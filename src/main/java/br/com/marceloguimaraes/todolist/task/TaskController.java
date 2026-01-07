package br.com.marceloguimaraes.todolist.task;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.marceloguimaraes.todolist.utils.Utils;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private ITaskRepository taskRepository;

    /**
     * Cria uma nova tarefa para o usuário autenticado.
     * 
     * @param taskModel Objeto contendo os dados da tarefa a ser criada
     * @param request   HttpServletRequest contendo o userId no atributo "userId"
     * @return ResponseEntity com a tarefa criada (HTTP 201) ou mensagem de erro
     *         (HTTP 400)
     * 
     *         Validações:
     *         - A data de início e término não podem estar no passado
     *         - A data de início deve ser anterior à data de término
     */
    @PostMapping("/")
    public ResponseEntity<Object> create(@RequestBody TaskModel taskModel, HttpServletRequest request) {
        var userId = request.getAttribute("userId");

        taskModel.setUserId((UUID) userId);

        var currentDate = LocalDateTime.now();

        if (currentDate.isAfter(taskModel.getStartAt()) || currentDate.isAfter(taskModel.getEndAt())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("A data de início ou término não pode ser no passado.");
        }

        if (taskModel.getStartAt().isAfter(taskModel.getEndAt())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("A data de início não pode ser após a data de término.");
        }

        var tasks = this.taskRepository.save(taskModel);

        return ResponseEntity.status(HttpStatus.CREATED).body(tasks);
    }

    /**
     * Lista todas as tarefas do usuário autenticado.
     * 
     * @param request HttpServletRequest contendo o userId no atributo "userId"
     * @return ResponseEntity com a lista de tarefas do usuário (HTTP 200)
     */
    @GetMapping("/")
    public ResponseEntity<List<TaskModel>> list(HttpServletRequest request) {
        var userId = request.getAttribute("userId");
        var tasks = this.taskRepository.findByUserId((UUID) userId);

        return ResponseEntity.status(HttpStatus.OK).body(tasks);
    }

    /**
     * Atualiza uma tarefa existente de forma parcial ou completa.
     * Apenas os campos não nulos enviados no body serão atualizados.
     * 
     * @param taskModel Objeto contendo os campos a serem atualizados (apenas campos
     *                  não nulos serão considerados)
     * @param id        UUID da tarefa a ser atualizada
     * @param request   HttpServletRequest contendo o userId no atributo "userId"
     * @return ResponseEntity com a tarefa atualizada (HTTP 200) ou mensagem de erro
     *         (HTTP 404, 403 ou 400)
     * 
     *         Validações:
     *         - A tarefa deve existir (HTTP 404 se não encontrada)
     *         - O usuário deve ser o proprietário da tarefa (HTTP 403 se não
     *         autorizado)
     *         - As datas de início e término não podem estar no passado
     *         - A data de início deve ser anterior à data de término
     * 
     *         Campos atualizáveis: title, description, startAt, endAt, priority
     *         Campos protegidos: id, userId, createdAt
     */
    @PutMapping("/{id}")
    public ResponseEntity<Object> update(@RequestBody TaskModel taskModel, @PathVariable UUID id,
            HttpServletRequest request) {
        var userId = request.getAttribute("userId");

        var task = this.taskRepository.findById(id).orElse(null);

        if (task == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Tarefa não encontrada.");
        }

        if (!task.getUserId().equals((UUID) userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Você não tem permissão para alterar esta tarefa.");
        }

        var currentDate = LocalDateTime.now();

        if (taskModel.getStartAt() != null && currentDate.isAfter(taskModel.getStartAt())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("A data de início não pode ser no passado.");
        }

        if (taskModel.getEndAt() != null && currentDate.isAfter(taskModel.getEndAt())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("A data de término não pode ser no passado.");
        }

        if (taskModel.getStartAt() != null && taskModel.getEndAt() != null
                && taskModel.getStartAt().isAfter(taskModel.getEndAt())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("A data de início não pode ser após a data de término.");
        }

        Utils.copyNonNullProperties(taskModel, task);

        var updatedTask = this.taskRepository.save(task);

        return ResponseEntity.status(HttpStatus.OK).body(updatedTask);
    }
}
