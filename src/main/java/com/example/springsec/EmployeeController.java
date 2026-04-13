package com.example.springsec;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeRepository repo;

    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private FileService fileService;

    private final String path = "uploads";

    @PostMapping("/upload/{id}")
    public ResponseEntity<?> uploadFile(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        try {
            Employee emp = repo.findById(id)
                    .orElseThrow(() -> new RuntimeException("Employee not found"));

            String fileName = fileService.uploadFile(path, file);

            emp.setFileName(fileName);
            repo.save(emp);

            return ResponseEntity.ok(emp);

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Upload failed");
        }
    }
    @PostMapping("/employees")
    public Employee createEmployee(@RequestBody Map<String, Object> map) {

        String name = map.get("name").toString();
        String email = map.get("email").toString();

        Map<String, Object> dept = (Map<String, Object>) map.get("department");

        Long deptId = Long.valueOf(dept.get("id").toString()); // ✅ FIX

        Department d = departmentRepository.findById(deptId).orElseThrow();

        Employee emp = new Employee();
        emp.setName(name);
        emp.setEmail(email);
        emp.setDepartment(d);

        return repo.save(emp);
    }
    @GetMapping("/file/{fileName}")
    public ResponseEntity<Resource> getFile(@PathVariable String fileName) throws IOException {

        Path filePath = Paths.get("uploads").resolve(fileName);
        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(resource);
    }

    // GET MY EMPLOYEES
    @GetMapping
    public List<Employee> getMyEmployees(Authentication auth) {
        return repo.findByCreatedBy(auth.getName());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public Employee update(@PathVariable Long id,
                           @RequestBody Employee updatedEmp,
                           Authentication auth) {

        Employee emp = repo.findById(id).orElseThrow();
    
        // Optional security check
        if (!emp.getCreatedBy().equals(auth.getName())) {
            throw new RuntimeException("Unauthorized");
        }

        emp.setName(updatedEmp.getName());
        emp.setEmail(updatedEmp.getEmail());
        emp.setDepartment(updatedEmp.getDepartment());
        emp.setSalary(updatedEmp.getSalary());

        return repo.save(emp);
    }
}