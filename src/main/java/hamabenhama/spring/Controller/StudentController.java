package hamabenhama.spring.Controller;

import hamabenhama.spring.Entity.StudentEntity;
import hamabenhama.spring.Service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "CRUD operations for students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    @Operation(summary = "List all students", description = "Returns every student in the database.")
    @ApiResponse(responseCode = "200", description = "List of students",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = StudentEntity.class)))
    public List<StudentEntity> getAllStudents() {
        return studentService.getAllStudents();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = StudentEntity.class))),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<StudentEntity> getStudentById(
            @Parameter(description = "Student id", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @PostMapping
    @Operation(summary = "Create a student")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = StudentEntity.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<StudentEntity> createStudent(@RequestBody StudentEntity student) {
        return new ResponseEntity<>(studentService.createStudent(student), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a student by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = StudentEntity.class))),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<StudentEntity> updateStudent(
            @Parameter(description = "Student id", example = "1") @PathVariable Long id,
            @RequestBody StudentEntity student) {
        return ResponseEntity.ok(studentService.updateStudent(id, student));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student by id")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "Student id", example = "1") @PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/level/{level}")
    @Operation(summary = "List students by level")
    @ApiResponse(responseCode = "200", description = "List of students for the given level")
    public List<StudentEntity> getStudentsByLevel(
            @Parameter(description = "Level, e.g. L2", example = "L2") @PathVariable String level) {
        return studentService.getStudentsByLevel(level);
    }
}