package pe.edu.vallegrande.vinumaw.rest;

import java.util.List;
import java.util.Optional;
import org.springframework.web.bind.annotation.*;
import pe.edu.vallegrande.vinumaw.model.Admin;
import pe.edu.vallegrande.vinumaw.service.AdminService;

@RestController
@RequestMapping("/v1/api/admin")
@CrossOrigin(origins = "*")
public class AdminRest {

    private final AdminService adminService;

    public AdminRest(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public List<Admin> findAll() {
        return adminService.findAll();
    }

    @GetMapping("/status/{status}")
    public List<Admin> findByStatus(@PathVariable Boolean status) {
        return adminService.findByStatus(status);
    }

    @GetMapping("/{id}")
    public Optional<Admin> findById(@PathVariable Integer id) {
        return adminService.findById(id);
    }

    @PostMapping("/register")
    public Admin register(@RequestBody Admin admin) {
        return adminService.save(admin);
    }

    @PostMapping("/login")
    public Admin login(@RequestBody Admin admin) {
        Admin logged = adminService.login(admin.getEmail(), admin.getPassword());
        if (logged == null) throw new RuntimeException("Credenciales incorrectas");
        return logged;
    }

    @PatchMapping("/delete/{id}")
    public Admin delete(@PathVariable Integer id) {
        return adminService.delete(id);
    }

    @PatchMapping("/restore/{id}")
    public Admin restore(@PathVariable Integer id) {
        return adminService.restore(id);
    }
}
