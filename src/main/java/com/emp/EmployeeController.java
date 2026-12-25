package com.emp;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class EmployeeController {
    private final EmployeeDAO dao;

    public EmployeeController(EmployeeDAO dao) {
        this.dao = dao;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/employees";
    }

    @GetMapping("/employees")
    public String list(Model model) {
        model.addAttribute("employees", dao.findAll());
        return "forward:/index.jsp";
    }

    @PostMapping("/employees")
    public String change(@RequestParam(required = false) String action,
                         @RequestParam(required = false) String id,
                         @RequestParam(required = false) String name,
                         @RequestParam(required = false) String email,
                         @RequestParam(required = false) String department,
                         @RequestParam(required = false) String salary) {
        try {
            if ("delete".equals(action)) {
                dao.delete(Integer.parseInt(id));
            } else {
                dao.save(id, name, email, department, salary);
            }
        } catch (DuplicateKeyException e) {
            return "redirect:/employees?msg=duplicate";
        } catch (DataIntegrityViolationException | NumberFormatException e) {
            return "redirect:/employees?msg=invalid";
        }
        return "redirect:/employees";
    }
}
